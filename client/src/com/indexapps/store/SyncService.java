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
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Periodic background service that checks the catalog and displays
 * app recommendation notifications with the app thumbnail.
 */
public class SyncService extends Service {
    public static final String EXTRA_MANUAL = "extra_manual";
    public static final int NOTIF_RECOMMENDATION_ID = 901;
    private final AtomicInteger activeTasks = new AtomicInteger(0);
    private final AtomicInteger latestStartId = new AtomicInteger(0);

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        latestStartId.set(startId);
        final boolean manual = intent != null && intent.getBooleanExtra(EXTRA_MANUAL, false);
        Log.i("InDEXApps", "SyncService onStartCommand manual=" + manual + " bg=" + Prefs.isBgSyncEnabled(this));
        if (!manual && !Prefs.isBgSyncEnabled(this)) {
            if (activeTasks.get() <= 0) stopSelf(latestStartId.get());
            return START_NOT_STICKY;
        }
        activeTasks.incrementAndGet();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final String serverUrl = Prefs.getServerUrl(SyncService.this);
                    final CatalogCache.Entry cached = CatalogCache.get(SyncService.this, serverUrl + "|catalog");
                    ApiClient.CatalogResult cat = null;
                    if (!manual && cached != null && cached.isFresh()) {
                        cat = cached.data;
                    } else {
                        final java.util.concurrent.atomic.AtomicReference<ApiClient.CatalogResult> netHolder =
                                new java.util.concurrent.atomic.AtomicReference<ApiClient.CatalogResult>(null);
                        Thread fetchThread = new Thread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    ApiClient.CatalogResult res = FdfeClient.fetchCatalog(SyncService.this, serverUrl);
                                    CatalogCache.put(SyncService.this, serverUrl + "|catalog", res);
                                    netHolder.set(res);
                                } catch (Throwable netErr) {
                                    Log.w("InDEXApps", "SyncService network fetch failed", netErr);
                                }
                            }
                        });
                        fetchThread.start();
                        try {
                            fetchThread.join(manual ? 5000L : 10000L);
                        } catch (InterruptedException ignored) {}
                        cat = netHolder.get();
                        if (cat == null && cached != null) {
                            cat = cached.data;
                        }
                    }
                    if (cat == null || cat.apps.isEmpty()) {
                        return;
                    }
                    java.util.List<AppItem> updates = new java.util.ArrayList<AppItem>();
                    java.util.List<AppItem> compat = new java.util.ArrayList<AppItem>();
                    for (AppItem a : cat.apps) {
                        if (!PackageHelper.isCompatible(a)) continue;
                        int st = PackageHelper.getInstallStatus(SyncService.this, a);
                        if (st == PackageHelper.STATUS_UPDATE_AVAILABLE) {
                            updates.add(a);
                        } else if (st == PackageHelper.STATUS_NOT_INSTALLED) {
                            compat.add(a);
                        }
                    }
                    Log.i("InDEXApps", "SyncService fetched=" + cat.apps.size() + " updates=" + updates.size() + " compat=" + compat.size());
                    if (!updates.isEmpty()) {
                        AppItem chosen = updates.get(0);
                        ApiClient.Recommendation rec = new ApiClient.Recommendation();
                        rec.appId = (chosen.id != null && chosen.id.length() > 0) ? chosen.id : chosen.packageName;
                        rec.iconUrl = chosen.iconUrl;
                        if (Strings.isRu(SyncService.this)) {
                            rec.title = "Доступно обновление: " + chosen.name;
                            rec.message = "Версия " + chosen.versionName + " — нажмите для обновления";
                        } else {
                            rec.title = "Update available: " + chosen.name;
                            rec.message = "Version " + chosen.versionName + " — tap to update";
                        }
                        Bitmap thumb = (Build.VERSION.SDK_INT >= 11) ? fetchThumbnail(rec.iconUrl) : null;
                        showRecommendation(rec, thumb);
                    } else if (!compat.isEmpty()) {
                        String lastPkg = Prefs.getLastRecommendedApp(SyncService.this);
                        java.util.List<AppItem> pool = new java.util.ArrayList<AppItem>();
                        for (AppItem c : compat) {
                            if (c.packageName != null && !c.packageName.equals(lastPkg)) pool.add(c);
                        }
                        if (pool.isEmpty()) pool.addAll(compat);
                        AppItem chosen = pool.get(new java.util.Random().nextInt(pool.size()));
                        Prefs.setLastRecommendedApp(SyncService.this, chosen.packageName);
                        ApiClient.Recommendation rec = new ApiClient.Recommendation();
                        rec.appId = (chosen.id != null && chosen.id.length() > 0) ? chosen.id : chosen.packageName;
                        rec.iconUrl = chosen.iconUrl;
                        if (Strings.isRu(SyncService.this)) {
                            rec.title = "Рекомендуем: " + chosen.name;
                            rec.message = "Совместимо с устройством — нажмите для просмотра";
                        } else {
                            rec.title = "Recommended: " + chosen.name;
                            rec.message = "Compatible with your device — tap to view";
                        }
                        Bitmap thumb = (Build.VERSION.SDK_INT >= 11) ? fetchThumbnail(rec.iconUrl) : null;
                        showRecommendation(rec, thumb);
                    }
                } catch (Throwable e) {
                    Log.e("InDEXApps", "SyncService failed", e);
                } finally {
                    if (activeTasks.decrementAndGet() <= 0) {
                        stopSelf(latestStartId.get());
                    }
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
                InputStream is = null;
                try {
                    is = conn.getInputStream();
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    int n;
                    int totalRead = 0;
                    while ((n = is.read(buf)) != -1) {
                        totalRead += n;
                        if (totalRead > 2 * 1024 * 1024) break;
                        baos.write(buf, 0, n);
                    }
                    byte[] data = baos.toByteArray();
                    BitmapFactory.Options bounds = new BitmapFactory.Options();
                    bounds.inJustDecodeBounds = true;
                    BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
                    int sample = 1;
                    while (bounds.outWidth / sample > 192 || bounds.outHeight / sample > 192) {
                        sample *= 2;
                    }
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inSampleSize = sample;
                    Bitmap raw = BitmapFactory.decodeByteArray(data, 0, data.length, opts);
                    if (raw != null) {
                        Bitmap scaled = Bitmap.createScaledBitmap(raw, 96, 96, true);
                        if (scaled != raw) raw.recycle();
                        return scaled;
                    }
                } finally {
                    if (is != null) try { is.close(); } catch (Exception ignored) {}
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
        return loadFallbackThumb();
    }

    private Bitmap loadFallbackThumb() {
        return BitmapFactory.decodeResource(getResources(), Prefs.getLauncherIconRes(this));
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
