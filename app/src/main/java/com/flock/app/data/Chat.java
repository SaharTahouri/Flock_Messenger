
package com.flock.app.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * مدل اطلاعات یک گفتگو در برنامه Flock.
 *
 * هر گفتگو می‌تواند مربوط به یک شخص، یک گروه یا یک فرستنده تبلیغاتی باشد.
 * این کلاس علاوه بر اطلاعات اصلی گفتگو، اعضای گروه و پیام‌های آن را نیز نگهداری می‌کند.
 */
public class Chat {

    // انواع گفتگوها؛ برای مشخص کردن ماهیت هر گفتگو استفاده می‌شوند.
    public static final String PERSON = "person";
    public static final String GROUP = "group";
    public static final String SPAM = "spam";

    // شناسه پوشه‌هایی که گفتگوها در آن‌ها دسته‌بندی می‌شوند.
    public static final String F_PERSONAL = "personal";
    public static final String F_GROUPS = "groups";
    public static final String F_SPAM = "spam";

    // شناسه اختصاصی گفتگو.
    public String id;

    // نوع گفتگو؛ به‌صورت پیش‌فرض یک گفتگوی شخصی در نظر گرفته می‌شود.
    public String type = PERSON;

    // عنوانی که برای گفتگو نمایش داده می‌شود.
    public String title = "";

    /**
     * آدرس یا مشخصات فرستنده گفتگو.
     * برای گفتگوهای شخصی معمولاً شماره تلفن و برای گفتگوهای تبلیغاتی
     * می‌تواند نام فرستنده باشد.
     */
    public String address = "";

    // پوشه‌ای که گفتگو در آن قرار می‌گیرد؛ مقدار پیش‌فرض پوشه شخصی است.
    public String folder = F_PERSONAL;

    // رنگ اختصاص‌یافته به گفتگو برای استفاده در رابط کاربری.
    public String color = "mint";

    // توضیحات مربوط به گفتگو.
    public String description = "";

    // تعداد پیام‌های خوانده‌نشده این گفتگو.
    public int unread = 0;

    // مشخص می‌کند اعلان‌های مربوط به این گفتگو بی‌صدا شده‌اند یا خیر.
    public boolean muted = false;

    // زمان ایجاد گفتگو؛ هنگام ساخت نمونه، زمان فعلی سیستم ثبت می‌شود.
    public long createdAt = System.currentTimeMillis();

    /**
     * فهرست شناسه اعضای گفتگو.
     *
     * در گفتگوهای گروهی، شناسه مخاطبین عضو گروه در این لیست قرار می‌گیرد.
     * final بودن یعنی خود شیء لیست قابل جایگزینی نیست،
     * اما می‌توان اعضای آن را اضافه یا حذف کرد.
     */
    public final List<String> memberIds = new ArrayList<>();

    /**
     * فهرست پیام‌های موجود در گفتگو.
     *
     * هر عضو این لیست یک نمونه از کلاس Message است
     * و اطلاعات کامل یک پیام را نگهداری می‌کند.
     */
    public final List<Message> messages = new ArrayList<>();

    /**
     * بررسی می‌کند که گفتگوی فعلی از نوع گروهی است یا خیر.
     *
     * نوع گفتگو با مقدار ثابت GROUP مقایسه می‌شود.
     * استفاده از equals روی مقدار ثابت باعث می‌شود
     * در صورت null بودن type خطای NullPointerException رخ ندهد.
     *
     * @return اگر گفتگو گروهی باشد true، در غیر این صورت false
     */
    public boolean isGroup() {
        return GROUP.equals(type);
    }

    /**
     * بررسی می‌کند که گفتگو در پوشه پیام‌های مزاحم قرار دارد یا خیر.
     *
     * این متد مقدار folder را با شناسه پوشه F_SPAM مقایسه می‌کند.
     *
     * @return اگر گفتگو در پوشه spam باشد true، در غیر این صورت false
     */
    public boolean isSpamFolder() {
        return F_SPAM.equals(folder);
    }

    /**
     * اضافه کردن یک پیام جدید به فهرست پیام‌های گفتگو.
     *
     * پیام دریافتی به انتهای لیست اضافه می‌شود.
     * این متد خودش ترتیب پیام‌ها یا اعتبار پیام را بررسی نمی‌کند.
     *
     * @param m پیام موردنظر برای اضافه شدن به گفتگو
     */
    public void add(Message m) {
        messages.add(m);
    }

    /**
     * به دست آوردن زمان آخرین فعالیت ثبت‌شده در گفتگو.
     *
     * اگر گفتگو هنوز پیامی نداشته باشد، زمان ایجاد آن برگردانده می‌شود.
     * در غیر این صورت، زمان پیام موجود در آخرین خانه لیست messages برگردانده می‌شود.
     *
     * @return زمان ایجاد گفتگو یا زمان آخرین پیام موجود در لیست
     */
    public long lastTime() {
        return messages.isEmpty() ? createdAt : messages.get(messages.size() - 1).time;
    }

    /**
     * تولید متن پیش‌نمایش گفتگو برای نمایش در فهرست چت‌ها.
     *
     * اگر گفتگو پیام نداشته باشد، عبارت «گفتگوی تازه» برگردانده می‌شود.
     *
     * در گفتگوهای گروهی، اگر آخرین پیام دریافتی باشد و نام فرستنده
     * نیز موجود باشد، نام فرستنده به ابتدای متن پیام اضافه می‌شود.
     *
     * در سایر حالت‌ها فقط متن آخرین پیام برگردانده می‌شود.
     *
     * @return متن مناسب برای نمایش به‌عنوان پیش‌نمایش گفتگو
     */
    public String preview() {

        // گفتگویی که هنوز پیامی ندارد، پیش‌نمایش مخصوص خود را نمایش می‌دهد.
        if (messages.isEmpty()) return "گفتگوی تازه";

        // آخرین پیام از انتهای لیست پیام‌ها دریافت می‌شود.
        Message m = messages.get(messages.size() - 1);

        // در گروه، برای پیام دریافتی نام فرستنده کنار متن نمایش داده می‌شود.
        // شرط null و خالی نبودن sender از اضافه شدن برچسب نامعتبر جلوگیری می‌کند.
        if (isGroup() && !m.isMe() && m.sender != null && !m.sender.isEmpty()) {
            return m.sender + ": " + m.text;
        }

        // در سایر حالت‌ها فقط متن پیام برگردانده می‌شود.
        return m.text;
    }

    /**
     * تبدیل اطلاعات کامل گفتگو به یک شیء JSON.
     *
     * ابتدا اطلاعات اصلی گفتگو ذخیره می‌شوند.
     * سپس اعضای گفتگو و پیام‌های آن به دو آرایه JSON تبدیل شده
     * و به شیء اصلی اضافه می‌شوند.
     *
     * برای تبدیل هر پیام از متد toJson کلاس Message استفاده می‌شود.
     *
     * @return شیء JSONObject شامل اطلاعات گفتگو، اعضا و پیام‌ها
     * @throws JSONException در صورت بروز خطا هنگام ساخت JSON
     */
    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();

        // ذخیره مشخصات اصلی گفتگو.
        o.put("id", id);
        o.put("type", type);
        o.put("title", title);
        o.put("address", address);
        o.put("folder", folder);
        o.put("color", color);
        o.put("description", description);
        o.put("unread", unread);
        o.put("muted", muted);
        o.put("createdAt", createdAt);

        // تبدیل شناسه اعضای گفتگو به آرایه JSON.
        JSONArray members = new JSONArray();

        // هر شناسه به‌صورت یک مقدار جداگانه وارد آرایه می‌شود.
        for (String m : memberIds) members.put(m);

        o.put("memberIds", members);

        // تبدیل پیام‌های گفتگو به آرایه JSON.
        JSONArray msgs = new JSONArray();

        // هر پیام با استفاده از متد toJson کلاس Message تبدیل می‌شود.
        for (Message m : messages) msgs.put(m.toJson());

        o.put("messages", msgs);

        return o;
    }

    /**
     * بازیابی یک گفتگو از اطلاعات JSON.
     *
     * ابتدا یک نمونه جدید از Chat ساخته می‌شود.
     * سپس اطلاعات اصلی، اعضا و پیام‌های آن از JSON خوانده می‌شوند.
     *
     * برای بازیابی پیام‌ها، از متد fromJson کلاس Message استفاده می‌شود.
     *
     * @param o شیء JSON حاوی اطلاعات گفتگو
     * @return نمونه Chat ساخته‌شده از اطلاعات JSON
     */
    public static Chat fromJson(JSONObject o) {
        Chat c = new Chat();

        // بازیابی مشخصات اصلی گفتگو.
        c.id = o.optString("id");
        c.type = o.optString("type", PERSON);
        c.title = o.optString("title");
        c.address = o.optString("address", "");
        c.folder = o.optString("folder", F_PERSONAL);
        c.color = o.optString("color", "mint");
        c.description = o.optString("description", "");
        c.unread = o.optInt("unread", 0);
        c.muted = o.optBoolean("muted", false);

        // اگر زمان ایجاد در JSON موجود نباشد، زمان فعلی سیستم ثبت می‌شود.
        c.createdAt = o.optLong("createdAt", System.currentTimeMillis());

        // بازیابی آرایه شناسه اعضای گفتگو.
        JSONArray members = o.optJSONArray("memberIds");

        // اگر آرایه اعضا وجود داشته باشد، عناصر آن به لیست memberIds اضافه می‌شوند.
        if (members != null) for (int i = 0; i < members.length(); i++) c.memberIds.add(members.optString(i));

        // بازیابی آرایه پیام‌های گفتگو.
        JSONArray msgs = o.optJSONArray("messages");

        // پیمایش پیام‌ها و تبدیل هر عنصر معتبر به یک نمونه Message.
        if (msgs != null) for (int i = 0; i < msgs.length(); i++) {
            JSONObject m = msgs.optJSONObject(i);

            // فقط عناصری که واقعاً یک JSONObject هستند به فهرست پیام‌ها اضافه می‌شوند.
            if (m != null) c.messages.add(Message.fromJson(m));
        }

        return c;
    }
}
