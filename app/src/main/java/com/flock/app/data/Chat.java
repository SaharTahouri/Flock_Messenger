package com.flock.app.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** One conversation: a person, a group or an advertiser (spam). */
public class Chat {
    public static final String PERSON = "person";
    public static final String GROUP = "group";
    public static final String SPAM = "spam";

    public static final String F_PERSONAL = "personal";
    public static final String F_GROUPS = "groups";
    public static final String F_SPAM = "spam";

    public String id;
    public String type = PERSON;
    public String title = "";
    /** Phone number or sender name (persons and spam). */
    public String address = "";
    public String folder = F_PERSONAL;
    public String color = "mint";
    public String description = "";
    public int unread = 0;
    public boolean muted = false;
    public long createdAt = System.currentTimeMillis();
    public final List<String> memberIds = new ArrayList<>();
    public final List<Message> messages = new ArrayList<>();

    public boolean isGroup() {
        return GROUP.equals(type);
    }

    public boolean isSpamFolder() {
        return F_SPAM.equals(folder);
    }

    public void add(Message m) {
        messages.add(m);
    }

    public long lastTime() {
        return messages.isEmpty() ? createdAt : messages.get(messages.size() - 1).time;
    }

    public String preview() {
        if (messages.isEmpty()) return "گفتگوی تازه";
        Message m = messages.get(messages.size() - 1);
        if (isGroup() && !m.isMe() && m.sender != null && !m.sender.isEmpty()) {
            return m.sender + ": " + m.text;
        }
        return m.text;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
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
        JSONArray members = new JSONArray();
        for (String m : memberIds) members.put(m);
        o.put("memberIds", members);
        JSONArray msgs = new JSONArray();
        for (Message m : messages) msgs.put(m.toJson());
        o.put("messages", msgs);
        return o;
    }

    public static Chat fromJson(JSONObject o) {
        Chat c = new Chat();
        c.id = o.optString("id");
        c.type = o.optString("type", PERSON);
        c.title = o.optString("title");
        c.address = o.optString("address", "");
        c.folder = o.optString("folder", F_PERSONAL);
        c.color = o.optString("color", "mint");
        c.description = o.optString("description", "");
        c.unread = o.optInt("unread", 0);
        c.muted = o.optBoolean("muted", false);
        c.createdAt = o.optLong("createdAt", System.currentTimeMillis());
        JSONArray members = o.optJSONArray("memberIds");
        if (members != null) for (int i = 0; i < members.length(); i++) c.memberIds.add(members.optString(i));
        JSONArray msgs = o.optJSONArray("messages");
        if (msgs != null) for (int i = 0; i < msgs.length(); i++) {
            JSONObject m = msgs.optJSONObject(i);
            if (m != null) c.messages.add(Message.fromJson(m));
        }
        return c;
    }
}
