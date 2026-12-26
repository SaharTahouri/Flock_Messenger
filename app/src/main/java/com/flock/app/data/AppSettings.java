
package com.flock.app.data;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * مدل تنظیمات برنامه Flock.

 * این کلاس مقادیر مربوط به تنظیمات عمومی برنامه، فیلتر پیامک،
 * اعلان‌ها و وضعیت برخی عملیات و درخواست‌های مجوز را نگهداری می‌کند.

 * همچنین امکان تبدیل تنظیمات به JSON و بازیابی آن‌ها از JSON را فراهم می‌کند.
 */
public class AppSettings {

    // مقدار پیش‌فرض برای صدای اعلان.
    public static final String SOUND_DEFAULT = "default";

    // مقدار نشان‌دهنده بی‌صدا بودن اعلان‌ها.
    public static final String SOUND_SILENT = "silent";

    // فعال یا غیرفعال بودن فیلتر پیامک‌های مزاحم.
    public boolean spamFilter = true;

    // مشخص می‌کند پیامک‌های شناسایی‌شده به‌عنوان مزاحم به‌صورت بی‌صدا مدیریت شوند یا خیر.
    public boolean spamSilent = true;

    // فعال یا غیرفعال بودن نمایش پیش‌نمایش پیام‌ها.
    public boolean preview = true;

    /**
     * شناسه یا آدرس صدای انتخاب‌شده برای اعلان.

     * مقادیر قابل استفاده طبق توضیح کد:
     * - "default": صدای پیش‌فرض سیستم
     * - "silent": بدون صدا
     * - content:// URI: آدرس محتوایی صدای انتخاب‌شده توسط کاربر
     */
    public String soundUri = SOUND_DEFAULT;

    // عنوان نمایشی صدای انتخاب‌شده در رابط کاربری.
    public String soundTitle = "پیش‌فرض سیستم";

    /**
     * شناسه کانال اعلان برنامه.

     * طبق توضیح کد، با هر بار تغییر صدای اعلان،
     * یک شناسه جدید برای کانال تولید می‌شود.
     */
    public String channelId = "flock_msgs_1";

    // مشخص می‌کند درخواست برخی مجوزهای برنامه قبلاً انجام شده است یا خیر.
    public boolean permsAsked = false;

    /**
     * این وضعیت برای جلوگیری از درخواست مجدد
     * مجوز پس از رد شدن آن استفاده می‌شود.
     */
    public boolean smsPermAsked = false;

    /**
      مشخص می‌کند پیامک‌های موجود در صندوق ورودی و ارسالی دستگاه
      قبلاً به برنامه وارد شده‌اند یا خیر.
     */
    public boolean smsImported = false;

    /**
      تبدیل تنظیمات فعلی برنامه به یک شیء JSON.

     * تمام فیلدهای تنظیمات در قالب کلید و مقدار
     * به شیء JSONObject اضافه می‌شوند.
     *
     * @return شیء JSONObject شامل تنظیمات برنامه
     * @throws JSONException در صورت بروز خطا هنگام ساخت JSON
     */
    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();

        o.put("spamFilter", spamFilter);
        o.put("spamSilent", spamSilent);
        o.put("preview", preview);
        o.put("soundUri", soundUri);
        o.put("soundTitle", soundTitle);
        o.put("channelId", channelId);
        o.put("permsAsked", permsAsked);
        o.put("smsPermAsked", smsPermAsked);
        o.put("smsImported", smsImported);

        return o;
    }

    /**
     * بازیابی تنظیمات برنامه از یک شیء JSON.

     * برای خواندن مقادیر از متدهای opt استفاده شده است؛
     * در نتیجه اگر کلیدی در JSON وجود نداشته باشد،

     * اگر ورودی null باشد، یک نمونه با تنظیمات پیش‌فرض برگردانده می‌شود.

     * @param o شیء JSON حاوی تنظیمات برنامه
     * @return نمونه بازیابی‌شده AppSettings
     */
    public static AppSettings fromJson(JSONObject o) {
        AppSettings s = new AppSettings();

        if (o == null) return s;

        s.spamFilter = o.optBoolean("spamFilter", true);
        s.spamSilent = o.optBoolean("spamSilent", true);
        s.preview = o.optBoolean("preview", true);
        s.soundUri = o.optString("soundUri", SOUND_DEFAULT);
        s.soundTitle = o.optString("soundTitle", "پیش‌فرض سیستم");
        s.channelId = o.optString("channelId", "flock_msgs_1");
        s.permsAsked = o.optBoolean("permsAsked", false);
        s.smsPermAsked = o.optBoolean("smsPermAsked", false);
        s.smsImported = o.optBoolean("smsImported", false);

        return s;
    }
}
