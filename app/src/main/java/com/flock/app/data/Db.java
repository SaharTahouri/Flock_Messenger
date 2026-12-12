package com.flock.app.data;

import android.content.Context;

import com.flock.app.util.Fa;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The whole database is ONE json file: files/flock_db.json
 * {
 *   "version": 1,
 *   "profile":  {...},
 *   "settings": {...},
 *   "contacts": [ {...}, ... ],
 *   "chats":    [ {..., "messages": [ {...} ] }, ... ]
 * }
 * Everything is accessed from the main thread; writing to disk happens on a background thread.
 */
public class Db {
    private static Db instance;

    public static synchronized Db get(Context context) {
        if (instance == null) instance = new Db(context.getApplicationContext());
        return instance;
    }

    private final File file;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final List<Runnable> observers = new ArrayList<>();

    public Profile profile = new Profile();
    public AppSettings settings = new AppSettings();
    public final List<Contact> contacts = new ArrayList<>();
    public final List<Chat> chats = new ArrayList<>();

    private Db(Context context) {
        file = new File(context.getFilesDir(), "flock_db.json");
        load();
    }

    // ------------------------------------------------------------------ persistence

    private void load() {
        if (!file.exists()) return;
        try {
            FileInputStream in = new FileInputStream(file);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            JSONObject root = new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8));
            profile = Profile.fromJson(root.optJSONObject("profile"));
            settings = AppSettings.fromJson(root.optJSONObject("settings"));
            JSONArray cs = root.optJSONArray("contacts");
            if (cs != null) for (int i = 0; i < cs.length(); i++) {
                JSONObject o = cs.optJSONObject(i);
                if (o != null) contacts.add(Contact.fromJson(o));
            }
            JSONArray ch = root.optJSONArray("chats");
            if (ch != null) for (int i = 0; i < ch.length(); i++) {
                JSONObject o = ch.optJSONObject(i);
                if (o != null) chats.add(Chat.fromJson(o));
            }
        } catch (Exception e) {
            // corrupted file: keep a copy and start fresh instead of crashing
            file.renameTo(new File(file.getParentFile(), "flock_db.corrupt.json"));
            profile = new Profile();
            settings = new AppSettings();
            contacts.clear();
            chats.clear();
        }
    }

    /** Saves to disk (background) and tells every screen to refresh. */
    public void save() {
        try {
            JSONObject root = new JSONObject();
            root.put("version", 1);
            root.put("profile", profile.toJson());
            root.put("settings", settings.toJson());
            JSONArray cs = new JSONArray();
            for (Contact c : contacts) cs.put(c.toJson());
            root.put("contacts", cs);
            JSONArray ch = new JSONArray();
            for (Chat c : chats) ch.put(c.toJson());
            root.put("chats", ch);
            final String json = root.toString();
            io.execute(() -> {
                try {
                    File tmp = new File(file.getParentFile(), "flock_db.json.tmp");
                    FileOutputStream out = new FileOutputStream(tmp);
                    out.write(json.getBytes(StandardCharsets.UTF_8));
                    out.getFD().sync();
                    out.close();
                    tmp.renameTo(file);
                } catch (Exception ignored) {
                }
            });
        } catch (Exception ignored) {
        }
        for (Runnable r : new ArrayList<>(observers)) r.run();
    }

    public void addObserver(Runnable r) {
        if (!observers.contains(r)) observers.add(r);
    }

    public void removeObserver(Runnable r) {
        observers.remove(r);
    }

    // ------------------------------------------------------------------ queries

    public static String newId(String prefix) {
        return prefix + UUID.randomUUID().toString().substring(0, 8);
    }

    public Chat findChat(String id) {
        if (id == null) return null;
        for (Chat c : chats) if (id.equals(c.id)) return c;
        return null;
    }

    public Contact findContact(String id) {
        if (id == null) return null;
        for (Contact c : contacts) if (id.equals(c.id)) return c;
        return null;
    }

    public Contact findContactByPhone(String phone) {
        String key = Fa.phoneKey(phone);
        if (key.isEmpty()) return null;
        for (Contact c : contacts) if (key.equals(Fa.phoneKey(c.phone))) return c;
        return null;
    }

    /** Finds the 1:1 / spam chat for a phone number or an alphanumeric sender. */
    public Chat findChatByAddress(String address) {
        String key = Fa.phoneKey(address);
        for (Chat c : chats) {
            if (c.isGroup()) continue;
            if (!key.isEmpty() && key.equals(Fa.phoneKey(c.address))) return c;
            if (key.isEmpty() && address != null && address.equalsIgnoreCase(c.address)) return c;
        }
        return null;
    }

    /** Opens the chat of a contact, creating it the first time. */
    public Chat chatForContact(Contact contact) {
        Chat chat = findChatByAddress(contact.phone);
        if (chat == null) {
            chat = new Chat();
            chat.id = newId("chat_");
            chat.type = Chat.PERSON;
            chat.title = contact.name;
            chat.address = contact.phone;
            chat.folder = Chat.F_PERSONAL;
            chats.add(chat);
            save();
        }
        return chat;
    }

    public List<Chat> sortedChats() {
        List<Chat> list = new ArrayList<>(chats);
        Collections.sort(list, new Comparator<Chat>() {
            @Override
            public int compare(Chat a, Chat b) {
                return Long.compare(b.lastTime(), a.lastTime());
            }
        });
        return list;
    }

    public List<Contact> sortedContacts() {
        List<Contact> list = new ArrayList<>(contacts);
        Collections.sort(list, new Comparator<Contact>() {
            @Override
            public int compare(Contact a, Contact b) {
                return a.name.compareToIgnoreCase(b.name);
            }
        });
        return list;
    }

    /** Title shown for a chat; follows the contact name if the number was saved later. */
    public String displayTitle(Chat chat) {
        if (chat.isGroup()) return chat.title;
        Contact c = findContactByPhone(chat.address);
        return c != null ? c.name : (chat.title == null || chat.title.isEmpty() ? chat.address : chat.title);
    }
}
