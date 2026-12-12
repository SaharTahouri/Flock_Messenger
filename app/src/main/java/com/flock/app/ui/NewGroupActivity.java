package com.flock.app.ui;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.flock.app.R;
import com.flock.app.data.Chat;
import com.flock.app.data.Db;
import com.flock.app.data.Message;
import com.flock.app.util.Avatars;
import com.flock.app.util.Fa;
import com.flock.app.util.Ui;

import java.util.ArrayList;

public class NewGroupActivity extends BaseActivity {
    private static final String[] COLORS = {"mint", "lilac", "peach", "blue", "yellow"};

    private Db db;
    private ContactAdapter adapter;
    private EditText nameInput;
    private TextView countText;
    private String color = "mint";
    private final View[] dots = new View[COLORS.length];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_group);
        db = Db.get(this);
        nameInput = findViewById(R.id.groupName);
        countText = findViewById(R.id.selectedCount);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnCreate).setOnClickListener(v -> create());

        // colour dots
        LinearLayout row = findViewById(R.id.colorRow);
        for (int i = 0; i < COLORS.length; i++) {
            final String c = COLORS[i];
            View dot = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 40));
            lp.setMarginEnd(Ui.dp(this, 10));
            dot.setLayoutParams(lp);
            dot.setOnClickListener(v -> setColor(c));
            row.addView(dot);
            dots[i] = dot;
        }
        setColor("mint");

        RecyclerView list = findViewById(R.id.memberList);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter(true, c -> countText.setText(Fa.digits(adapter.getSelected().size()) + " انتخاب"));
        adapter.submit(db.sortedContacts());
        list.setAdapter(adapter);
    }

    private void setColor(String c) {
        color = c;
        for (int i = 0; i < COLORS.length; i++) {
            GradientDrawable d = new GradientDrawable();
            d.setShape(GradientDrawable.OVAL);
            d.setColor(Avatars.groupColor(COLORS[i]));
            boolean on = COLORS[i].equals(c);
            d.setStroke(Ui.dp(this, on ? 3 : 1), getColor(on ? R.color.flock_mint_strong : R.color.flock_line2));
            dots[i].setBackground(d);
        }
    }

    private void create() {
        String name = nameInput.getText().toString().trim();
        if (name.isEmpty()) {
            nameInput.setError("برای گروه یک نام بنویس");
            return;
        }
        if (adapter.getSelected().isEmpty()) {
            Ui.toast(this, "حداقل یک عضو انتخاب کن");
            return;
        }
        Chat g = new Chat();
        g.id = Db.newId("group_");
        g.type = Chat.GROUP;
        g.folder = Chat.F_GROUPS;
        g.title = name;
        g.color = color;
        g.memberIds.addAll(new ArrayList<>(adapter.getSelected()));

        Message m = new Message();
        m.id = Db.newId("m_");
        m.from = "them";
        m.sender = "فلوک";
        m.text = "گروه «" + name + "» ساخته شد. حالا می‌توانید گفتگو را شروع کنید.";
        m.time = System.currentTimeMillis();
        g.add(m);

        db.chats.add(g);
        db.save();

        Intent i = new Intent(this, ChatActivity.class);
        i.putExtra(ChatActivity.EXTRA_CHAT_ID, g.id);
        startActivity(i);
        finish();
    }
}
