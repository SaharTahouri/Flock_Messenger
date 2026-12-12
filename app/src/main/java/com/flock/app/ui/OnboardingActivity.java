package com.flock.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.flock.app.R;
import com.flock.app.data.Db;
import com.flock.app.data.Profile;
import com.flock.app.util.Fa;
import com.flock.app.util.Perms;
import com.flock.app.util.Ui;

public class OnboardingActivity extends BaseActivity {
    private View welcome, setup;
    private EditText inputName, inputId, inputPhone;
    private TextView phoneHint;

    private final ActivityResultLauncher<String[]> phonePermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), r -> fillPhone());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);
        welcome = findViewById(R.id.welcomeSection);
        setup = findViewById(R.id.setupSection);
        inputName = findViewById(R.id.inputName);
        inputId = findViewById(R.id.inputId);
        inputPhone = findViewById(R.id.inputPhone);
        phoneHint = findViewById(R.id.phoneHint);

        findViewById(R.id.btnStart).setOnClickListener(v -> {
            welcome.setVisibility(View.GONE);
            setup.setVisibility(View.VISIBLE);
            if (Perms.hasPhone(this)) fillPhone();
            else phonePermLauncher.launch(Perms.phonePermissions());
        });
        findViewById(R.id.btnFinish).setOnClickListener(v -> finishSetup());
    }

    /** Reads the number from the SIM and puts it in the profile field. */
    private void fillPhone() {
        String phone = Perms.readPhoneNumber(this);
        if (!phone.isEmpty()) {
            inputPhone.setText(Fa.digits(phone));
            inputPhone.setEnabled(false);
            phoneHint.setText("شماره از سیم‌کارت خوانده شد.");
        } else {
            inputPhone.setEnabled(true);
            phoneHint.setText("شماره‌ات از سیم‌کارت خوانده نشد (بعضی اپراتورها آن را ذخیره نمی‌کنند). لطفاً خودت وارد کن.");
        }
    }

    private void finishSetup() {
        String name = inputName.getText().toString().trim();
        String id = inputId.getText().toString().trim();
        String phone = Fa.latin(inputPhone.getText().toString()).trim();

        if (name.isEmpty()) {
            inputName.setError("نام را وارد کن");
            return;
        }
        if (!id.matches("^[A-Za-z][A-Za-z0-9_]{2,19}$")) {
            inputId.setError("شناسه باید با حرف شروع شود و ۳ تا ۲۰ نویسه (حرف، عدد یا _) باشد");
            return;
        }
        if (Fa.phoneKey(phone).length() < 10) {
            inputPhone.setError("شماره تلفن معتبر وارد کن");
            return;
        }

        Db db = Db.get(this);
        Profile p = db.profile;
        p.name = name;
        p.id = id;
        p.phone = phone;
        p.joinedAt = System.currentTimeMillis();
        p.onboarded = true;
        db.save();

        Ui.hideKeyboard(this);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
