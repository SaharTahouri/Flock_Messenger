package com.flock.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import com.flock.app.R;
import com.flock.app.data.Db;

public class SplashActivity extends BaseActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View bird = findViewById(R.id.splashBird);
        View word = findViewById(R.id.splashWord);
        View credit = findViewById(R.id.splashCredit);
        bird.setAlpha(0f);
        word.setAlpha(0f);
        credit.setAlpha(0f);
        bird.animate().alpha(1f).setDuration(500).start();
        word.animate().alpha(1f).setStartDelay(350).setDuration(600).start();
        credit.animate().alpha(1f).setStartDelay(900).setDuration(600).start();

        handler.postDelayed(() -> {
            boolean ready = Db.get(this).profile.onboarded;
            startActivity(new Intent(this, ready ? MainActivity.class : OnboardingActivity.class));
            finish();
        }, 2000);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
