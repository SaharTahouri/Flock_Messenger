package com.flock.app;

import android.app.Application;

import com.flock.app.data.Db;
import com.flock.app.util.Notifier;

public class FlockApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Db.get(this);                 // loads flock_db.json
        Notifier.ensureChannel(this); // notification channel with the chosen sound
    }
}
