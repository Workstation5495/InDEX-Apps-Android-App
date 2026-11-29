package com.indexapps.store;

import com.indexapps.client.R;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Periodic background service that checks the catalog and displays
 * app recommendation notifications with the app thumbnail.
 */
public class SyncService extends Service {
    public static final String EXTRA_MANUAL = "extra_manual";
    public static final int NOTIF_RECOMMENDATION_ID = 901;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        final int sid = startId;
        final boolean manual = intent != null && intent.getBooleanExtra(EXTRA_MANUAL, false);
        Log.i("InDEXApps", "SyncService onStartCommand manual=" + manual + " bg=" + Prefs.isBgSyncEnabled(this));
        if (!manual && !Prefs.isBgSyncEnabled(this)) {
            stopSelf(sid);
            return START_NOT_STICKY;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String serverUrl = Prefs.getServerUrl(SyncService.this);
                    ApiClient.CatalogResult cat = FdfeClient.fetchCatalog(SyncService.this, serverUrl);
                    java.util.List<AppItem> compat = new java.util.ArrayList<AppItem>();
                    for (AppItem a : cat.apps) {
                        if (PackageHelper.isCompatible(a)
                                && PackageHelper.getInstallStatus(SyncService.this, a) == PackageHelper.STATUS_NOT_INSTALLED) {
                            compat.add(a);
                        }
                    }
                    Log.i("InDEXApps", "SyncService fetched=" + cat.apps.size() + " compat=" + compat.size());
                    if (!compat.isEmpty()) {
                        AppItem chosen = compat.get(new java.util.Random().nextInt(compat.size()));
                        ApiClient.Recommendation rec = new ApiClient.Recommendation();
                        rec.appId = (chosen.id != null && chosen.id.length() > 0) ? chosen.id : chosen.packageName;
                        rec.iconUrl = chosen.iconUrl;
                        if (Strings.isRu(SyncService.this)) {
                            rec.title = "Рекомендуем: " + chosen.name;
                            rec.message = "Доступно в каталоге — нажмите для просмотра";
                        } else {
                            rec.title = "Recommended: " + chosen.name;
                            rec.message = "Available in catalog — tap to view";
                        }
                        Bitmap thumb = fetchThumbnail(rec.iconUrl);
                        showRecommendation(rec, thumb);
                    }
                } catch (Exception e) {
                    Log.e("InDEXApps", "SyncService failed", e);
                } finally {
                    stopSelf(sid);
                }
            }
        }).start();
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private Bitmap fetchThumbnail(String urlStr) {
        if (urlStr == null || urlStr.length() == 0) {
            return loadFallbackThumb();
        }
        HttpURLConnection conn = null;
        try {
            int t = Prefs.getNetworkTimeoutMs(this);
            String curUrl = urlStr;
            int code = -1;
            for (int hop = 0; hop < 4; hop++) {
                URL url = new URL(curUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(Math.min(t, 5000));
                conn.setReadTimeout(Math.min(t, 6000));
                conn.setRequestProperty("User-Agent", FdfeClient.effectiveUserAgent(this));
                code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    conn.disconnect();
                    conn = null;
                    if (loc == null || loc.length() == 0) break;
                    curUrl = new URL(url, loc).toString();
                    continue;
                }
                break;
            }
            if (conn != null && code >= 200 && code < 300) {
                InputStream is = conn.getInputStream();
                Bitmap raw = BitmapFactory.decodeStream(is);
                is.close();
                if (raw != null) {
                    Bitmap scaled = Bitmap.createScaledBitmap(raw, 96, 96, true);
                    if (scaled != raw) raw.recycle();
                    return scaled;
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
        return loadFallbackThumb();
    }

    private Bitmap loadFallbackThumb() {
        InputStream ais = null;
        try {
            ais = getAssets().open("icons/ic_notify_thumb.png");
            Bitmap thumb = BitmapFactory.decodeStream(ais);
            if (thumb != null) return thumb;
        } catch (Throwable ignored) {
        } finally {
            if (ais != null) try { ais.close(); } catch (Throwable ignored2) {}
        }
        return BitmapFactory.decodeResource(getResources(), R.drawable.ic_launcher);
    }

    @SuppressWarnings("deprecation")
    private void showRecommendation(ApiClient.Recommendation rec, Bitmap thumb) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm == null) return;
        Intent openIntent = new Intent(this, MainActivity.class);
        openIntent.putExtra("open_app_id", rec.appId);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pi = PendingIntent.getActivity(
                this, NOTIF_RECOMMENDATION_ID, openIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        int defaults = 0;
        if (Prefs.isNotifySound(this)) defaults |= Notification.DEFAULT_SOUND;
        if (Prefs.isNotifyVibrate(this)) defaults |= Notification.DEFAULT_VIBRATE;

        Notification n;
        if (Build.VERSION.SDK_INT >= 11) {
            Notification.Builder b = new Notification.Builder(this)
                    .setSmallIcon(R.drawable.stat_notify_marketplace_update)
                    .setTicker(rec.title)
                    .setContentTitle(rec.title)
                    .setContentText(rec.message)
                    .setWhen(System.currentTimeMillis())
                    .setAutoCancel(true)
                    .setContentIntent(pi);
            if (defaults != 0) b.setDefaults(defaults);
            if (thumb != null) b.setLargeIcon(thumb);
            n = b.getNotification();
        } else {
            n = new Notification(R.drawable.stat_notify_marketplace_update,
                    rec.title, System.currentTimeMillis());
            n.flags |= Notification.FLAG_AUTO_CANCEL;
            if (defaults != 0) n.defaults |= defaults;
            n.setLatestEventInfo(this, rec.title, rec.message, pi);
        }
        nm.notify(NOTIF_RECOMMENDATION_ID, n);
    }
}
