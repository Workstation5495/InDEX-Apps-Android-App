package com.indexapps.store;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Memory + disk bitmap loader designed for Android 2.1 - 4.4 heap constraints.
 */
public final class ImageLoader {
    private static ImageLoader instance;

    private final Map<String, Bitmap> memCache;
    private final Map<ImageView, String> activeTargets = Collections.synchronizedMap(new WeakHashMap<ImageView, String>());
    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final File cacheDir;
    private final Context appCtx;
    private final Object diskLock = new Object();

    private ImageLoader(Context ctx) {
        this.appCtx = ctx.getApplicationContext();
        this.cacheDir = new File(appCtx.getCacheDir(), "img_cache_v2");
        if (!cacheDir.exists()) cacheDir.mkdirs();

        final long maxBytes = Runtime.getRuntime().maxMemory() / 8;
        this.memCache = Collections.synchronizedMap(new LinkedHashMap<String, Bitmap>(32, 0.75f, true) {
            private long currentBytes = 0;

            @Override
            public Bitmap put(String key, Bitmap value) {
                if (value != null) {
                    currentBytes += value.getRowBytes() * value.getHeight();
                }
                Bitmap prev = super.put(key, value);
                if (prev != null) {
                    currentBytes -= prev.getRowBytes() * prev.getHeight();
                }
                trim();
                return prev;
            }

            @Override
            public void clear() {
                currentBytes = 0;
                super.clear();
            }

            private void trim() {
                while (currentBytes > maxBytes && size() > 1) {
                    Map.Entry<String, Bitmap> eldest = entrySet().iterator().next();
                    Bitmap b = eldest.getValue();
                    if (b != null) currentBytes -= b.getRowBytes() * b.getHeight();
                    remove(eldest.getKey());
                }
            }
        });
    }

    public static synchronized ImageLoader get(Context ctx) {
        if (instance == null) {
            instance = new ImageLoader(ctx);
        }
        return instance;
    }

    public void load(final String url, final ImageView view, final int placeholderRes) {
        if (url == null || url.trim().length() == 0) {
            activeTargets.remove(view);
            if (placeholderRes != 0) view.setImageResource(placeholderRes);
            return;
        }

        activeTargets.put(view, url);
        Bitmap cached = memCache.get(url);
        if (cached != null && !cached.isRecycled()) {
            view.setImageBitmap(cached);
            return;
        }

        if (placeholderRes != 0) {
            view.setImageResource(placeholderRes);
        }

        executor.submit(new Runnable() {
            @Override
            public void run() {
                final Bitmap bmp = fetchOrLoadDisk(url);
                if (bmp == null) return;
                memCache.put(url, bmp);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        String current = activeTargets.get(view);
                        if (url.equals(current)) {
                            view.setImageBitmap(bmp);
                        }
                    }
                });
            }
        });
    }

    public long getCacheSizeBytes() {
        long total = 0;
        File[] files = cacheDir.listFiles();
        if (files != null) {
            for (File f : files) total += f.length();
        }
        return total;
    }

    public void clearCache() {
        memCache.clear();
        File[] files = cacheDir.listFiles();
        if (files != null) {
            for (File f : files) f.delete();
        }
    }

    private Bitmap fetchOrLoadDisk(String urlStr) {
        boolean useDisk = Prefs.isEnableImageCache(appCtx);
        File diskFile = new File(cacheDir, md5(urlStr) + ".img");
        if (useDisk && diskFile.exists() && diskFile.length() > 0) {
            synchronized (diskLock) {
                if (diskFile.exists() && diskFile.length() > 0) {
                    Bitmap b = decodeSafe(diskFile);
                    if (b != null) return b;
                }
            }
        }

        HttpURLConnection conn = null;
        File tmpFile = new File(cacheDir, md5(urlStr) + "_" + Thread.currentThread().getId() + ".tmp");
        InputStream is = null;
        FileOutputStream fos = null;
        try {
            int t = Prefs.getNetworkTimeoutMs(appCtx);
            String curUrl = urlStr;
            int code = -1;
            for (int hop = 0; hop < 4; hop++) {
                URL url = new URL(curUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(t);
                conn.setReadTimeout(t + 3000);
                conn.setRequestProperty("User-Agent", FdfeClient.effectiveUserAgent(appCtx));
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
                is = conn.getInputStream();
                fos = new FileOutputStream(tmpFile);
                byte[] buf = new byte[16384];
                int n;
                while ((n = is.read(buf)) != -1) {
                    fos.write(buf, 0, n);
                }
                fos.flush();
                fos.close();
                fos = null;
                is.close();
                is = null;

                if (useDisk) {
                    synchronized (diskLock) {
                        if (diskFile.exists()) diskFile.delete();
                        if (!tmpFile.renameTo(diskFile)) {
                            Bitmap b = decodeSafe(tmpFile);
                            tmpFile.delete();
                            return b;
                        }
                        return decodeSafe(diskFile);
                    }
                } else {
                    Bitmap b = decodeSafe(tmpFile);
                    tmpFile.delete();
                    return b;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (fos != null) try { fos.close(); } catch (Exception ignored2) {}
            if (is != null) try { is.close(); } catch (Exception ignored2) {}
            if (conn != null) conn.disconnect();
            if (tmpFile.exists()) tmpFile.delete();
        }
        return null;
    }

    private Bitmap decodeSafe(File file) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while (maxDim / sample > 900) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
        } catch (OutOfMemoryError oom) {
            memCache.clear();
            System.gc();
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private static String md5(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] d = md.digest(s.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(s.hashCode());
        }
    }
}
