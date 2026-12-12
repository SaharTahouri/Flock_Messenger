package com.flock.app.util;

public class SpamFilter {
    private static final String[] PATTERNS = {
            "تخفیف", "فروش ویژه", "جایزه", "خرید کنید", "ثبت نام کنید", "ثبت‌نام کنید", "فقط امروز",
            "پیشنهاد شگفت", "کد هدیه", "ارسال رایگان", "لغو11", "لغو ۱۱", "لغو 11", "قرعه کشی",
            "قرعه‌کشی", "http://", "https://"
    };

    public static boolean isAd(String text) {
        if (text == null) return false;
        String t = Fa.latin(text).toLowerCase();
        for (String p : PATTERNS) if (t.contains(p)) return true;
        return false;
    }
}
