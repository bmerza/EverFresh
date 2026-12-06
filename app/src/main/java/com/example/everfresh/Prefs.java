package com.example.everfresh;

import android.content.Context;
import android.content.SharedPreferences;

public final class Prefs {
    private static final String FILE = "everfresh_prefs";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_INTERVAL_MINUTES = "interval_minutes";

    // Default: 24 hours
    public static final long DEFAULT_INTERVAL_MINUTES = 24L * 60L;

    private Prefs() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context) {
        return prefs(context).getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public static long getIntervalMinutes(Context context) {
        return prefs(context).getLong(KEY_INTERVAL_MINUTES, DEFAULT_INTERVAL_MINUTES);
    }

    public static void setIntervalMinutes(Context context, long minutes) {
        prefs(context).edit().putLong(KEY_INTERVAL_MINUTES, minutes).apply();
    }
}
