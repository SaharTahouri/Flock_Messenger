package com.flock.app.util;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract;

import com.flock.app.data.Contact;
import com.flock.app.data.Db;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Reads the phone book on a background thread and merges it into the JSON database. */
public class ContactsImporter {
    private static final ExecutorService POOL = Executors.newSingleThreadExecutor();

    public interface Done {
        void onDone(int added);
    }

    public static void importDevice(final Context context, final Done done) {
        final Context app = context.getApplicationContext();
        if (!Perms.hasContacts(app)) {
            if (done != null) done.onDone(0);
            return;
        }
        POOL.execute(() -> {
            final List<Contact> found = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            ContentResolver cr = app.getContentResolver();
            Cursor cur = null;
            try {
                cur = cr.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                                ContactsContract.CommonDataKinds.Phone.NUMBER},
                        null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC");
                if (cur != null) {
                    while (cur.moveToNext()) {
                        String name = cur.getString(0);
                        String number = cur.getString(1);
                        if (name == null || number == null) continue;
                        String key = Fa.phoneKey(number);
                        if (key.isEmpty() || !seen.add(key)) continue;
                        Contact c = new Contact();
                        c.id = "dev_" + key;
                        c.name = name;
                        c.phone = number.replaceAll("\\s", "");
                        c.source = "device";
                        found.add(c);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (cur != null) cur.close();
            }
            new Handler(Looper.getMainLooper()).post(() -> {
                Db db = Db.get(app);
                int added = 0;
                for (Contact c : found) {
                    Contact existing = db.findContactByPhone(c.phone);
                    if (existing == null) {
                        db.contacts.add(c);
                        added++;
                    } else if ("device".equals(existing.source)) {
                        existing.name = c.name;
                    }
                }
                db.save();
                if (done != null) done.onDone(added);
            });
        });
    }
}
