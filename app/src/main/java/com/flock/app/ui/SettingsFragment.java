package com.flock.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.RadioGroup;
import android.content.SharedPreferences;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.flock.app.R;
import com.flock.app.data.AppSettings;
import com.flock.app.data.Contact;
import com.flock.app.data.Db;
import com.flock.app.util.IncomingHandler;
import com.flock.app.util.Notifier;
import com.flock.app.util.Ui;

import java.util.ArrayList;
import java.util.List;

public class SettingsFragment extends Fragment {
    private Db db;
    private TextView soundValue;

    /** Result of the system "notification sound" picker. */
    private final ActivityResultLauncher<Intent> soundPicker =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) return;
                Uri picked;
                if (Build.VERSION.SDK_INT >= 33) {
                    picked = result.getData().getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri.class);
                } else {
                    picked = result.getData().getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
                }
                applySound(picked);
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    private SharedPreferences preferences;

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        db = Db.get(requireContext());
        preferences = requireContext()
                .getSharedPreferences("FlockSettings", android.content.Context.MODE_PRIVATE);
        final AppSettings s = db.settings;
        v.findViewById(R.id.rowTheme).setOnClickListener(x -> showThemeDialog());

        SwitchCompat spam = v.findViewById(R.id.swSpam);
        SwitchCompat spamSilent = v.findViewById(R.id.swSpamSilent);
        SwitchCompat preview = v.findViewById(R.id.swPreview);
        spam.setChecked(s.spamFilter);
        spamSilent.setChecked(s.spamSilent);
        preview.setChecked(s.preview);
        spam.setOnCheckedChangeListener((b, on) -> { s.spamFilter = on; db.save(); });
        spamSilent.setOnCheckedChangeListener((b, on) -> { s.spamSilent = on; db.save(); });
        preview.setOnCheckedChangeListener((b, on) -> { s.preview = on; db.save(); });

        String[] themes = {
                "روشن",
                "تاریک",
                "مطابق تنظیمات دستگاه"
        };

        int savedTheme = preferences.getInt("selected_theme", 0);

// جلوگیری از خارج شدن مقدار از محدوده
        if (savedTheme < 0 || savedTheme >= themes.length) {
            savedTheme = 0;
        }

        ((TextView) v.findViewById(R.id.themeValue))
                .setText(themes[savedTheme]);
        ((TextView) v.findViewById(R.id.langValue)).setText("فارسی");
        soundValue = v.findViewById(R.id.soundValue);
        soundValue.setText(s.soundTitle);

        v.findViewById(R.id.rowTestAd).setOnClickListener(x -> {
            if (!s.spamFilter) {
                Ui.toast(requireContext(), "فیلتر خاموش است؛ پیام نمونه وارد هرزنامه نشد");
                return;
            }
            IncomingHandler.handle(requireContext(), "فروشگاه نمونه", "فقط امروز! تخفیف ویژه خرید شما، همراه با ارسال رایگان و کد هدیه.");
            Ui.toast(requireContext(), "پیام نمونه بی‌صدا به هرزنامه منتقل شد");
        });
        v.findViewById(R.id.rowLanguage).setOnClickListener(x -> Ui.toast(requireContext(), "زبان فارسی فعال است"));
        v.findViewById(R.id.rowSound).setOnClickListener(x -> openSoundPicker());
        v.findViewById(R.id.rowSoundPreview).setOnClickListener(x -> Notifier.preview(requireContext()));
        v.findViewById(R.id.rowPrivacy).setOnClickListener(x -> Ui.show(new AlertDialog.Builder(requireContext())
                .setTitle("حریم خصوصی")
                .setMessage("همه‌ی پیام‌ها و مخاطبین فقط روی همین گوشی در یک فایل JSON نگهداری می‌شوند. فلوک برای خواندن مخاطبین، ارسال و دریافت پیامک و نمایش اعلان اجازه می‌گیرد و هیچ اطلاعاتی به جایی ارسال نمی‌کند.")
                .setPositiveButton("متوجه شدم", null)));
        v.findViewById(R.id.rowBlocked).setOnClickListener(x -> showBlocked());;
    }

    private void openSoundPicker() {
        AppSettings s = db.settings;
        Intent i = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
        i.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION);
        i.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "صدای اعلان پیام");
        i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true);
        i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true);
        i.putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, Settings.System.DEFAULT_NOTIFICATION_URI);
        i.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Notifier.resolveSound(s));
        soundPicker.launch(i);
    }

    private void applySound(@Nullable Uri picked) {
        String uri, title;
        if (picked == null) {
            uri = AppSettings.SOUND_SILENT;
            title = "بی‌صدا";
        } else if (picked.equals(Settings.System.DEFAULT_NOTIFICATION_URI)) {
            uri = AppSettings.SOUND_DEFAULT;
            title = "پیش‌فرض سیستم";
        } else {
            uri = picked.toString();
            title = "صدای انتخابی";
            try {
                Ringtone r = RingtoneManager.getRingtone(requireContext(), picked);
                if (r != null) title = r.getTitle(requireContext());
            } catch (Exception ignored) {
            }
        }
        Notifier.changeSound(requireContext(), uri, title);
        soundValue.setText(title);
        Notifier.preview(requireContext());
    }

    private void showBlocked() {
        final List<Contact> blocked = new ArrayList<>();
        for (Contact c : db.contacts) if (c.blocked) blocked.add(c);
        if (blocked.isEmpty()) {
            Ui.toast(requireContext(), "فهرست مسدودشده‌ها خالی است");
            return;
        }
        String[] names = new String[blocked.size()];
        for (int i = 0; i < names.length; i++) names[i] = blocked.get(i).name;
        Ui.show(new AlertDialog.Builder(requireContext())
                .setTitle("برای رفع مسدودیت لمس کن")
                .setItems(names, (d, which) -> {
                    blocked.get(which).blocked = false;
                    db.save();
                    Ui.toast(requireContext(), "مسدودیت برداشته شد");
                })
                .setNegativeButton("بستن", null));
    }

    private void showThemeDialog() {

        // ساخت نمای دیالوگ از روی XML
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_theme, null, false);
        RadioGroup radioGroup =
                dialogView.findViewById(R.id.themeRadioGroup);

        String[] themes = {
                "روشن",
                "تاریک",
                "مطابق تنظیمات دستگاه"
        };

        int[] radioIds = {
                R.id.radioLight,
                R.id.radioDark,
                R.id.radioSystem
        };

        // خواندن انتخاب قبلی
        int savedTheme = preferences.getInt("selected_theme", 0);

        if (savedTheme < 0 || savedTheme >= themes.length) {
            savedTheme = 0;
        }

        // نمایش گزینه انتخاب‌شده قبلی
        radioGroup.check(radioIds[savedTheme]);

        // ساخت و نمایش دیالوگ با ابزار مشترک پروژه
        AlertDialog dialog = Ui.show(
                new AlertDialog.Builder(requireContext())
                        .setView(dialogView)
        );

        // شفاف کردن پس‌زمینه پیش‌فرض دیالوگ
        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            int screenWidth = getResources()
                    .getDisplayMetrics().widthPixels;

            int dialogWidth = Math.min(
                    Ui.dp(requireContext(), 360),
                    screenWidth - Ui.dp(requireContext(), 40)
            );

            dialog.getWindow().setLayout(
                    dialogWidth,
                    android.view.WindowManager.LayoutParams.WRAP_CONTENT
            );
        }

        // دکمه تأیید
        dialogView.findViewById(R.id.btnConfirmTheme)
                .setOnClickListener(v -> {

                    int checkedId = radioGroup.getCheckedRadioButtonId();

                    int selectedTheme = -1;

                    for (int i = 0; i < radioIds.length; i++) {
                        if (checkedId == radioIds[i]) {
                            selectedTheme = i;
                            break;
                        }
                    }

                    // اگر هیچ گزینه‌ای انتخاب نشده باشد
                    if (selectedTheme == -1) {
                        Ui.toast(requireContext(), "لطفاً یک پوسته انتخاب کن");
                        return;
                    }

                    // ذخیره دائمی انتخاب کاربر
                    preferences.edit()
                            .putInt("selected_theme", selectedTheme)
                            .apply();

                    // به‌روزرسانی مقدار نمایش‌داده‌شده در تنظیمات
                    TextView themeValue = requireView()
                            .findViewById(R.id.themeValue);

                    themeValue.setText(themes[selectedTheme]);

                    dialog.dismiss();

                    Ui.toast(requireContext(), "پوسته انتخاب شد");
                });

        // دکمه انصراف
        dialogView.findViewById(R.id.btnCancelTheme)
                .setOnClickListener(v -> dialog.dismiss());
    }

}
