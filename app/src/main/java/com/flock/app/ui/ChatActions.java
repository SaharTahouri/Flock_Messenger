package com.flock.app.ui;

import android.content.Context;
import android.content.Intent;

import androidx.appcompat.app.AlertDialog;

import com.flock.app.data.Chat;
import com.flock.app.data.Contact;
import com.flock.app.data.Db;
import com.flock.app.util.Ui;

/** The "options" dialog of a chat (move to folder, mute, block, delete). Used by the list and the chat screen. */
public class ChatActions {

    public static void show(Context ctx, Chat chat, Runnable afterDelete) {
        Db db = Db.get(ctx);
        String[] items = {
                "انتقال به پوشه شخصی",
                "انتقال به پوشه گروه‌ها",
                "انتقال به هرزنامه",
                chat.muted ? "فعال کردن اعلان‌ها" : "بی‌صدا کردن گفتگو",
                chat.isGroup() ? "جزئیات گروه" : "مسدود کردن شماره",
                "حذف گفتگو"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(ctx)
                .setTitle(db.displayTitle(chat))
                .setItems(items, (d, which) -> {
                    switch (which) {
                        case 0: move(db, chat, Chat.F_PERSONAL); break;
                        case 1: move(db, chat, Chat.F_GROUPS); break;
                        case 2: move(db, chat, Chat.F_SPAM); break;
                        case 3:
                            chat.muted = !chat.muted;
                            db.save();
                            break;
                        case 4:
                            if (chat.isGroup()) {
                                Intent i = new Intent(ctx, GroupDetailsActivity.class);
                                i.putExtra(ChatActivity.EXTRA_CHAT_ID, chat.id);
                                ctx.startActivity(i);
                            } else {
                                block(ctx, db, chat);
                            }
                            break;
                        case 5:
                            db.chats.remove(chat);
                            db.save();
                            if (afterDelete != null) afterDelete.run();
                            break;
                    }
                })
                .setNegativeButton("بستن", null);
        Ui.show(b);
    }

    private static void move(Db db, Chat chat, String folder) {
        chat.folder = folder;
        if (Chat.F_SPAM.equals(folder)) {
            chat.unread = 0;
            chat.muted = true;
        }
        db.save();
    }

    private static void block(Context ctx, Db db, Chat chat) {
        Contact c = db.findContactByPhone(chat.address);
        if (c == null) {
            c = new Contact();
            c.id = Db.newId("c_");
            c.name = db.displayTitle(chat);
            c.phone = chat.address;
            db.contacts.add(c);
        }
        c.blocked = true;
        db.save();
        Ui.toast(ctx, "این شماره مسدود شد");
    }
}
