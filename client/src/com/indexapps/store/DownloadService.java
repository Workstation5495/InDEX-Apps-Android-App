package com.indexapps.store;

import com.indexapps.client.R;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.IBinder;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Background APK downloader with status-bar progress notifications (API 7 - 19).
 */
public class DownloadService extends Service {
    public static final String ACTION_DOWNLOAD = "com.indexapps.store.ACTION_DOWNLOAD";
    public static final String ACTION_CANCEL = "com.indexapps.store.ACTION_CANCEL";
    public static final String ACTION_PROGRESS = "com.indexapps.store.DOWNLOAD_PROGRESS";
    public static final String EXTRA_APP = "extra_app";
    public static final String EXTRA_APP_ID = "extra_app_id";
    public static final String EXTRA_PERCENT = "extra_percent";
    public static final String EXTRA_STATE = "extra_state"; // 0=downloading, 1=done, -1=error, -2=cancelled
    public static final String EXTRA_ERROR = "extra_error";

    private static final Map<String, Integer> activeProgress =
            Collections.synchronizedMap(new HashMap<String, Integer>());
    private static final java.util.Set<String> cancelledIds =
            Collections.synchronizedSet(new java.util.HashSet<String>());
    private static final java.util.Set<String> inFlightIds =
            Collections.synchronizedSet(new java.util.HashSet<String>());

    private ExecutorService executor;
    private NotificationManager nm;
    private final AtomicInteger activeTasks = new AtomicInteger(0);
    private final AtomicInteger latestStartId = new AtomicInteger(0);

    private static String keyFor(AppItem app) {
        if (app == null) return "";
        return (app.id != null && app.id.length() > 0) ? app.id : (app.packageName != null ? app.packageName : "");
    }

    public static void startDownload(Context ctx, AppItem app) {
        if (ctx == null || app == null) return;
        String key = keyFor(app);
        if (key.length() > 0) cancelledIds.remove(key);
        Intent i = new Intent(ctx, DownloadService.class);
        i.setAction(ACTION_DOWNLOAD);
        i.putExtra(EXTRA_APP, app);
        ctx.startService(i);
    }

    public static void cancelDownload(Context ctx, String appId) {
        if (appId == null) return;
        cancelledIds.add(appId);
        activeProgress.remove(appId);
        Intent i = new Intent(ctx, DownloadService.class);
        i.setAction(ACTION_CANCEL);
        i.putExtra(EXTRA_APP_ID, appId);
        ctx.startService(i);
    }

    public static Integer getProgress(String appId) {
        return activeProgress.get(appId);
    }

    public static File getApkDir() {
        File dir = new File(Environment.getExternalStorageDirectory(), "Download/InDEXApps");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static File getTargetFile(AppItem app) {
        String safe = (app.packageName != null && app.packageName.length() > 0)
                ? app.packageName : ("app_" + app.id);
        safe = safe.replaceAll("[^a-zA-Z0-9._-]", "_");
        return new File(getApkDir(), safe + "_v" + app.versionCode + ".apk");
    }

    @Override
    public void onCreate() {
        super.onCreate();
        executor = Executors.newFixedThreadPool(2);
        nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        latestStartId.set(startId);
        if (intent != null && ACTION_CANCEL.equals(intent.getAction())) {
            String cid = intent.getStringExtra(EXTRA_APP_ID);
            if (cid != null) {
                cancelledIds.add(cid);
                activeProgress.remove(cid);
                if (nm != null) {
                    nm.cancel(notifIdFor(cid, null));
                }
                broadcast(cid, 0, -2, null);
            }
            if (activeTasks.get() <= 0) {
                stopSelf(latestStartId.get());
            }
        } else if (intent != null && ACTION_DOWNLOAD.equals(intent.getAction())) {
            final AppItem app = (AppItem) intent.getSerializableExtra(EXTRA_APP);
            if (app != null && ((app.apkUrl != null && app.apkUrl.length() > 0)
                    || (app.packageName != null && app.packageName.length() > 0))) {
                final String key = keyFor(app);
                app.id = key;
                cancelledIds.remove(key);
                if (!inFlightIds.add(key)) {
                    return START_NOT_STICKY;
                }
                activeTasks.incrementAndGet();
                executor.submit(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            downloadApp(app);
                        } finally {
                            inFlightIds.remove(key);
                            if (activeTasks.decrementAndGet() <= 0) {
                                stopSelf(latestStartId.get());
                            }
                        }
                    }
                });
            } else if (activeTasks.get() <= 0) {
                stopSelf(latestStartId.get());
            }
        } else if (activeTasks.get() <= 0) {
            stopSelf(latestStartId.get());
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (executor != null) executor.shutdownNow();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private static int notifIdFor(String appId, String pkg) {
        String key = (appId != null ? appId : "") + (pkg != null ? pkg : "");
        return (key.hashCode() & 0x7FFFFFFF) % 50000 + 100;
    }

    private void downloadApp(AppItem app) {
        if (app.id == null || app.id.length() == 0) app.id = app.packageName;
        int notifId = notifIdFor(app.id, null);
        File outFile = getTargetFile(app);
        File tmpFile = new File(outFile.getAbsolutePath() + ".part");
        HttpURLConnection conn = null;
        java.io.BufferedInputStream is = null;
        java.io.BufferedOutputStream fos = null;

        try {
            if (cancelledIds.contains(app.id)) {
                broadcast(app.id, 0, -2, null);
                return;
            }
            if (Prefs.isWifiOnly(this)) {
                ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
                NetworkInfo ni = cm != null ? cm.getActiveNetworkInfo() : null;
                if (ni == null || !ni.isConnected() || ni.getType() != ConnectivityManager.TYPE_WIFI) {
                    throw new Exception(Strings.t(this, "Включена загрузка только по Wi-Fi", "Wi-Fi only mode is enabled"));
                }
            }
            if (!Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())) {
                throw new Exception(Strings.t(this, "Внешняя память недоступна", "External storage unavailable"));
            }
            File dir = getApkDir();
            if (!dir.exists() && !dir.mkdirs()) {
                throw new Exception(Strings.t(this, "Нет доступа к папке загрузок", "Cannot create download directory"));
            }

            activeProgress.put(app.id, 0);
            broadcast(app.id, 0, 0, null);
            postProgressNotification(notifId, app.name, 0);

            if (Prefs.isDeleteOldApks(this)) {
                String prefix = (app.packageName != null && app.packageName.length() > 0)
                        ? app.packageName.replaceAll("[^a-zA-Z0-9._-]", "_") + "_v" : null;
                File[] oldFiles = getApkDir().listFiles();
                if (oldFiles != null && prefix != null) {
                    for (File f : oldFiles) {
                        if (f.getName().startsWith(prefix) && f.getName().endsWith(".apk")) f.delete();
                    }
                }
            }

            String targetUrl = app.apkUrl;
            String cookieHeader = null;
            long deliverySize = app.sizeBytes;
            if (targetUrl == null || targetUrl.length() == 0) {
                FdfeClient.DeliveryInfo info = FdfeClient.acquireDelivery(
                        this, Prefs.getServerUrl(this), app.packageName, app.versionCode);
                targetUrl = info.downloadUrl;
                cookieHeader = info.cookieHeader;
                if (info.downloadSize > 0) deliverySize = info.downloadSize;
            }

            int t = Prefs.getNetworkTimeoutMs(this);
            String curUrl = targetUrl;
            int code = -1;
            for (int hop = 0; hop < 5; hop++) {
                URL url = new URL(curUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(t);
                conn.setReadTimeout(t + 15000);
                conn.setRequestProperty("User-Agent", FdfeClient.effectiveUserAgent(this));
                if (cookieHeader != null && cookieHeader.length() > 0) {
                    conn.setRequestProperty("Cookie", cookieHeader);
                }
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
            if (conn == null || code < 200 || code >= 300) {
                throw new Exception(code < 0 ? "Redirect error" : ("HTTP " + code));
            }

            long total = conn.getContentLength();
            if (total <= 0) total = deliverySize;

            is = new java.io.BufferedInputStream(conn.getInputStream(), 262144);
            fos = new java.io.BufferedOutputStream(new FileOutputStream(tmpFile), 262144);
            byte[] buf = new byte[262144];
            long downloaded = 0;
            int read;
            long lastNotify = 0;
            int lastPct = -1;

            while ((read = is.read(buf)) != -1) {
                if (cancelledIds.contains(app.id)) {
                    tmpFile.delete();
                    activeProgress.remove(app.id);
                    if (nm != null) nm.cancel(notifId);
                    broadcast(app.id, 0, -2, null);
                    return;
                }
                fos.write(buf, 0, read);
                downloaded += read;
                int pct = (total > 0) ? (int) ((downloaded * 100L) / total) : 0;
                if (pct > 100) pct = 100;

                long now = System.currentTimeMillis();
                if (now - lastNotify > 450 || (pct == 100 && lastPct < 100)) {
                    lastNotify = now;
                    lastPct = pct;
                    activeProgress.put(app.id, pct);
                    broadcast(app.id, pct, 0, null);
                    postProgressNotification(notifId, app.name, pct);
                }
            }
            if (cancelledIds.contains(app.id)) {
                tmpFile.delete();
                activeProgress.remove(app.id);
                if (nm != null) nm.cancel(notifId);
                broadcast(app.id, 0, -2, null);
                return;
            }
            fos.flush();
            fos.close();
            fos = null;
            is.close();
            is = null;

            if (Prefs.isVerifySha256(this) && app.sha256 != null && app.sha256.trim().length() > 0) {
                String actual = sha256File(tmpFile);
                if (!app.sha256.trim().equalsIgnoreCase(actual)) {
                    tmpFile.delete();
                    throw new Exception(Strings.t(this, "Повреждённый файл (SHA-256)", "Corrupted APK (SHA-256 mismatch)"));
                }
            }

            if (outFile.exists()) outFile.delete();
            if (!tmpFile.renameTo(outFile)) {
                throw new Exception(Strings.t(this, "Не удалось сохранить APK в память", "Could not save APK to storage"));
            }

            activeProgress.remove(app.id);
            broadcast(app.id, 100, 1, null);
            if (Prefs.isKeepDlNotif(this)) {
                postCompleteNotification(notifId, app.name, outFile);
            } else if (nm != null) {
                nm.cancel(notifId);
            }

            if (Prefs.isAutoInstall(this)) {
                PackageHelper.installApk(this, outFile);
            }
        } catch (Exception e) {
            android.util.Log.e("InDEXApps", "Download failed for " + app.packageName, e);
            tmpFile.delete();
            activeProgress.remove(app.id);
            String errMsg = FdfeClient.describeError(this, e);
            broadcast(app.id, 0, -1, errMsg);
            postErrorNotification(notifId, app.name, errMsg);
        } finally {
            if (fos != null) try { fos.close(); } catch (Exception ignored) {}
            if (is != null) try { is.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }
    }

    private void broadcast(String appId, int pct, int state, String err) {
        Intent i = new Intent(ACTION_PROGRESS);
        i.setPackage(getPackageName());
        i.putExtra(EXTRA_APP_ID, appId);
        i.putExtra(EXTRA_PERCENT, pct);
        i.putExtra(EXTRA_STATE, state);
        if (err != null) i.putExtra(EXTRA_ERROR, err);
        sendBroadcast(i);
    }

    @SuppressWarnings("deprecation")
    private void postProgressNotification(int id, String appName, int pct) {
        if (nm == null) return;
        PendingIntent pi = PendingIntent.getActivity(
                this, id, new Intent(this, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT);
        String text = Strings.statusDownloading(this) + " " + pct + "%";

        Notification n;
        if (Build.VERSION.SDK_INT >= 11) {
            Notification.Builder b = new Notification.Builder(this)
                    .setSmallIcon(android.R.drawable.stat_sys_download)
                    .setContentTitle(appName)
                    .setContentText(text)
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setContentIntent(pi);
            if (Build.VERSION.SDK_INT >= 14) {
                b.setProgress(100, pct, pct == 0);
            }
            Bitmap thumb = BitmapFactory.decodeResource(getResources(), Prefs.getLauncherIconRes(this));
            if (thumb != null) b.setLargeIcon(thumb);
            n = b.getNotification();
        } else {
            n = new Notification(android.R.drawable.stat_sys_download, appName + ": " + text, System.currentTimeMillis());
            n.flags |= Notification.FLAG_ONGOING_EVENT;
            n.setLatestEventInfo(this, appName, text, pi);
        }
        nm.notify(id, n);
    }

    @SuppressWarnings("deprecation")
    private void postCompleteNotification(int id, String appName, File apkFile) {
        if (nm == null) return;
        Intent installIntent = new Intent(Intent.ACTION_VIEW);
        installIntent.setDataAndType(Uri.fromFile(apkFile), "application/vnd.android.package-archive");
        installIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pi = PendingIntent.getActivity(this, id, installIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        String text = Strings.statusDownloaded(this);
        int defaults = 0;
        if (!Prefs.isAutoInstall(this)) {
            if (Prefs.isNotifySound(this)) defaults |= Notification.DEFAULT_SOUND;
            if (Prefs.isNotifyVibrate(this)) defaults |= Notification.DEFAULT_VIBRATE;
        }
        Notification n;
        if (Build.VERSION.SDK_INT >= 11) {
            Notification.Builder b = new Notification.Builder(this)
                    .setSmallIcon(R.drawable.stat_sys_install_complete)
                    .setTicker(appName + " — " + text)
                    .setContentTitle(appName)
                    .setContentText(text)
                    .setWhen(System.currentTimeMillis())
                    .setAutoCancel(true)
                    .setContentIntent(pi);
            if (defaults != 0) b.setDefaults(defaults);
            Bitmap thumb = BitmapFactory.decodeResource(getResources(), Prefs.getLauncherIconRes(this));
            if (thumb != null) b.setLargeIcon(thumb);
            n = b.getNotification();
        } else {
            n = new Notification(R.drawable.stat_sys_install_complete, appName + " — " + text, System.currentTimeMillis());
            n.flags |= Notification.FLAG_AUTO_CANCEL;
            if (defaults != 0) n.defaults |= defaults;
            n.setLatestEventInfo(this, appName, text, pi);
        }
        nm.notify(id, n);
    }

    @SuppressWarnings("deprecation")
    private void postErrorNotification(int id, String appName, String err) {
        if (nm == null) return;
        PendingIntent pi = PendingIntent.getActivity(
                this, id, new Intent(this, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT);
        String text = Strings.statusDownloadFailed(this) + (err != null ? (": " + err) : "");
        int defaults = 0;
        if (Prefs.isNotifySound(this)) defaults |= Notification.DEFAULT_SOUND;
        if (Prefs.isNotifyVibrate(this)) defaults |= Notification.DEFAULT_VIBRATE;

        Notification n;
        if (Build.VERSION.SDK_INT >= 11) {
            Notification.Builder b = new Notification.Builder(this)
                    .setSmallIcon(android.R.drawable.stat_notify_error)
                    .setTicker(text)
                    .setContentTitle(appName)
                    .setContentText(text)
                    .setWhen(System.currentTimeMillis())
                    .setAutoCancel(true)
                    .setContentIntent(pi);
            if (defaults != 0) b.setDefaults(defaults);
            n = b.getNotification();
        } else {
            n = new Notification(android.R.drawable.stat_notify_error, text, System.currentTimeMillis());
            n.flags |= Notification.FLAG_AUTO_CANCEL;
            if (defaults != 0) n.defaults |= defaults;
            n.setLatestEventInfo(this, appName, text, pi);
        }
        nm.notify(id, n);
    }

    private static String sha256File(File f) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(f);
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) != -1) {
                md.update(buf, 0, n);
            }
        } finally {
            if (fis != null) try { fis.close(); } catch (Exception ignored) {}
        }
        byte[] digest = md.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }
}
