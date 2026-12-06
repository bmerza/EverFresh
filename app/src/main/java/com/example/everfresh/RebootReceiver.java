package com.example.everfresh;

import android.app.admin.DevicePolicyManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class RebootReceiver extends BroadcastReceiver {
    private static final String TAG = "EverFresh";
    public static final String ACTION_REBOOT = "com.example.everfresh.action.REBOOT";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (action == null) return;

        // After boot, reschedule if enabled.
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(action)
                || "android.intent.action.QUICKBOOT_POWERON".equals(action)) {
            if (Prefs.isEnabled(context)) {
                RebootScheduler.scheduleNext(context);
            }
            return;
        }

        if (!ACTION_REBOOT.equals(action)) {
            return;
        }

        boolean enabled = Prefs.isEnabled(context);
        DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName admin = new ComponentName(context, AdminReceiver.class);

        if (!enabled) {
            Log.i(TAG, "Reboot skipped: schedule disabled.");
            return;
        }

        // Reschedule first so the next run is armed even if reboot fails.
        RebootScheduler.scheduleNext(context);

        if (dpm == null || !dpm.isAdminActive(admin)) {
            Log.w(TAG, "Reboot skipped: device admin not active.");
            return;
        }

        try {
            Log.i(TAG, "Triggering device reboot via DevicePolicyManager.");
            dpm.reboot(admin);
        } catch (SecurityException se) {
            // Usually means the app is not device owner.
            Log.e(TAG, "Reboot failed: app is not device owner or lacks permission.", se);
        } catch (Throwable t) {
            Log.e(TAG, "Reboot failed.", t);
        }
    }
}
