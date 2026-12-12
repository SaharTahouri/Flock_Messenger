package com.flock.app.util;

import android.content.Context;
import android.os.Build;
import android.telephony.SmsManager;

import com.flock.app.data.Chat;
import com.flock.app.data.Contact;
import com.flock.app.data.Db;
import com.flock.app.data.Message;

import java.util.ArrayList;

public class SmsSender {

    /** Sends the text by SMS (to every member for a group) and stores it in the chat. */
    public static boolean send(Context context, Chat chat, String text) {
        Db db = Db.get(context);
        ArrayList<String> targets = new ArrayList<>();
        if (chat.isGroup()) {
            for (String id : chat.memberIds) {
                Contact c = db.findContact(id);
                if (c != null && c.phone != null && !c.phone.isEmpty()) targets.add(c.phone);
            }
        } else if (chat.address != null && !chat.address.isEmpty()) {
            targets.add(chat.address);
        }
        if (targets.isEmpty()) return false;

        try {
            SmsManager sms = Build.VERSION.SDK_INT >= 31
                    ? context.getSystemService(SmsManager.class)
                    : SmsManager.getDefault();
            ArrayList<String> parts = sms.divideMessage(text);
            for (String phone : targets) {
                sms.sendMultipartTextMessage(Fa.latin(phone), null, parts, null, null);
            }
        } catch (Exception e) {
            return false;
        }

        Message m = new Message();
        m.id = Db.newId("m_");
        m.from = "me";
        m.text = text;
        m.time = System.currentTimeMillis();
        chat.add(m);
        db.save();
        return true;
    }
}
