
package com.flock.app.data;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * مدل اطلاعات یک مخاطب در برنامه Flock.

 * این کلاس اطلاعات هر مخاطب را نگهداری می‌کند و امکان تبدیل
 * آن به JSON و بازیابی اطلاعات مخاطب از JSON را فراهم می‌کند.
 */
public class Contact {

    // شناسه اختصاصی مخاطب برای شناسایی آن در اطلاعات ذخیره‌شده برنامه.
    public String id;

    // نام مخاطب که در بخش‌های مختلف برنامه نمایش داده می‌شود.
    public String name;

    // شماره تلفن مخاطب؛ برای ارتباط و شناسایی شماره استفاده می‌شود.
    public String phone;

    // یادداشت دلخواهی که می‌توان برای مخاطب ذخیره کرد.
    // مقدار اولیه رشته خالی است تا در صورت نداشتن یادداشت، null نباشد.
    public String note = "";

    /**
     * منبع اضافه شدن مخاطب به برنامه:
     * "device" یعنی مخاطب از دفترچه تلفن دستگاه وارد شده است.
     * "manual" یعنی مخاطب به‌صورت دستی در برنامه ثبت شده است.
     */
    public String source = "manual";

    // وضعیت مسدود بودن مخاطب؛ مقدار false یعنی مخاطب در حالت عادی است.
    public boolean blocked = false;

    /**
     * تبدیل اطلاعات مخاطب به یک شیء JSON.
     *
     * در این متد یک JSONObject ساخته می‌شود و اطلاعات مخاطب
     * با کلیدهای مشخص داخل آن قرار می‌گیرند.
     * در پایان، شیء JSON ساخته‌شده برگردانده می‌شود.
     *
     * @return اطلاعات مخاطب در قالب JSONObject
     * @throws JSONException در صورت بروز خطا هنگام افزودن اطلاعات به JSON
     */
    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();

        // ذخیره شناسه، نام و شماره تلفن مخاطب.
        o.put("id", id);
        o.put("name", name);
        o.put("phone", phone);

        // ذخیره یادداشت و منبع ثبت مخاطب.
        o.put("note", note);
        o.put("source", source);

        // ذخیره وضعیت مسدود بودن مخاطب به‌صورت مقدار بولی.
        o.put("blocked", blocked);

        return o;
    }

    /**
     * ساخت یک نمونه Contact از اطلاعات موجود در JSON.
     *
     * ابتدا یک مخاطب جدید ساخته می‌شود؛ سپس اطلاعات هر فیلد
     * از کلید متناظر آن در JSON خوانده و داخل نمونه قرار می‌گیرد.
     *
     * برای note، source و blocked مقدار پیش‌فرض مشخص شده است
     * تا در صورت نبودن این کلیدها در JSON، مقدار مناسبی استفاده شود.
     *
     * @param o شیء JSON حاوی اطلاعات مخاطب
     * @return نمونه Contact ساخته‌شده از اطلاعات JSON
     */
    public static Contact fromJson(JSONObject o) {
        Contact c = new Contact();

        // بازیابی شناسه، نام و شماره تلفن.
        c.id = o.optString("id");
        c.name = o.optString("name");
        c.phone = o.optString("phone");

        // اگر یادداشت در JSON وجود نداشته باشد، رشته خالی قرار می‌گیرد.
        c.note = o.optString("note", "");

        // در صورت نبودن اطلاعات منبع، مخاطب به‌عنوان ثبت دستی در نظر گرفته می‌شود.
        c.source = o.optString("source", "manual");

        // اگر وضعیت مسدود بودن ذخیره نشده باشد، مقدار false در نظر گرفته می‌شود.
        c.blocked = o.optBoolean("blocked", false);

        return c;
    }
}
