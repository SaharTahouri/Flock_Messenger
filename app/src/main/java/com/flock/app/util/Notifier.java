package com.flock.app.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.flock.app.R;
import com.flock.app.data.AppSettings;
import com.flock.app.data.Chat;
import com.flock.app.data.Db;
import com.flock.app.data.Message;
import com.flock.app.ui.ChatActivity;

public class Notifier {
    /** Chat currently on screen: no notification is shown for it. */
    public static String activeChatId = null;

    /** null means silent. */
    public static Uri resolveSound(AppSettings s) {
        if (AppSettings.SOUND_SILENT.equals(s.soundUri)) return null;
        if (AppSettings.SOUND_DEFAULT.equals(s.soundUri) || s.soundUri == null || s.soundUri.isEmpty()) {
            return Settings.System.DEFAULT_NOTIFICATION_URI;
        }
        return Uri.parse(s.soundUri);
    }

    public static void ensureChannel(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        Db db = Db.get(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null || nm.getNotificationChannel(db.settings.channelId) != null) return;
        NotificationChannel ch = new NotificationChannel(db.settings.channelId, "پیام‌ها", NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("اعلان پیام‌های دریافتی");
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        ch.setSound(resolveSound(db.settings), attrs); // null uri = silent
        nm.createNotificationChannel(ch);
    }

    /**
     * Android does not allow changing the sound of an existing channel,
     * so a new channel is created every time the user picks another sound.
     */
    public static void changeSound(Context c, String soundUri, String title) {
        Db db = Db.get(c);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.deleteNotificationChannel(db.settings.channelId);
        }
        db.settings.soundUri = soundUri;
        db.settings.soundTitle = title;
        db.settings.channelId = "flock_msgs_" + System.currentTimeMillis();
        db.save();
        ensureChannel(c);
    }

    public static void preview(Context c) {
        Uri u = resolveSound(Db.get(c).settings);
        if (u == null) {
            Ui.toast(c, "صدا روی بی‌صدا تنظیم شده است");
            return;
        }
        try {
            Ringtone r = RingtoneManager.getRingtone(c, u);
            if (r != null) r.play();
        } catch (Exception ignored) {
        }
    }

    public static void show(Context c, Chat chat, Message m) {
        if (!Perms.hasNotifications(c)) return;
        Db db = Db.get(c);
        ensureChannel(c);

        Intent open = new Intent(c, ChatActivity.class);
        open.putExtra(ChatActivity.EXTRA_CHAT_ID, chat.id);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, chat.id.hashCode(), open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String body = db.settings.preview ? m.text : "پیام جدید";
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, db.settings.channelId)
                .setSmallIcon(R.drawable.ic_chat)
                .setContentTitle(db.displayTitle(chat))
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE);
        if (Build.VERSION.SDK_INT < 26) {
            Uri sound = resolveSound(db.settings);
            if (sound != null) b.setSound(sound);
        }
        try {
            NotificationManagerCompat.from(c).notify(chat.id.hashCode(), b.build());
        } catch (SecurityException ignored) {
        }
    }
}
