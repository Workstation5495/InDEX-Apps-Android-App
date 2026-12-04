package com.indexapps.store;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Build;

/**
 * Isolated API 11+ Notification.Builder helper so DownloadService and SyncService
 * never fail Dalvik class verification (VerifyError) on Android 2.3 (API 9-10).
 */
public final class NotifApi11 {
    private NotifApi11() {}

    @SuppressWarnings("deprecation")
    public static Notification buildProgress(Context ctx, int smallIcon, String title, String text,
                                             int pct, PendingIntent pi, Bitmap largeIcon) {
        Notification.Builder b = new Notification.Builder(ctx)
                .setSmallIcon(smallIcon)
                .setContentTitle(title)
                .setContentText(text)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pi);
        if (Build.VERSION.SDK_INT >= 14) {
            b.setProgress(100, pct, pct == 0);
        }
        if (largeIcon != null) {
            b.setLargeIcon(largeIcon);
        }
        return b.getNotification();
    }

    @SuppressWarnings("deprecation")
    public static Notification buildAlert(Context ctx, int smallIcon, String ticker, String title,
                                          String text, int defaults, PendingIntent pi, Bitmap largeIcon) {
        Notification.Builder b = new Notification.Builder(ctx)
                .setSmallIcon(smallIcon)
                .setTicker(ticker)
                .setContentTitle(title)
                .setContentText(text)
                .setWhen(System.currentTimeMillis())
                .setAutoCancel(true)
                .setContentIntent(pi);
        if (defaults != 0) b.setDefaults(defaults);
        if (largeIcon != null) b.setLargeIcon(largeIcon);
        return b.getNotification();
    }
}
