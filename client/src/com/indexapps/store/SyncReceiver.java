package com.indexapps.store;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

/**
 * Schedules and triggers periodic background server check-ins & recommendations.
 */
public class SyncReceiver extends BroadcastReceiver {
    public static final String ACTION_BG_SYNC = "com.indexapps.store.ACTION_BG_SYNC";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent != null ? intent.getAction() : "";
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            schedule(context);
        } else if (ACTION_BG_SYNC.equals(action)) {
            if (Prefs.isBgSyncEnabled(context)) {
                context.startService(new Intent(context, SyncService.class));
            }
        }
    }

    public static void schedule(Context ctx) {
        schedule(ctx, false);
    }

    public static void schedule(Context ctx, boolean forceReset) {
        if (ctx == null) return;
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(ctx, SyncReceiver.class);
        i.setAction(ACTION_BG_SYNC);

        if (!Prefs.isBgSyncEnabled(ctx)) {
            PendingIntent cancelPi = PendingIntent.getBroadcast(ctx, 777, i, PendingIntent.FLAG_UPDATE_CURRENT);
            am.cancel(cancelPi);
            cancelPi.cancel();
            return;
        }

        if (!forceReset) {
            PendingIntent existing = PendingIntent.getBroadcast(ctx, 777, i, PendingIntent.FLAG_NO_CREATE);
            if (existing != null) {
                return;
            }
        }

        PendingIntent pi = PendingIntent.getBroadcast(ctx, 777, i, PendingIntent.FLAG_UPDATE_CURRENT);
        am.cancel(pi);

        int hours = Prefs.getBgSyncIntervalHours(ctx);
        if (hours <= 0) return;
        long intervalMs = hours * 3600L * 1000L;
        long firstDelayMs = Math.min(intervalMs, 15L * 60L * 1000L);
        long triggerAt = SystemClock.elapsedRealtime() + firstDelayMs;

        am.setRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, intervalMs, pi);
    }
}
