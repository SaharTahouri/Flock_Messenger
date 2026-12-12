package com.flock.app.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Persian digits, phone helpers and date formatting. */
public class Fa {

    public static String digits(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (char c : s.toCharArray()) {
            if (c >= '0' && c <= '9') sb.append((char) ('۰' + (c - '0')));
            else sb.append(c);
        }
        return sb.toString();
    }

    public static String digits(int n) {
        return digits(String.valueOf(n));
    }

    /** Persian / Arabic-Indic digits to 0-9. */
    public static String latin(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (char c : s.toCharArray()) {
            if (c >= '۰' && c <= '۹') sb.append((char) ('0' + (c - '۰')));
            else if (c >= '٠' && c <= '٩') sb.append((char) ('0' + (c - '٠')));
            else sb.append(c);
        }
        return sb.toString();
    }

    /** Last 10 digits of a phone number, so +98912..., 0912... and 98912... all match. */
    public static String phoneKey(String phone) {
        String d = latin(phone).replaceAll("[^0-9]", "");
        if (d.length() > 10) d = d.substring(d.length() - 10);
        return d;
    }

    /** Friendly phone for display: keeps + and digits, converts to Persian digits. */
    public static String phoneShow(String phone) {
        return digits(phone == null ? "" : phone);
    }

    public static String initial(String name) {
        if (name == null) return "؟";
        String t = name.trim();
        if (t.isEmpty()) return "؟";
        return new String(Character.toChars(t.codePointAt(0)));
    }

    public static String clock(long ms) {
        return digits(new SimpleDateFormat("HH:mm", Locale.US).format(new Date(ms)));
    }

    private static String persian(long ms, String pattern) {
        try {
            android.icu.text.SimpleDateFormat f = new android.icu.text.SimpleDateFormat(
                    pattern, new android.icu.util.ULocale("fa_IR@calendar=persian"));
            return f.format(new Date(ms));
        } catch (Throwable t) {
            return digits(new SimpleDateFormat("yyyy/MM/dd", Locale.US).format(new Date(ms)));
        }
    }

    public static String date(long ms) {
        return persian(ms, "d MMMM yyyy");
    }

    /** Time label for the chat list: clock today, "دیروز", weekday this week, otherwise a date. */
    public static String listTime(long ms) {
        Calendar now = Calendar.getInstance();
        Calendar t = Calendar.getInstance();
        t.setTimeInMillis(ms);
        int diff = dayNumber(now) - dayNumber(t);
        if (diff <= 0) return clock(ms);
        if (diff == 1) return "دیروز";
        if (diff < 7) return persian(ms, "EEEE");
        return persian(ms, "d MMMM");
    }

    public static String dayMarker(long ms) {
        Calendar now = Calendar.getInstance();
        Calendar t = Calendar.getInstance();
        t.setTimeInMillis(ms);
        int diff = dayNumber(now) - dayNumber(t);
        if (diff <= 0) return "امروز";
        if (diff == 1) return "دیروز";
        return persian(ms, "d MMMM yyyy");
    }

    public static boolean sameDay(long a, long b) {
        Calendar x = Calendar.getInstance();
        Calendar y = Calendar.getInstance();
        x.setTimeInMillis(a);
        y.setTimeInMillis(b);
        return dayNumber(x) == dayNumber(y);
    }

    private static int dayNumber(Calendar c) {
        return c.get(Calendar.YEAR) * 366 + c.get(Calendar.DAY_OF_YEAR);
    }
}
