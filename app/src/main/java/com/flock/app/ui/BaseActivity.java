package com.flock.app.ui;

import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/** Forces right-to-left layout (Persian) whatever the phone language is. */
public abstract class BaseActivity extends AppCompatActivity {
    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    }
}
