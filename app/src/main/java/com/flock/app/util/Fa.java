
package com.flock.app.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * مجموعه ابزارهای مربوط به ارقام فارسی، شماره تلفن و قالب‌بندی تاریخ و زمان.
 *
 * تمام متدهای این کلاس static هستند؛ بنابراین برای استفاده از آن‌ها
 * نیازی به ساخت نمونه‌ای از کلاس Fa نیست.
 */
public class Fa {

    /**
     * تبدیل ارقام انگلیسی موجود در یک رشته به ارقام فارسی.
     *
     * @param s رشته ورودی که ممکن است شامل ارقام انگلیسی باشد.
     * @return رشته‌ای با ارقام فارسی؛ در صورت null بودن ورودی، رشته خالی برمی‌گردد.
     */
    public static String digits(String s) {

        // برای جلوگیری از خطا هنگام دریافت مقدار null،
        // در این حالت یک رشته خالی برگردانده می‌شود.
        if (s == null) return "";

        // StringBuilder برای ساخت رشته خروجی استفاده می‌شود.
        // ظرفیت اولیه آن برابر طول رشته ورودی در نظر گرفته شده است.
        StringBuilder sb = new StringBuilder(s.length());

        // تمام نویسه‌های رشته ورودی به‌ترتیب بررسی می‌شوند.
        for (char c : s.toCharArray()) {

            // اگر نویسه بین ارقام انگلیسی 0 تا 9 باشد،
            // با استفاده از اختلاف آن با '0'، رقم متناظر فارسی ساخته می‌شود.
            if (c >= '0' && c <= '9')
                sb.append((char) ('۰' + (c - '0')));

                // نویسه‌هایی که رقم انگلیسی نیستند، بدون تغییر به خروجی اضافه می‌شوند.
            else
                sb.append(c);
        }

        // رشته ساخته‌شده به‌عنوان نتیجه برگردانده می‌شود.
        return sb.toString();
    }

    /**
     * نسخه عددی متد digits.
     *
     * ابتدا عدد صحیح به رشته تبدیل می‌شود و سپس همان منطق تبدیل
     * ارقام انگلیسی به فارسی روی آن اجرا می‌شود.
     *
     * @param n عدد صحیح ورودی
     * @return نمایش رشته‌ای عدد با ارقام فارسی
     */
    public static String digits(int n) {
        return digits(String.valueOf(n));
    }

    /**
     * تبدیل ارقام فارسی و عربی به ارقام انگلیسی.
     *
     * این متد برای یکسان‌سازی ارقام هنگام پردازش یا مقایسه رشته‌ها
     * کاربرد دارد.
     *
     * @param s رشته ورودی
     * @return رشته‌ای که ارقام فارسی و عربی آن به ارقام 0 تا 9 تبدیل شده‌اند.
     */
    public static String latin(String s) {

        // ورودی null به رشته خالی تبدیل می‌شود.
        if (s == null) return "";

        // ساخت رشته خروجی با ظرفیت اولیه برابر طول ورودی.
        StringBuilder sb = new StringBuilder(s.length());

        // بررسی تک‌تک نویسه‌های رشته.
        for (char c : s.toCharArray()) {

            // تشخیص ارقام فارسی و تبدیل آن‌ها به ارقام انگلیسی.
            if (c >= '۰' && c <= '۹')
                sb.append((char) ('0' + (c - '۰')));

                // تشخیص ارقام عربی و تبدیل آن‌ها به ارقام انگلیسی.
            else if (c >= '٠' && c <= '٩')
                sb.append((char) ('0' + (c - '٠')));

                // سایر نویسه‌ها بدون تغییر حفظ می‌شوند.
            else
                sb.append(c);
        }

        return sb.toString();
    }

    /**
     * تولید کلید یکسان برای شماره تلفن.
     *
     * ارقام شماره ابتدا به انگلیسی تبدیل می‌شوند و سپس تمام نویسه‌های
     * غیرعددی حذف می‌شوند. اگر طول شماره بیشتر از 10 رقم باشد،
     * فقط 10 رقم انتهایی آن نگه داشته می‌شود.
     *
     * این روش کمک می‌کند شکل‌های مختلف یک شماره، مانند شماره دارای
     * پیش‌شماره کشور یا صفر ابتدایی، در بسیاری از موارد قابل مقایسه باشند.
     *
     * @param phone شماره تلفن ورودی
     * @return رشته‌ای شامل ارقام شماره پس از یکسان‌سازی
     */
    public static String phoneKey(String phone) {

        // تبدیل ارقام فارسی و عربی به انگلیسی و حذف تمام نویسه‌های غیرعددی.
        String d = latin(phone).replaceAll("[^0-9]", "");

        // اگر شماره بیش از 10 رقم داشته باشد،
        // فقط 10 رقم انتهایی آن برای مقایسه نگه داشته می‌شود.
        if (d.length() > 10)
            d = d.substring(d.length() - 10);

        return d;
    }

    /**
     * آماده‌سازی شماره تلفن برای نمایش در رابط کاربری.
     *
     * برخلاف phoneKey، این متد نویسه‌های شماره را پاک‌سازی نمی‌کند؛
     * فقط ارقام انگلیسی را به فارسی تبدیل می‌کند.
     *
     * @param phone شماره تلفن
     * @return شماره با ارقام فارسی؛ در صورت null بودن ورودی، رشته خالی
     */
    public static String phoneShow(String phone) {
        return digits(phone == null ? "" : phone);
    }

    /**
     * استخراج اولین نویسه قابل نمایش از نام.
     *
     * ابتدا فاصله‌های ابتدا و انتهای نام حذف می‌شوند.
     * سپس اولین Unicode code point رشته استخراج می‌شود.
     *
     * استفاده از codePointAt و Character.toChars باعث می‌شود
     * نویسه‌های خارج از محدوده یک char نیز به‌درستی مدیریت شوند.
     *
     * @param name نام ورودی
     * @return اولین نویسه نام یا علامت «؟» در صورت خالی یا null بودن نام
     */
    public static String initial(String name) {

        // در صورت null بودن نام، علامت جایگزین برگردانده می‌شود.
        if (name == null) return "؟";

        // حذف فاصله‌های ابتدا و انتهای نام.
        String t = name.trim();

        // اگر پس از حذف فاصله‌ها رشته خالی باشد،
        // امکان استخراج نویسه ابتدایی وجود ندارد.
        if (t.isEmpty()) return "؟";

        // دریافت اولین Unicode code point و تبدیل آن به رشته.
        return new String(Character.toChars(t.codePointAt(0)));
    }

    /**
     * تبدیل زمان بر حسب میلی‌ثانیه به ساعت قابل نمایش.
     *
     * الگوی HH:mm ساعت را به شکل 24 ساعته و بدون نمایش ثانیه قالب‌بندی می‌کند.
     * در پایان، ارقام انگلیسی ساعت به فارسی تبدیل می‌شوند.
     *
     * @param ms زمان بر حسب میلی‌ثانیه از مبنای Unix
     * @return ساعت قالب‌بندی‌شده با ارقام فارسی
     */
    public static String clock(long ms) {
        return digits(new SimpleDateFormat("HH:mm", Locale.US).format(new Date(ms)));
    }

    /**
     * قالب‌بندی تاریخ با استفاده از تقویم فارسی.
     *
     * این متد از کلاس‌های ICU اندروید و Locale فارسی با تقویم Persian
     * استفاده می‌کند. اگر اجرای این قالب‌بندی با خطا مواجه شود،
     * تاریخ با قالب میلادی yyyy/MM/dd برگردانده می‌شود.
     *
     * @param ms زمان بر حسب میلی‌ثانیه
     * @param pattern الگوی مورد استفاده برای قالب‌بندی تاریخ
     * @return تاریخ قالب‌بندی‌شده
     */
    private static String persian(long ms, String pattern) {
        try {

            // ساخت قالب‌بند تاریخ ICU با زبان فارسی و تقویم شمسی.
            android.icu.text.SimpleDateFormat f =
                    new android.icu.text.SimpleDateFormat(
                            pattern,
                            new android.icu.util.ULocale("fa_IR@calendar=persian")
                    );

            // تبدیل زمان ورودی به رشته تاریخ مطابق الگوی درخواست‌شده.
            return f.format(new Date(ms));

        } catch (Throwable t) {

            // در صورت بروز هر نوع Throwable،
            // از قالب‌بندی میلادی به‌عنوان مسیر جایگزین استفاده می‌شود.
            // ارقام تاریخ جایگزین نیز به فارسی تبدیل می‌شوند.
            return digits(new SimpleDateFormat("yyyy/MM/dd", Locale.US).format(new Date(ms)));
        }
    }

    /**
     * تولید تاریخ فارسی با قالب روز، نام ماه و سال.
     *
     * این متد از تابع داخلی persian استفاده می‌کند و الگوی
     * d MMMM yyyy را به آن می‌دهد.
     *
     * @param ms زمان بر حسب میلی‌ثانیه
     * @return تاریخ فارسی
     */
    public static String date(long ms) {
        return persian(ms, "d MMMM yyyy");
    }

    /**
     * تولید برچسب زمان برای نمایش در فهرست گفتگوها.
     *
     * با مقایسه روز تاریخ ورودی با روز جاری، یکی از حالت‌های زیر انتخاب می‌شود:
     * - امروز: نمایش ساعت
     * - دیروز: نمایش عبارت «دیروز»
     * - کمتر از هفت روز فاصله: نمایش نام روز هفته
     * - در سایر حالت‌ها: نمایش روز و نام ماه
     *
     * @param ms زمان آخرین فعالیت یا پیام بر حسب میلی‌ثانیه
     * @return برچسب مناسب برای نمایش در فهرست گفتگوها
     */
    public static String listTime(long ms) {

        // دریافت تاریخ و زمان فعلی دستگاه.
        Calendar now = Calendar.getInstance();

        // ساخت Calendar جداگانه برای زمان ورودی.
        Calendar t = Calendar.getInstance();
        t.setTimeInMillis(ms);

        // محاسبه اختلاف شماره روز بین تاریخ فعلی و تاریخ ورودی.
        int diff = dayNumber(now) - dayNumber(t);

        // اگر اختلاف صفر یا منفی باشد، ساعت نمایش داده می‌شود.
        if (diff <= 0) return clock(ms);

        // اگر اختلاف دقیقاً یک روز باشد، عبارت «دیروز» نمایش داده می‌شود.
        if (diff == 1) return "دیروز";

        // برای فاصله کمتر از هفت روز، نام روز هفته نمایش داده می‌شود.
        if (diff < 7) return persian(ms, "EEEE");

        // برای تاریخ‌های قدیمی‌تر، روز و نام ماه نمایش داده می‌شود.
        return persian(ms, "d MMMM");
    }

    /**
     * تولید جداکننده تاریخ برای گروه‌بندی پیام‌ها.
     *
     * تاریخ ورودی با تاریخ روز مقایسه می‌شود:
     * - برای روز جاری، «امروز» برگردانده می‌شود.
     * - برای روز قبل، «دیروز» برگردانده می‌شود.
     * - برای سایر روزها، تاریخ کامل فارسی نمایش داده می‌شود.
     *
     * @param ms زمان پیام بر حسب میلی‌ثانیه
     * @return متن مناسب برای نمایش به‌عنوان نشانگر روز
     */
    public static String dayMarker(long ms) {

        // دریافت تاریخ روز جاری و تاریخ پیام.
        Calendar now = Calendar.getInstance();
        Calendar t = Calendar.getInstance();
        t.setTimeInMillis(ms);

        // محاسبه اختلاف روزها بر اساس تابع dayNumber.
        int diff = dayNumber(now) - dayNumber(t);

        // تعیین عنوان مناسب برای روز جاری و روز گذشته.
        if (diff <= 0) return "امروز";
        if (diff == 1) return "دیروز";

        // برای سایر تاریخ‌ها، روز، ماه و سال به‌صورت فارسی نمایش داده می‌شود.
        return persian(ms, "d MMMM yyyy");
    }

    /**
     * بررسی اینکه دو زمان متعلق به یک روز هستند یا خیر.
     *
     * این متد هر دو زمان را به Calendar تبدیل می‌کند
     * و شماره روز محاسبه‌شده آن‌ها را با هم مقایسه می‌کند.
     *
     * @param a زمان اول بر حسب میلی‌ثانیه
     * @param b زمان دوم بر حسب میلی‌ثانیه
     * @return در صورت یکسان بودن شماره روز، true؛ در غیر این صورت false
     */
    public static boolean sameDay(long a, long b) {

        // ساخت دو نمونه مستقل برای نگهداری تاریخ‌های ورودی.
        Calendar x = Calendar.getInstance();
        Calendar y = Calendar.getInstance();

        // تنظیم زمان هر Calendar بر اساس مقدار ورودی.
        x.setTimeInMillis(a);
        y.setTimeInMillis(b);

        // مقایسه شماره روز دو تاریخ.
        return dayNumber(x) == dayNumber(y);
    }

    /**
     * محاسبه یک عدد برای شناسایی روز تقویمی.
     *
     * مقدار سال در 366 ضرب و شماره روز در همان سال به آن اضافه می‌شود.
     * این عدد در متدهای listTime، dayMarker و sameDay برای مقایسه تاریخ‌ها
     * مورد استفاده قرار می‌گیرد.
     *
     * @param c شیء Calendar حاوی تاریخ موردنظر
     * @return عدد محاسبه‌شده بر اساس سال و روز سال
     */
    private static int dayNumber(Calendar c) {
        return c.get(Calendar.YEAR) * 366 + c.get(Calendar.DAY_OF_YEAR);
    }
}
