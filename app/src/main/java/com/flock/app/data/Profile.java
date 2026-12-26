
package com.flock.app.data;

import org.json.JSONException;
import org.json.JSONObject;

/**
  مدل اطلاعات پروفایل صاحب برنامه.
  این کلاس اطلاعات اصلی کاربر را نگهداری می‌کند و امکان تبدیل
  اطلاعات پروفایل به فرمت JSON و بازیابی آن از JSON را فراهم می‌کند.

  طبق توضیح کد اصلی، این پروفایل در صفحه Onboarding ایجاد می‌شود.
 */
public class Profile {

    // شناسه اختصاصی پروفایل.
    public String id = "";

    // نام نمایشی صاحب پروفایل.
    public String name = "";

    // شماره تلفن صاحب پروفایل.
    public String phone = "";

    // متن معرفی یا توضیحات کوتاه پروفایل.
    public String bio = "";

    // زمان ایجاد یا پیوستن پروفایل؛ بر حسب میلی‌ثانیه یا واحد زمانی تعیین‌شده در بخش استفاده‌کننده.
    public long joinedAt = 0;

    // مشخص می‌کند فرایند راه‌اندازی اولیه (Onboarding) تکمیل شده است یا خیر.
    public boolean onboarded = false;

    /**
     * تبدیل اطلاعات فعلی پروفایل به یک شیء JSON.
     *
     * تمام فیلدهای پروفایل با کلیدهای مشخص در شیء JSON ذخیره می‌شوند.
     *
     * @return شیء JSONObject شامل اطلاعات پروفایل
     * @throws JSONException در صورت بروز خطا هنگام افزودن مقادیر به JSON
     */
    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();

        o.put("id", id);
        o.put("name", name);
        o.put("phone", phone);
        o.put("bio", bio);
        o.put("joinedAt", joinedAt);
        o.put("onboarded", onboarded);

        return o;
    }

    /**
     * ساخت یک نمونه Profile از روی اطلاعات JSON.

     * برای خواندن مقادیر از متدهای opt استفاده شده است؛
     * بنابراین اگر کلیدی وجود نداشته باشد، مقدار پیش‌فرض تعیین‌شده
     * برای آن فیلد استفاده می‌شود.

     * اگر ورودی null باشد، یک پروفایل با مقادیر پیش‌فرض برگردانده می‌شود.

     * @param o شیء JSON حاوی اطلاعات پروفایل
     * @return نمونه بازیابی‌شده Profile
     */
    public static Profile fromJson(JSONObject o) {
        Profile p = new Profile();

        if (o == null) return p;

        p.id = o.optString("id", "");
        p.name = o.optString("name", "");
        p.phone = o.optString("phone", "");
        p.bio = o.optString("bio", "");
        p.joinedAt = o.optLong("joinedAt", 0);
        p.onboarded = o.optBoolean("onboarded", false);

        return p;
    }
}
