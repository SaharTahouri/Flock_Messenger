
package com.flock.app.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;

import java.util.Locale;

public class LocationHelper {

    public interface Callback {
        void onResult(Location location);
    }

    @SuppressLint("MissingPermission")
    public static void getCurrent(Context c, Callback cb) {

        LocationManager lm = (LocationManager)
                c.getSystemService(Context.LOCATION_SERVICE);

        if (lm == null) {
            cb.onResult(null);
            return;
        }

        try {
            String provider = null;

            if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                provider = LocationManager.GPS_PROVIDER;
            } else if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                provider = LocationManager.NETWORK_PROVIDER;
            }

            if (provider == null) {
                cb.onResult(null);
                return;
            }

            final String p = provider;

            if (Build.VERSION.SDK_INT >= 30) {

                lm.getCurrentLocation(
                        p,
                        null,
                        c.getMainExecutor(),
                        location -> {
                            cb.onResult(
                                    location != null ? location : lastKnown(lm)
                            );
                        }
                );

            } else {
                cb.onResult(lastKnown(lm));
            }

        } catch (SecurityException e) {
            cb.onResult(null);
        }
    }

    @SuppressLint("MissingPermission")
    private static Location lastKnown(LocationManager lm) {

        Location best = null;

        for (String name : lm.getProviders(true)) {

            Location l = lm.getLastKnownLocation(name);

            if (l != null &&
                    (best == null || l.getTime() > best.getTime())) {
                best = l;
            }
        }

        return best;
    }

    public static String mapsLink(Location l) {

        return String.format(
                Locale.US,
                "https://maps.google.com/?q=%.6f,%.6f",
                l.getLatitude(),
                l.getLongitude()
        );
    }
}
