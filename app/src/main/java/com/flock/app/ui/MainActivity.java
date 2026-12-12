package com.flock.app.ui;

import android.Manifest;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import com.flock.app.R;
import com.flock.app.data.Db;
import com.flock.app.util.ContactsImporter;
import com.flock.app.util.Perms;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends BaseActivity {
    public static final int TAB_HOME = 0, TAB_SETTINGS = 1, TAB_PROFILE = 2, TAB_CONTACTS = 3;

    private int current = -1;
    private final int[] navIds = {R.id.navHome, R.id.navSettings, R.id.navProfile, R.id.navContacts};
    private final int[] iconIds = {R.id.navHomeIcon, R.id.navSettingsIcon, R.id.navProfileIcon, R.id.navContactsIcon};
    private final int[] textIds = {R.id.navHomeText, R.id.navSettingsText, R.id.navProfileText, R.id.navContactsText};

    private final ActivityResultLauncher<String[]> firstRunPerms =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (Perms.hasContacts(this)) ContactsImporter.importDevice(this, null);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Db db = Db.get(this);
        if (!db.profile.onboarded) {
            startActivity(new Intent(this, OnboardingActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);
        for (int i = 0; i < navIds.length; i++) {
            final int tab = i;
            findViewById(navIds[i]).setOnClickListener(v -> select(tab));
        }
        select(savedInstanceState == null ? TAB_HOME : savedInstanceState.getInt("tab", TAB_HOME));
        askFirstRunPermissions(db);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("tab", current);
    }

    /** First launch: asks for contacts (and notifications on Android 13+). */
    private void askFirstRunPermissions(Db db) {
        if (db.settings.permsAsked) {
            if (Perms.hasContacts(this)) ContactsImporter.importDevice(this, null);
            return;
        }
        db.settings.permsAsked = true;
        db.save();
        List<String> need = new ArrayList<>();
        if (!Perms.hasContacts(this)) need.add(Manifest.permission.READ_CONTACTS);
        if (Build.VERSION.SDK_INT >= 33 && !Perms.hasNotifications(this)) need.add(Manifest.permission.POST_NOTIFICATIONS);
        if (!need.isEmpty()) firstRunPerms.launch(need.toArray(new String[0]));
    }

    public void select(int tab) {
        if (tab == current) return;
        current = tab;
        Fragment f;
        switch (tab) {
            case TAB_SETTINGS: f = new SettingsFragment(); break;
            case TAB_PROFILE: f = new ProfileFragment(); break;
            case TAB_CONTACTS: f = new ContactsFragment(); break;
            default: f = new HomeFragment();
        }
        getSupportFragmentManager().beginTransaction().replace(R.id.container, f).commit();
        for (int i = 0; i < navIds.length; i++) {
            boolean on = i == tab;
            findViewById(navIds[i]).setBackgroundResource(on ? R.drawable.bg_nav_selected : 0);
            int color = Color.parseColor(on ? "#24795F" : "#84908A");
            ((ImageView) findViewById(iconIds[i])).setColorFilter(color);
            ((TextView) findViewById(textIds[i])).setTextColor(color);
        }
    }

    @Override
    public void onBackPressed() {
        if (current != TAB_HOME) select(TAB_HOME);
        else super.onBackPressed();
    }
}
