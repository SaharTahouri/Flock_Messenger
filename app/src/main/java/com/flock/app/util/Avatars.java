package com.flock.app.util;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

import com.flock.app.data.Chat;

/** Circle avatars drawn in code (initial letter on a soft pastel colour). */
public class Avatars {
    private static final int[] PALETTE = {
            Color.parseColor("#E4F0E9"), Color.parseColor("#ECE8F5"), Color.parseColor("#F5E9E1"),
            Color.parseColor("#E6EEF4"), Color.parseColor("#F3F0DF")};

    public static int groupColor(String name) {
        if ("lilac".equals(name)) return PALETTE[1];
        if ("peach".equals(name)) return PALETTE[2];
        if ("blue".equals(name)) return PALETTE[3];
        if ("yellow".equals(name)) return PALETTE[4];
        return PALETTE[0];
    }

    private static void paint(TextView tv, int color, String text) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        tv.setBackground(d);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#4B5550"));
    }

    public static void bindPerson(TextView tv, String name, String seed) {
        int idx = Math.abs((seed == null ? "" : seed).hashCode()) % PALETTE.length;
        paint(tv, PALETTE[idx], Fa.initial(name));
    }

    public static void bindChat(TextView tv, Chat chat, String displayName) {
        if (chat.isGroup()) paint(tv, groupColor(chat.color), "👥");
        else if (chat.isSpamFolder()) paint(tv, PALETTE[2], "📢");
        else bindPerson(tv, displayName, chat.id);
    }
}
