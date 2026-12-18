package com.flock.app.util;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.os.Handler;
import android.os.Looper;
import android.provider.Telephony;

import com.flock.app.data.Chat;
import com.flock.app.data.Contact;
import com.flock.app.data.Db;
import com.flock.app.data.Message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Imports the messages that are already on the phone (inbox + sent box) into the Flock database.
 * New messages are handled by SmsReceiver -> IncomingHandler.
 *
 * Imported messages get the id "sms_<system id>", so running the import twice never duplicates them.
 */
public class SmsImporter {
    private static final ExecutorService POOL = Executors.newSingleThreadExecutor();

    /** The newest N messages are imported (the whole database is one JSON file, keep it reasonable). */
    private static final int MAX_MESSAGES = 1000;
    /** A message already stored by the app (received live / sent from Flock) matches the system copy within this window. */
    private static final long DUP_WINDOW_MS = 2 * 60 * 1000L;

    public interface Done {
        void onDone(int added);
    }

    private static class Raw {
        String id, address, body;
        long time;
        boolean mine;
    }

    public static void importAll(final Context context, final Done done) {
        final Context app = context.getApplicationContext();
        if (!Perms.hasReadSms(app)) {
            if (done != null) done.onDone(0);
            return;
        }
        POOL.execute(() -> {
            final List<Raw> found = new ArrayList<>();
            ContentResolver cr = app.getContentResolver();
            Cursor cur = null;
            try {
                cur = cr.query(Telephony.Sms.CONTENT_URI,
                        new String[]{Telephony.Sms._ID, Telephony.Sms.ADDRESS, Telephony.Sms.BODY,
                                Telephony.Sms.DATE, Telephony.Sms.TYPE},
                        Telephony.Sms.TYPE + " IN (?, ?)",
                        new String[]{String.valueOf(Telephony.Sms.MESSAGE_TYPE_INBOX),
                                String.valueOf(Telephony.Sms.MESSAGE_TYPE_SENT)},
                        Telephony.Sms.DATE + " DESC");
                if (cur != null) {
                    while (cur.moveToNext() && found.size() < MAX_MESSAGES) {
                        String address = cur.getString(1);
                        String body = cur.getString(2);
                        if (address == null || address.trim().isEmpty() || body == null) continue;
                        Raw r = new Raw();
                        r.id = "sms_" + cur.getLong(0);
                        r.address = address.trim();
                        r.body = body;
                        r.time = cur.getLong(3);
                        r.mine = cur.getInt(4) == Telephony.Sms.MESSAGE_TYPE_SENT;
                        found.add(r);
                    }
                }
            } catch (Exception ignored) {
                // permission revoked or provider unavailable: import whatever was read
            } finally {
                if (cur != null) cur.close();
            }
            new Handler(Looper.getMainLooper()).post(() -> {
                int added = 0;
                try {
                    added = merge(app, found);
                } catch (Throwable t) {
                    // never let the history import take the app down
                    android.util.Log.e("FlockSms", "SMS import failed", t);
                }
                if (done != null) done.onDone(added);
            });
        });
    }

    /** Runs on the main thread (the Db is only touched from there). */
    private static int merge(Context app, List<Raw> found) {
        Db db = Db.get(app);

        Set<String> known = new HashSet<>();
        // messages created by the app itself (live receive / sent from Flock): used to avoid duplicates
        Map<Chat, List<Message>> appMessages = new HashMap<>();
        for (Chat c : db.chats) {
            List<Message> own = new ArrayList<>();
            for (Message m : c.messages) {
                known.add(m.id);
                if (m.id == null || !m.id.startsWith("sms_")) own.add(m);
            }
            appMessages.put(c, own);
        }

        Map<String, Chat> chatCache = new HashMap<>();
        Set<Chat> touched = new LinkedHashSet<>();
        int added = 0;

        for (Raw r : found) {
            if (known.contains(r.id)) continue;

            Contact contact = db.findContactByPhone(r.address);
            if (contact != null && contact.blocked) continue;

            String key = Fa.phoneKey(r.address);
            if (key.isEmpty()) key = r.address.toLowerCase();
            Chat chat = chatCache.get(key);
            if (chat == null) chat = db.findChatByAddress(r.address);
            boolean ad = !r.mine && db.settings.spamFilter && SpamFilter.isAd(r.body);
            if (chat == null) {
                chat = new Chat();
                chat.id = Db.newId("chat_");
                chat.address = r.address;
                chat.createdAt = r.time;
                if (ad && contact == null) {
                    chat.type = Chat.SPAM;
                    chat.folder = Chat.F_SPAM;
                    chat.title = r.address;
                } else {
                    chat.type = Chat.PERSON;
                    chat.folder = Chat.F_PERSONAL;
                    chat.title = contact != null ? contact.name : r.address;
                }
                db.chats.add(chat);
                appMessages.put(chat, new ArrayList<Message>());
            }
            chatCache.put(key, chat);

            if (isDuplicate(appMessages.get(chat), r)) continue;

            Message m = new Message();
            m.id = r.id;
            m.from = r.mine ? "me" : "them";
            m.text = r.body;
            m.time = r.time;
            m.ad = ad && chat.isSpamFolder();
            chat.messages.add(m);
            touched.add(chat);
            added++;
        }

        for (Chat c : touched) {
            Collections.sort(c.messages, (a, b) -> Long.compare(a.time, b.time));
        }
        db.settings.smsImported = true;
        db.save();
        return added;
    }

    private static boolean isDuplicate(List<Message> own, Raw r) {
        if (own == null) return false;
        String from = r.mine ? "me" : "them";
        for (Message m : own) {
            if (from.equals(m.from) && m.text != null && m.text.trim().equals(r.body.trim())
                    && Math.abs(m.time - r.time) <= DUP_WINDOW_MS) {
                return true;
            }
        }
        return false;
    }
}
