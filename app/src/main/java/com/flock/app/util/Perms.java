package com.flock.app.util;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;

import androidx.core.content.ContextCompat;

import java.util.List;

public class Perms {
    public static boolean has(Context c, String perm) {
        return ContextCompat.checkSelfPermission(c, perm) == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean hasContacts(Context c) {
        return has(c, Manifest.permission.READ_CONTACTS);
    }

    public static boolean hasSendSms(Context c) {
        return has(c, Manifest.permission.SEND_SMS);
    }

    public static boolean hasReadSms(Context c) {
        return has(c, Manifest.permission.READ_SMS);
    }

    public static boolean hasReceiveSms(Context c) {
        return has(c, Manifest.permission.RECEIVE_SMS);
    }

    public static boolean hasLocation(Context c) {
        return has(c, Manifest.permission.ACCESS_FINE_LOCATION)
                || has(c, Manifest.permission.ACCESS_COARSE_LOCATION);
    }

    public static boolean hasNotifications(Context c) {
        return Build.VERSION.SDK_INT < 33 || has(c, Manifest.permission.POST_NOTIFICATIONS);
    }

    public static String[] phonePermissions() {
        if (Build.VERSION.SDK_INT >= 26) {
            return new String[]{Manifest.permission.READ_PHONE_STATE, Manifest.permission.READ_PHONE_NUMBERS};
        }
        return new String[]{Manifest.permission.READ_PHONE_STATE};
    }

    public static boolean hasPhone(Context c) {
        for (String p : phonePermissions()) if (has(c, p)) return true;
        return false;
    }

    /**
     * Reads the SIM phone number. Many SIM cards / operators do not store the number,
     * in that case this returns "" and the user has to type it.
     */
    @SuppressWarnings({"deprecation", "MissingPermission"})
    public static String readPhoneNumber(Context c) {
        if (!hasPhone(c)) return "";
        try {
            TelephonyManager tm = (TelephonyManager) c.getSystemService(Context.TELEPHONY_SERVICE);
            if (tm != null) {
                String n = tm.getLine1Number();
                if (n != null && !n.trim().isEmpty()) return n.trim();
            }
        } catch (Exception ignored) {
        }
        try {
            SubscriptionManager sm = (SubscriptionManager) c.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE);
            if (sm != null) {
                List<SubscriptionInfo> subs = sm.getActiveSubscriptionInfoList();
                if (subs != null) for (SubscriptionInfo s : subs) {
                    String n = s.getNumber();
                    if (n != null && !n.trim().isEmpty()) return n.trim();
                }
            }
        } catch (Exception ignored) {
        }
        return "";
    }
}
