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
import com.flock.app.util.SmsImporter;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends BaseActivity {
    public static final int TAB_HOME = 0, TAB_SETTINGS = 1, TAB_PROFILE = 2, TAB_CONTACTS = 3;

    private int current = -1;
    private final int[] navIds = {R.id.navHome, R.id.navSettings, R.id.navProfile, R.id.navContacts};
    private final int[] iconIds = {R.id.navHomeIcon, R.id.navSettingsIcon, R.id.navProfileIcon, R.id.navContactsIcon};
    private final int[] textIds = {R.id.navHomeText, R.id.navSettingsText, R.id.navProfileText, R.id.navContactsText};

    private final ActivityResultLauncher<String[]> firstRunPerms =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> afterPermissions());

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

    /**
     * Asks for contacts, notifications and SMS (read + receive) in ONE dialog sequence.
     * Each group is asked only once, so a denial never turns into nagging.
     */
    private void askFirstRunPermissions(Db db) {
        List<String> need = new ArrayList<>();
        if (!db.settings.permsAsked) {
            db.settings.permsAsked = true;
            if (!Perms.hasContacts(this)) need.add(Manifest.permission.READ_CONTACTS);
            if (Build.VERSION.SDK_INT >= 33 && !Perms.hasNotifications(this)) need.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (!db.settings.smsPermAsked) {
            db.settings.smsPermAsked = true;
            if (!Perms.hasReadSms(this)) need.add(Manifest.permission.READ_SMS);
            if (!Perms.hasReceiveSms(this)) need.add(Manifest.permission.RECEIVE_SMS);
        }
        db.save();
        if (need.isEmpty()) afterPermissions();
        else firstRunPerms.launch(need.toArray(new String[0]));
    }

    /** Runs after the permission dialogs (or immediately when nothing had to be asked). */
    private void afterPermissions() {
        if (Perms.hasContacts(this)) ContactsImporter.importDevice(this, null);
        Db db = Db.get(this);
        if (Perms.hasReadSms(this) && !db.settings.smsImported) SmsImporter.importAll(this, null);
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
