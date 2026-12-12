package com.flock.app.data;

import org.json.JSONException;
import org.json.JSONObject;

public class Message {
    public String id;
    /** "me" or "them". */
    public String from;
    /** Sender label, only used for incoming messages in groups. */
    public String sender = "";
    public String text;
    public long time;
    public boolean ad = false;

    public boolean isMe() {
        return "me".equals(from);
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("from", from);
        o.put("sender", sender);
        o.put("text", text);
        o.put("time", time);
        o.put("ad", ad);
        return o;
    }

    public static Message fromJson(JSONObject o) {
        Message m = new Message();
        m.id = o.optString("id");
        m.from = o.optString("from", "them");
        m.sender = o.optString("sender", "");
        m.text = o.optString("text", "");
        m.time = o.optLong("time", 0);
        m.ad = o.optBoolean("ad", false);
        return m;
    }
}
