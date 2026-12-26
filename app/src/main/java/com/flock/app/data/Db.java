
package com.flock.app.data;

// برای دسترسی به مسیر فایل‌های داخلی برنامه و دریافت Application Context.
import android.content.Context;

// برای یکسان‌سازی و آماده‌سازی شماره تلفن‌ها هنگام جست‌وجوی مخاطب و گفتگو.
import com.flock.app.util.Fa;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * مدیریت پایگاه داده داخلی برنامه Flock.
 *
 * تمام اطلاعات اصلی برنامه در یک فایل JSON به نام flock_db.json
 * در حافظه داخلی برنامه ذخیره می‌شوند.
 *
 * ساختار کلی فایل شامل نسخه اطلاعات، پروفایل، تنظیمات،
 * فهرست مخاطبین و فهرست گفتگوها به همراه پیام‌های هر گفتگو است.
 *
 * اطلاعات در حافظه برنامه نگهداری می‌شوند و هنگام ذخیره‌سازی،
 * نوشتن فایل روی یک ترد پس‌زمینه انجام می‌شود.
 */
public class Db {

    // نمونه مشترک دیتابیس؛ بخش‌های مختلف برنامه از همین نمونه استفاده می‌کنند.
    private static Db instance;

    /**
     * دریافت نمونه مشترک دیتابیس.
     *
     * اگر نمونه‌ای از Db ساخته نشده باشد، آن را ایجاد می‌کند.
     * در غیر این صورت همان نمونه قبلی را برمی‌گرداند.
     *
     * synchronized باعث می‌شود ورود هم‌زمان چند ترد به این متد
     * از ایجاد چند نمونه مستقل جلوگیری کند.
     *
     * از Application Context استفاده می‌شود تا نگهداری Context
     * به چرخه عمر یک Activity وابسته نباشد.
     *
     * @param context کانتکست موردنیاز برای دسترسی به فایل‌های برنامه
     * @return نمونه مشترک Db
     */
    public static synchronized Db get(Context context) {
        if (instance == null) instance = new Db(context.getApplicationContext());
        return instance;
    }

    // آدرس فایل اصلی ذخیره‌سازی اطلاعات برنامه.
    private final File file;

    /**
     * صف اجرای عملیات ورودی و خروجی فایل.
     *
     * با استفاده از یک ترد، عملیات نوشتن به‌ترتیب اجرا می‌شوند
     * و چند عملیات ذخیره‌سازی هم‌زمان روی هم نوشته نمی‌شوند.
     */
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    /**
     * فهرست بخش‌هایی که می‌خواهند از تغییرات اطلاعات برنامه مطلع شوند.
     *
     * هر عضو یک Runnable است که هنگام فراخوانی save اجرا می‌شود.
     * بخش‌های مختلف برنامه می‌توانند با ثبت یا حذف Runnable خود،
     * دریافت این اطلاع‌رسانی را مدیریت کنند.
     */
    private final List<Runnable> observers = new ArrayList<>();

    // اطلاعات پروفایل صاحب برنامه.
    public Profile profile = new Profile();

    // تنظیمات فعلی برنامه.
    public AppSettings settings = new AppSettings();

    // فهرست مخاطبین ذخیره‌شده در برنامه.
    public final List<Contact> contacts = new ArrayList<>();

    // فهرست تمام گفتگوها؛ شامل گفتگوهای شخصی، گروهی و تبلیغاتی.
    public final List<Chat> chats = new ArrayList<>();

    /**
     * سازنده خصوصی کلاس.
     *
     * خصوصی بودن سازنده باعث می‌شود بخش‌های دیگر برنامه
     * نتوانند مستقیماً با new یک نمونه جدید از Db بسازند.
     * ساخت نمونه فقط از طریق متد get انجام می‌شود.
     *
     * ابتدا مسیر فایل ذخیره‌سازی مشخص می‌شود و سپس اطلاعات
     * قبلی برنامه از فایل خوانده می‌شوند.
     *
     * @param context کانتکست برنامه
     */
    private Db(Context context) {
        // فایل در فضای اختصاصی برنامه و در مسیر files قرار می‌گیرد.
        file = new File(context.getFilesDir(), "flock_db.json");

        // بارگذاری اطلاعات ذخیره‌شده هنگام ساخته‌شدن نمونه دیتابیس.
        load();
    }

    // ------------------------------------------------------------------
    // بخش Persistence: خواندن اطلاعات از فایل و ذخیره تغییرات روی دیسک
    // ------------------------------------------------------------------

    /**
     * خواندن اطلاعات ذخیره‌شده از فایل JSON.
     *
     * ابتدا وجود فایل بررسی می‌شود. سپس محتوای فایل خوانده شده
     * و به JSONObject تبدیل می‌شود.
     * در ادامه اطلاعات هر بخش با استفاده از متد fromJson
     * کلاس مربوط به خودش بازیابی می‌شوند.
     *
     * اگر فایل وجود نداشته باشد، متد بدون انجام عملیات برمی‌گردد
     * و مقادیر پیش‌فرضی که هنگام ساخت فیلدها تعیین شده‌اند باقی می‌مانند.
     */
    private void load() {

        // اگر فایل دیتابیس هنوز ساخته نشده باشد، چیزی برای خواندن وجود ندارد.
        if (!file.exists()) return;

        try {
            // باز کردن فایل برای خواندن اطلاعات ذخیره‌شده.
            FileInputStream in = new FileInputStream(file);

            // این جریان موقت، داده‌های خوانده‌شده از فایل را جمع‌آوری می‌کند.
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            // بافر ۸ کیلوبایتی برای خواندن مرحله‌ای فایل.
            byte[] buf = new byte[8192];

            // تعداد بایت‌های خوانده‌شده در هر مرحله.
            int n;

            // تا زمانی که داده‌ای از فایل خوانده می‌شود، آن را وارد خروجی می‌کنیم.
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);

            // پس از پایان خواندن، جریان ورودی بسته می‌شود.
            in.close();

            // تبدیل بایت‌های خوانده‌شده به متن UTF-8 و سپس ساخت JSONObject.
            JSONObject root = new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8));

            // بازیابی پروفایل و تنظیمات از بخش‌های مربوط به آن‌ها در JSON.
            profile = Profile.fromJson(root.optJSONObject("profile"));
            settings = AppSettings.fromJson(root.optJSONObject("settings"));

            // دریافت آرایه مخاطبین از فایل.
            JSONArray cs = root.optJSONArray("contacts");

            // اگر آرایه مخاطبین وجود داشته باشد، هر عضو آن به یک Contact تبدیل می‌شود.
            if (cs != null) for (int i = 0; i < cs.length(); i++) {
                JSONObject o = cs.optJSONObject(i);

                // فقط اعضایی که واقعاً JSONObject هستند به فهرست اضافه می‌شوند.
                if (o != null) contacts.add(Contact.fromJson(o));
            }

            // دریافت آرایه گفتگوها از فایل.
            JSONArray ch = root.optJSONArray("chats");

            // تبدیل تک‌تک اعضای آرایه به نمونه Chat.
            if (ch != null) for (int i = 0; i < ch.length(); i++) {
                JSONObject o = ch.optJSONObject(i);

                // اعضای نامعتبر یا غیرآبجکتی نادیده گرفته می‌شوند.
                if (o != null) chats.add(Chat.fromJson(o));
            }

        } catch (Exception e) {

            // اگر خواندن یا تبدیل فایل با خطا مواجه شود،
            // تلاش می‌شود نسخه خراب فایل با نام جداگانه نگهداری شود.
            file.renameTo(new File(file.getParentFile(), "flock_db.corrupt.json"));

            // اطلاعات درون حافظه به مقادیر اولیه برگردانده می‌شوند
            // تا برنامه بتواند بدون اطلاعات قبلی ادامه دهد.
            profile = new Profile();
            settings = new AppSettings();
            contacts.clear();
            chats.clear();
        }
    }

    /**
     * ذخیره اطلاعات فعلی برنامه و اطلاع‌رسانی به Observerها.
     *
     * ابتدا اطلاعات موجود در حافظه به یک JSONObject تبدیل می‌شوند.
     * سپس عملیات نوشتن فایل در ترد پس‌زمینه قرار می‌گیرد.
     *
     * پس از ثبت عملیات ذخیره‌سازی، Observerهای ثبت‌شده اجرا می‌شوند
     * تا بخش‌های مرتبط بتوانند اطلاعات خود را به‌روزرسانی کنند.
     */
    public void save() {
        try {
            // ساخت شیء اصلی JSON که تمام اطلاعات برنامه در آن قرار می‌گیرند.
            JSONObject root = new JSONObject();

            // شماره نسخه ساختار فایل دیتابیس.
            root.put("version", 1);

            // تبدیل پروفایل و تنظیمات به JSON و قرار دادن آن‌ها در ساختار اصلی.
            root.put("profile", profile.toJson());
            root.put("settings", settings.toJson());

            // ساخت آرایه‌ای برای نگهداری اطلاعات تمام مخاطبین.
            JSONArray cs = new JSONArray();

            // تبدیل هر مخاطب به JSON و افزودن آن به آرایه.
            for (Contact c : contacts) cs.put(c.toJson());

            root.put("contacts", cs);

            // ساخت آرایه‌ای برای نگهداری تمام گفتگوها.
            JSONArray ch = new JSONArray();

            // هر گفتگو اطلاعات خودش و پیام‌های داخل آن را به JSON تبدیل می‌کند.
            for (Chat c : chats) ch.put(c.toJson());

            root.put("chats", ch);

            // تبدیل ساختار کامل JSON به رشته.
            // این رشته برای استفاده در ترد پس‌زمینه آماده می‌شود.
            final String json = root.toString();

            // اجرای عملیات نوشتن فایل در ترد پس‌زمینه.
            io.execute(() -> {
                try {
                    // ابتدا اطلاعات در یک فایل موقت نوشته می‌شوند.
                    File tmp = new File(file.getParentFile(), "flock_db.json.tmp");

                    // باز کردن فایل موقت برای نوشتن.
                    FileOutputStream out = new FileOutputStream(tmp);

                    // تبدیل رشته JSON به بایت‌های UTF-8 و نوشتن در فایل.
                    out.write(json.getBytes(StandardCharsets.UTF_8));

                    // اطمینان از ارسال داده‌های بافرشده به فایل روی دیسک.
                    out.getFD().sync();

                    // بستن جریان خروجی پس از پایان نوشتن.
                    out.close();

                    // تلاش برای جایگزینی فایل اصلی با فایل موقت.
                    tmp.renameTo(file);

                } catch (Exception ignored) {
                    // خطاهای عملیات نوشتن در این نسخه نادیده گرفته می‌شوند.
                }
            });

        } catch (Exception ignored) {
            // خطاهای ساخت ساختار JSON نیز در این نسخه نادیده گرفته می‌شوند.
        }

        // اجرای Observerها پس از ثبت عملیات ذخیره‌سازی.
        // از یک کپی موقت استفاده شده تا اجرای Callbackها روی فهرست اصلی
        // در صورت تغییر فهرست Observerها اختلال ایجاد نکند.
        for (Runnable r : new ArrayList<>(observers)) r.run();
    }

    /**
     * ثبت یک Observer برای دریافت اطلاع‌رسانی هنگام ذخیره اطلاعات.
     *
     * اگر همان Runnable قبلاً در فهرست ثبت نشده باشد،
     * به فهرست Observerها اضافه می‌شود.
     *
     * @param r عملیات یا Callback موردنظر برای اجرا هنگام save
     */
    public void addObserver(Runnable r) {
        if (!observers.contains(r)) observers.add(r);
    }

    /**
     * حذف یک Observer از فهرست اطلاع‌رسانی‌ها.
     *
     * پس از حذف، این Runnable در فراخوانی‌های بعدی save اجرا نمی‌شود.
     *
     * @param r Observer موردنظر برای حذف
     */
    public void removeObserver(Runnable r) {
        observers.remove(r);
    }

    // ------------------------------------------------------------------
    // بخش Queries: جست‌وجو و دریافت اطلاعات از داده‌های موجود در حافظه
    // ------------------------------------------------------------------

    /**
     * ساخت شناسه جدید با یک پیشوند مشخص.
     *
     * از UUID تصادفی استفاده می‌شود و فقط ۸ کاراکتر ابتدایی
     * آن به انتهای پیشوند اضافه می‌شوند.
     *
     * برای مثال، با پیشوند "chat_" شناسه‌ای با همین ابتدای ثابت
     * و یک بخش تصادفی ساخته می‌شود.
     *
     * @param prefix پیشوند شناسه
     * @return شناسه تولیدشده
     */
    public static String newId(String prefix) {
        return prefix + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * پیدا کردن گفتگو با استفاده از شناسه آن.
     *
     * فهرست گفتگوها به‌ترتیب بررسی می‌شود و اولین گفتگویی
     * که شناسه‌اش با مقدار ورودی برابر باشد برگردانده می‌شود.
     *
     * @param id شناسه گفتگوی موردنظر
     * @return گفتگوی پیدا‌شده یا null در صورت پیدا نشدن
     */
    public Chat findChat(String id) {

        // شناسه null قابل مقایسه نیست؛ در این حالت نتیجه‌ای وجود ندارد.
        if (id == null) return null;

        for (Chat c : chats) {
            if (id.equals(c.id)) return c;
        }

        return null;
    }

    /**
     * پیدا کردن مخاطب با شناسه اختصاصی او.
     *
     * تمام مخاطبین موجود بررسی می‌شوند تا مخاطبی با شناسه برابر
     * با مقدار ورودی پیدا شود.
     *
     * @param id شناسه مخاطب
     * @return مخاطب پیدا‌شده یا null در صورت نبودن آن
     */
    public Contact findContact(String id) {

        if (id == null) return null;

        for (Contact c : contacts) {
            if (id.equals(c.id)) return c;
        }

        return null;
    }

    /**
     * پیدا کردن مخاطب با استفاده از شماره تلفن.
     *
     * قبل از مقایسه، شماره ورودی و شماره مخاطبین با Fa.phoneKey
     * به یک قالب قابل مقایسه تبدیل می‌شوند.
     * به این ترتیب، تفاوت‌های ظاهری شماره تلفن در جست‌وجو
     * تا حدی که phoneKey پوشش می‌دهد، مانع پیدا شدن مخاطب نمی‌شود.
     *
     * @param phone شماره تلفن مورد جست‌وجو
     * @return مخاطب پیدا‌شده یا null در صورت نبودن مخاطب
     */
    public Contact findContactByPhone(String phone) {

        // آماده‌سازی شماره ورودی برای مقایسه.
        String key = Fa.phoneKey(phone);

        // اگر شماره پس از آماده‌سازی خالی باشد، جست‌وجو ادامه پیدا نمی‌کند.
        if (key.isEmpty()) return null;

        // مقایسه شماره آماده‌شده با شماره تمام مخاطبین.
        for (Contact c : contacts) {
            if (key.equals(Fa.phoneKey(c.phone))) return c;
        }

        return null;
    }

    /**
     * پیدا کردن گفتگوی شخصی یا تبلیغاتی بر اساس آدرس فرستنده.
     *
     * ابتدا آدرس ورودی با phoneKey آماده می‌شود.
     * سپس گفتگوها بررسی می‌شوند؛ گفتگوهای گروهی از جست‌وجو کنار گذاشته
     * می‌شوند، چون این متد برای گفتگوهای دارای یک آدرس فرستنده است.
     *
     * اگر آدرس قابل تبدیل به کلید شماره تلفن باشد، مقایسه بر اساس
     * کلیدهای آماده‌شده انجام می‌شود.
     * اگر کلید خالی باشد، مقایسه متنی بدون حساسیت به بزرگی و کوچکی
     * حروف انجام می‌شود؛ این حالت می‌تواند برای نام فرستنده‌های متنی
     * و غیرعددی کاربرد داشته باشد.
     *
     * @param address شماره تلفن یا نام فرستنده
     * @return گفتگوی متناظر یا null در صورت پیدا نشدن
     */
    public Chat findChatByAddress(String address) {

        // آماده‌سازی آدرس برای مقایسه.
        String key = Fa.phoneKey(address);

        for (Chat c : chats) {

            // گفتگوهای گروهی آدرس شخصی واحدی ندارند و در این جست‌وجو بررسی نمی‌شوند.
            if (c.isGroup()) continue;

            // اگر آدرس ورودی کلید قابل استفاده داشته باشد،
            // کلید آن با کلید آدرس ذخیره‌شده در گفتگو مقایسه می‌شود.
            if (!key.isEmpty() && key.equals(Fa.phoneKey(c.address))) return c;

            // اگر کلید خالی باشد، آدرس‌ها به‌صورت متنی و بدون حساسیت به حروف مقایسه می‌شوند.
            if (key.isEmpty() && address != null && address.equalsIgnoreCase(c.address)) return c;
        }

        return null;
    }

    /**
     * دریافت گفتگوی مربوط به یک مخاطب.
     *
     * ابتدا با شماره تلفن مخاطب بررسی می‌شود که گفتگویی از قبل
     * برای او وجود دارد یا خیر.
     * اگر گفتگو پیدا نشود، یک گفتگوی شخصی جدید ساخته می‌شود،
     * اطلاعات اولیه آن از مخاطب گرفته می‌شود و در فهرست گفتگوها قرار می‌گیرد.
     * سپس اطلاعات برنامه ذخیره می‌شوند.
     *
     * @param contact مخاطبی که گفتگوی او باید دریافت یا ایجاد شود
     * @return گفتگوی مربوط به مخاطب
     */
    public Chat chatForContact(Contact contact) {

        // بررسی وجود گفتگوی قبلی بر اساس شماره تلفن مخاطب.
        Chat chat = findChatByAddress(contact.phone);

        if (chat == null) {

            // ساخت گفتگوی جدید در صورتی که گفتگوی قبلی وجود نداشته باشد.
            chat = new Chat();

            // اختصاص شناسه جدید با پیشوند مخصوص گفتگوها.
            chat.id = newId("chat_");

            // تعیین نوع گفتگو به‌عنوان گفتگوی شخصی.
            chat.type = Chat.PERSON;

            // نام و شماره تلفن مخاطب به‌عنوان اطلاعات اولیه گفتگو قرار می‌گیرند.
            chat.title = contact.name;
            chat.address = contact.phone;

            // گفتگوی جدید در پوشه شخصی قرار می‌گیرد.
            chat.folder = Chat.F_PERSONAL;

            // افزودن گفتگوی ساخته‌شده به فهرست گفتگوها.
            chats.add(chat);

            // ذخیره تغییرات پس از ایجاد گفتگوی جدید.
            save();
        }

        return chat;
    }

    /**
     * دریافت فهرست گفتگوها به ترتیب زمان آخرین فعالیت.
     *
     * ابتدا یک کپی از فهرست اصلی ساخته می‌شود تا مرتب‌سازی
     * باعث تغییر ترتیب فهرست اصلی chats نشود.
     * سپس گفتگوها بر اساس مقدار lastTime از جدیدترین به قدیمی‌ترین مرتب می‌شوند.
     *
     * @return یک فهرست جدید از گفتگوهای مرتب‌شده
     */
    public List<Chat> sortedChats() {

        // کپی گرفتن از فهرست اصلی برای حفظ ترتیب اولیه chats.
        List<Chat> list = new ArrayList<>(chats);

        // مرتب‌سازی بر اساس زمان آخرین پیام یا زمان ایجاد گفتگو.
        Collections.sort(list, new Comparator<Chat>() {
            @Override
            public int compare(Chat a, Chat b) {

                // جابه‌جایی ترتیب مقایسه باعث نمایش زمان‌های بزرگ‌تر در ابتدای فهرست می‌شود.
                return Long.compare(b.lastTime(), a.lastTime());
            }
        });

        return list;
    }

    /**
     * دریافت فهرست مخاطبین به ترتیب حروف الفبا.
     *
     * مانند sortedChats، ابتدا یک کپی از فهرست اصلی ساخته می‌شود
     * تا ترتیب contacts اصلی تغییر نکند.
     * سپس نام مخاطبین بدون حساسیت به بزرگی و کوچکی حروف مقایسه می‌شود.
     *
     * @return یک فهرست جدید از مخاطبین مرتب‌شده
     */
    public List<Contact> sortedContacts() {

        // ساخت کپی از فهرست مخاطبین.
        List<Contact> list = new ArrayList<>(contacts);

        // مرتب‌سازی مخاطبین بر اساس نام.
        Collections.sort(list, new Comparator<Contact>() {
            @Override
            public int compare(Contact a, Contact b) {
                return a.name.compareToIgnoreCase(b.name);
            }
        });

        return list;
    }

    /**
     * تعیین عنوان مناسب برای نمایش یک گفتگو.
     *
     * اگر گفتگو گروهی باشد، عنوان ذخیره‌شده خود گروه نمایش داده می‌شود.
     * در گفتگوهای شخصی، ابتدا مخاطبی با شماره متناظر جست‌وجو می‌شود.
     * اگر مخاطب پیدا شود، نام ذخیره‌شده در Contact نمایش داده می‌شود.
     * در غیر این صورت، عنوان خود گفتگو نمایش داده می‌شود؛
     * البته اگر عنوان خالی یا null باشد، آدرس گفتگو جایگزین آن خواهد شد.
     *
     * این روش باعث می‌شود اگر شماره‌ای ابتدا بدون ذخیره مخاطب وارد برنامه
     * شده باشد و کاربر بعداً آن شماره را به مخاطبین اضافه کند،
     * عنوان گفتگو بتواند نام جدید مخاطب را نمایش دهد.
     *
     * @param chat گفتگویی که عنوان نمایشی آن باید مشخص شود
     * @return عنوان مناسب برای نمایش گفتگو
     */
    public String displayTitle(Chat chat) {

        // عنوان گروه مستقیماً از فیلد title خوانده می‌شود.
        if (chat.isGroup()) return chat.title;

        // تلاش برای پیدا کردن مخاطب مرتبط با آدرس گفتگوی شخصی.
        Contact c = findContactByPhone(chat.address);

        // اگر مخاطب پیدا شد، نام او نمایش داده می‌شود.
        // در غیر این صورت، عنوان گفتگو و در صورت خالی بودن آن، آدرس استفاده می‌شود.
        return c != null ? c.name : (chat.title == null || chat.title.isEmpty() ? chat.address : chat.title);
    }
}
