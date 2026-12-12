package com.flock.app.data;

import org.json.JSONException;
import org.json.JSONObject;

public class Contact {
    public String id;
    public String name;
    public String phone;
    public String note = "";
    /** "device" (imported from the phone book) or "manual". */
    public String source = "manual";
    public boolean blocked = false;

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("name", name);
        o.put("phone", phone);
        o.put("note", note);
        o.put("source", source);
        o.put("blocked", blocked);
        return o;
    }

    public static Contact fromJson(JSONObject o) {
        Contact c = new Contact();
        c.id = o.optString("id");
        c.name = o.optString("name");
        c.phone = o.optString("phone");
        c.note = o.optString("note", "");
        c.source = o.optString("source", "manual");
        c.blocked = o.optBoolean("blocked", false);
        return c;
    }
}
