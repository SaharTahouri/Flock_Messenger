package com.flock.app.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.flock.app.R;
import com.flock.app.data.Chat;
import com.flock.app.data.Contact;
import com.flock.app.data.Db;
import com.flock.app.util.Avatars;
import com.flock.app.util.Fa;
import com.flock.app.util.Ui;

import java.util.ArrayList;
import java.util.List;

public class GroupDetailsActivity extends BaseActivity {
    private Db db;
    private Chat group;
    private ContactAdapter adapter;
    private EditText editName, editDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = Db.get(this);
        group = db.findChat(getIntent().getStringExtra(ChatActivity.EXTRA_CHAT_ID));
        if (group == null || !group.isGroup()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_group_details);
        editName = findViewById(R.id.editName);
        editDescription = findViewById(R.id.editDescription);
        editName.setText(group.title);
        editDescription.setText(group.description);

        RecyclerView list = findViewById(R.id.memberList);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter(false, null);
        list.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.btnAddMember).setOnClickListener(v -> addMembers());
        findViewById(R.id.btnLeave).setOnClickListener(v -> leave());
        bind();
    }

    private void bind() {
        Avatars.bindChat((TextView) findViewById(R.id.groupAvatar), group, group.title);
        ((TextView) findViewById(R.id.groupTitle)).setText(group.title);
        ((TextView) findViewById(R.id.groupSubtitle)).setText(Fa.digits(group.memberIds.size() + 1) + " عضو");
        List<Contact> members = new ArrayList<>();
        for (String id : group.memberIds) {
            Contact c = db.findContact(id);
            if (c != null) members.add(c);
        }
        adapter.submit(members);
    }

    private void save() {
        String name = editName.getText().toString().trim();
        if (name.isEmpty()) {
            editName.setError("نام گروه نمی‌تواند خالی باشد");
            return;
        }
        group.title = name;
        group.description = editDescription.getText().toString().trim();
        db.save();
        Ui.toast(this, "تغییرات گروه ذخیره شد");
        finish();
    }

    private void addMembers() {
        final List<Contact> candidates = new ArrayList<>();
        for (Contact c : db.sortedContacts()) if (!group.memberIds.contains(c.id)) candidates.add(c);
        if (candidates.isEmpty()) {
            Ui.toast(this, "مخاطب دیگری برای افزودن نیست");
            return;
        }
        String[] names = new String[candidates.size()];
        for (int i = 0; i < names.length; i++) names[i] = candidates.get(i).name;
        final boolean[] checked = new boolean[names.length];
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("افزودن عضو")
                .setMultiChoiceItems(names, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton("افزودن", (d, w) -> {
                    for (int i = 0; i < checked.length; i++) if (checked[i]) group.memberIds.add(candidates.get(i).id);
                    db.save();
                    bind();
                })
                .setNegativeButton("لغو", null);
        Ui.show(b);
    }

    private void leave() {
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("خروج از گروه؟")
                .setMessage("با خروج از گروه، گفتگو از فهرست تو حذف می‌شود.")
                .setPositiveButton("خروج", (d, w) -> {
                    db.chats.remove(group);
                    db.save();
                    finish();
                })
                .setNegativeButton("لغو", null);
        Ui.show(b);
    }
}
