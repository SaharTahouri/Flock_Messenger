package com.flock.app.ui;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.flock.app.R;
import com.flock.app.data.Chat;
import com.flock.app.data.Db;
import com.flock.app.util.Avatars;
import com.flock.app.util.Fa;
import com.flock.app.util.Notifier;
import com.flock.app.util.Perms;
import com.flock.app.util.SmsSender;
import com.flock.app.util.Ui;
import com.flock.app.util.LocationHelper;

public class ChatActivity extends BaseActivity {
    public static final String EXTRA_CHAT_ID = "chat_id";

    private Db db;
    private Chat chat;
    private MessageAdapter adapter;
    private RecyclerView list;
    private EditText input;
    private String pendingText;
    private final Runnable observer = this::refresh;

    private final ActivityResultLauncher<String> smsPerm =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted && pendingText != null) doSend(pendingText);
                else if (!granted) Ui.toast(this, "برای ارسال پیامک باید اجازه بدهی");
                pendingText = null;
            });

    private final ActivityResultLauncher<String[]> locationPerm =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        if (Perms.hasLocation(this)) {
                            sendLocation();
                        } else {
                            Ui.toast(this,
                                    "برای ارسال موقعیت، اجازه دسترسی به مکان لازم است");
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = Db.get(this);
        chat = db.findChat(getIntent().getStringExtra(EXTRA_CHAT_ID));
        if (chat == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_chat);

        list = findViewById(R.id.messages);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        list.setLayoutManager(lm);
        adapter = new MessageAdapter(chat);
        list.setAdapter(adapter);

        input = findViewById(R.id.input);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnSend).setOnClickListener(v -> send());
        findViewById(R.id.btnMore).setOnClickListener(v -> openOptions());
        findViewById(R.id.headerInfo).setOnClickListener(v -> openOptions());

        boolean readOnly = chat.isSpamFolder();
        findViewById(R.id.composer).setVisibility(readOnly ? View.GONE : View.VISIBLE);
        if (readOnly) Ui.toast(this, "این گفتگو در پوشه هرزنامه و بی‌صداست");
        bindHeader();
        findViewById(R.id.btnLocation).setOnClickListener(v -> shareLocation());
    }

    private void bindHeader() {
        String title = db.displayTitle(chat);
        Avatars.bindChat((TextView) findViewById(R.id.headerAvatar), chat, title);
        ((TextView) findViewById(R.id.headerName)).setText(title);
        ((TextView) findViewById(R.id.headerStatus)).setText(chat.isGroup()
                ? Fa.digits(chat.memberIds.size() + 1) + " عضو"
                : Fa.phoneShow(chat.address));
    }

    private void openOptions() {
        if (chat.isGroup()) {
            Intent i = new Intent(this, GroupDetailsActivity.class);
            i.putExtra(EXTRA_CHAT_ID, chat.id);
            startActivity(i);
        } else {
            ChatActions.show(this, chat, this::finish);
        }
    }

    private void send() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        if (!Perms.hasSendSms(this)) {
            pendingText = text;
            smsPerm.launch(Manifest.permission.SEND_SMS);
            return;
        }
        doSend(text);
    }


    private void shareLocation() {

        if (!Perms.hasSendSms(this)) {
            smsPerm.launch(Manifest.permission.SEND_SMS);
            Ui.toast(this, "بعد از دادن اجازه، دوباره دکمه موقعیت را بزن");
            return;
        }

        if (!Perms.hasLocation(this)) {
            locationPerm.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
            return;
        }

        sendLocation();
    }

    private void sendLocation() {

        Ui.toast(this, "در حال یافتن موقعیت...");

        LocationHelper.getCurrent(this, location -> {

            if (isFinishing() || isDestroyed()) return;

            if (location == null) {
                Ui.toast(this, "موقعیت پیدا نشد. GPS را روشن کن و دوباره امتحان کن");
                return;
            }

            if (!SmsSender.send(this, chat, LocationHelper.mapsLink(location))) {
                Ui.toast(this, "ارسال پیامک ناموفق بود");
            }
        });
    }


    private void doSend(String text) {
        if (SmsSender.send(this, chat, text)) {
            input.setText("");
        } else {
            Ui.toast(this, "ارسال پیامک ناموفق بود");
        }
    }

    private void refresh() {
        if (db.findChat(chat.id) == null) {
            finish();
            return;
        }
        chat.unread = 0;
        bindHeader();
        adapter.notifyDataSetChanged();
        if (adapter.getItemCount() > 0) list.scrollToPosition(adapter.getItemCount() - 1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (chat == null) return;
        Notifier.activeChatId = chat.id;
        db.addObserver(observer);
        chat.unread = 0;
        db.save(); // triggers refresh()
    }

    @Override
    protected void onPause() {
        if (chat != null) {
            db.removeObserver(observer);
            Notifier.activeChatId = null;
        }
        super.onPause();
    }
}
