package com.flock.app.data;

import org.json.JSONException;
import org.json.JSONObject;

public class AppSettings {
    public static final String SOUND_DEFAULT = "default";
    public static final String SOUND_SILENT = "silent";

    public boolean spamFilter = true;
    public boolean spamSilent = true;
    public boolean preview = true;
    /** "default", "silent" or a content:// uri of the chosen notification sound. */
    public String soundUri = SOUND_DEFAULT;
    public String soundTitle = "پیش‌فرض سیستم";
    /** Notification channel id. A new id is generated every time the sound changes. */
    public String channelId = "flock_msgs_1";
    public boolean permsAsked = false;
    /** SMS permissions were requested once (never nag again after a denial). */
    public boolean smsPermAsked = false;
    /** The existing SMS inbox/sent box was imported once. */
    public boolean smsImported = false;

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
