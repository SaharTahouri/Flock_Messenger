package com.flock.app.util;

import android.content.Context;

import com.flock.app.data.Chat;
import com.flock.app.data.Contact;
import com.flock.app.data.Db;
import com.flock.app.data.Message;

/** Everything that happens when an SMS arrives (also used by the "test the ad filter" button). */
public class IncomingHandler {

    public static void handle(Context context, String address, String body) {
        Db db = Db.get(context);

        Contact contact = db.findContactByPhone(address);
        if (contact != null && contact.blocked) return;

        boolean ad = db.settings.spamFilter && SpamFilter.isAd(body);
        Chat chat = db.findChatByAddress(address);
        if (chat == null) {
            chat = new Chat();
            chat.id = Db.newId("chat_");
            chat.address = address;
            if (ad && contact == null) {
                chat.type = Chat.SPAM;
                chat.folder = Chat.F_SPAM;
                chat.title = address;
            } else {
                chat.type = Chat.PERSON;
                chat.folder = Chat.F_PERSONAL;
                chat.title = contact != null ? contact.name : address;
            }
            db.chats.add(chat);
        }

        Message m = new Message();
        m.id = Db.newId("m_");
        m.from = "them";
        m.text = body;
        m.time = System.currentTimeMillis();
        m.ad = ad && chat.isSpamFolder();
        chat.add(m);

        boolean isOpen = chat.id.equals(Notifier.activeChatId);
        boolean silentSpam = chat.isSpamFolder() && db.settings.spamSilent;
        if (!isOpen && !chat.isSpamFolder()) chat.unread++;
        db.save();

        if (!isOpen && !silentSpam && !chat.muted) Notifier.show(context, chat, m);
    }
}
