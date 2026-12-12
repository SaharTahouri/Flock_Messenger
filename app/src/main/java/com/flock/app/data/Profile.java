package com.flock.app.data;

import org.json.JSONException;
import org.json.JSONObject;

/** The owner of the app. Created once in the onboarding screen. */
public class Profile {
    public String id = "";
    public String name = "";
    public String phone = "";
    public String bio = "";
    public long joinedAt = 0;
    public boolean onboarded = false;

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
