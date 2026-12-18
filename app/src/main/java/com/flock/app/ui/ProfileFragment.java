package com.flock.app.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.flock.app.R;
import com.flock.app.data.Db;
import com.flock.app.data.Profile;
import com.flock.app.util.Avatars;
import com.flock.app.util.Fa;
import com.flock.app.util.Ui;

import java.io.InputStream;
import java.io.OutputStream;

public class ProfileFragment extends Fragment {
    private Db db;
    private View root;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        root = v;
        db = Db.get(requireContext());
        v.findViewById(R.id.btnSettings).setOnClickListener(x ->
                ((com.flock.app.ui.MainActivity) requireActivity()).select(com.flock.app.ui.MainActivity.TAB_SETTINGS));
        v.findViewById(R.id.btnEdit).setOnClickListener(x -> edit());
        v.findViewById(R.id.btnCopyPhone).setOnClickListener(x -> copy(db.profile.phone));
        v.findViewById(R.id.btnCopyId).setOnClickListener(x -> copy("@" + db.profile.id));
        v.findViewById(R.id.rowInviteFriends).setOnClickListener(x -> downloadInvitation());
        v.findViewById(R.id.rowStats).setOnClickListener(x -> startActivity(new Intent(requireContext(), StatsActivity.class)));
        bind();
    }

    private void bind() {
        Profile p = db.profile;
        Avatars.bindPerson((TextView) root.findViewById(R.id.avatar), p.name, p.id);
        ((TextView) root.findViewById(R.id.name)).setText(p.name);
        ((TextView) root.findViewById(R.id.userId)).setText("@" + p.id);
        ((TextView) root.findViewById(R.id.userId2)).setText("@" + p.id);
        TextView bio = root.findViewById(R.id.bio);
        bio.setText(p.bio);
        bio.setVisibility(p.bio.isEmpty() ? View.GONE : View.VISIBLE);
        ((TextView) root.findViewById(R.id.phone)).setText(Fa.phoneShow(p.phone));
        ((TextView) root.findViewById(R.id.joined)).setText(Fa.date(p.joinedAt));
    }

    private void copy(String value) {
        ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("flock", value));
        Ui.toast(requireContext(), "کپی شد");
    }

    private void edit() {
        Context c = requireContext();
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(c, 20);
        box.setPadding(pad, Ui.dp(c, 8), pad, 0);
        final EditText name = new EditText(c);
        name.setHint("نام");
        name.setText(db.profile.name);
        final EditText bio = new EditText(c);
        bio.setHint("درباره من");
        bio.setText(db.profile.bio);
        box.addView(name);
        box.addView(bio);
        Ui.show(new AlertDialog.Builder(c)
                .setTitle("ویرایش پروفایل")
                .setView(box)
                .setPositiveButton("ذخیره", (d, w) -> {
                    String n = name.getText().toString().trim();
                    if (!n.isEmpty()) db.profile.name = n;
                    db.profile.bio = bio.getText().toString().trim();
                    db.save();
                    bind();
                })
                .setNegativeButton("لغو", null));
    }

    private void downloadInvitation() {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, "flock_invitation.png");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Flock");
        }

        Uri imageUri = requireContext().getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
        );

        if (imageUri == null) {
            Ui.toast(requireContext(), "ذخیره تصویر ناموفق بود");
            return;
        }

        try (InputStream input = requireContext().getResources().openRawResource(R.raw.flock_invitation);
             OutputStream output = requireContext().getContentResolver().openOutputStream(imageUri)) {

            if (output == null) throw new Exception("Output stream unavailable");

            byte[] buffer = new byte[4096];
            int length;

            while ((length = input.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }

            Ui.toast(requireContext(), "تصویر دعوت‌نامه ذخیره شد");

        } catch (Exception e) {
            requireContext().getContentResolver().delete(imageUri, null, null);
            Ui.toast(requireContext(), "خطا در ذخیره تصویر");
        }
    }
}