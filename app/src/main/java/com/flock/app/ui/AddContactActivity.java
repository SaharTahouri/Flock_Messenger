package com.flock.app.ui;

import android.os.Bundle;
import android.widget.EditText;

import com.flock.app.R;
import com.flock.app.data.Contact;
import com.flock.app.data.Db;
import com.flock.app.util.Fa;
import com.flock.app.util.Ui;

public class AddContactActivity extends BaseActivity {
    private EditText name, phone, note;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contact);
        name = findViewById(R.id.inputName);
        phone = findViewById(R.id.inputPhone);
        note = findViewById(R.id.inputNote);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        String n = name.getText().toString().trim();
        String p = Fa.latin(phone.getText().toString()).trim();
        if (n.isEmpty()) {
            name.setError("نام را وارد کن");
            return;
        }
        if (Fa.phoneKey(p).length() < 10) {
            phone.setError("شماره تلفن معتبر وارد کن");
            return;
        }
        Db db = Db.get(this);
        if (db.findContactByPhone(p) != null) {
            phone.setError("این شماره قبلاً ذخیره شده است");
            return;
        }
        Contact c = new Contact();
        c.id = Db.newId("c_");
        c.name = n;
        c.phone = p;
        c.note = note.getText().toString().trim();
        c.source = "manual";
        db.contacts.add(c);
        db.save();
        Ui.toast(this, n + " به مخاطبین اضافه شد");
        finish();
    }
}
