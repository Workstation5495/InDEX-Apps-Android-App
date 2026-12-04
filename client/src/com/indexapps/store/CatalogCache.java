package com.indexapps.store;

import android.content.Context;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

/**
 * Two-level (memory + disk) cache of parsed server catalog pages.
 * Lets the store open instantly from the last known state and refresh in the background.
 */
public final class CatalogCache {
    public static final long FRESH_MS = 3 * 60 * 1000L;
    private static final long MAX_AGE_MS = 7L * 24 * 3600 * 1000L;

    private static final Map<String, Entry> mem = new HashMap<String, Entry>();

    public static final class Entry {
        public final ApiClient.CatalogResult data;
        public final long savedAt;

        Entry(ApiClient.CatalogResult data, long savedAt) {
            this.data = data;
            this.savedAt = savedAt;
        }

        public boolean isFresh() {
            return System.currentTimeMillis() - savedAt < FRESH_MS;
        }
    }

    private CatalogCache() {}

    private static File fileFor(Context ctx, String key) {
        File dir = new File(ctx.getApplicationContext().getCacheDir(), "catalog_v1");
        if (!dir.exists()) dir.mkdirs();
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] d = md.digest(key.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b & 0xff));
            return new File(dir, sb.toString() + ".bin");
        } catch (Exception e) {
            return new File(dir, String.valueOf(key.hashCode()) + ".bin");
        }
    }

    public static synchronized Entry get(Context ctx, String key) {
        Entry e = mem.get(key);
        if (e != null) {
            if (System.currentTimeMillis() - e.savedAt <= MAX_AGE_MS) return e;
            mem.remove(key);
        }
        File f = fileFor(ctx, key);
        if (!f.exists()) return null;
        ObjectInputStream in = null;
        try {
            long ts = f.lastModified();
            if (System.currentTimeMillis() - ts > MAX_AGE_MS) {
                f.delete();
                return null;
            }
            in = new ObjectInputStream(new FileInputStream(f));
            ApiClient.CatalogResult res = (ApiClient.CatalogResult) in.readObject();
            Entry loaded = new Entry(res, ts);
            if (mem.size() > 16) mem.clear();
            mem.put(key, loaded);
            return loaded;
        } catch (Throwable t) {
            f.delete();
            return null;
        } finally {
            if (in != null) try { in.close(); } catch (Exception ignored) {}
        }
    }

    public static synchronized void put(Context ctx, String key, ApiClient.CatalogResult res) {
        if (res == null || res.apps.isEmpty()) return;
        if (mem.size() > 16) mem.clear();
        mem.put(key, new Entry(res, System.currentTimeMillis()));
        ObjectOutputStream out = null;
        try {
            out = new ObjectOutputStream(new FileOutputStream(fileFor(ctx, key)));
            out.writeObject(res);
        } catch (Throwable ignored) {
        } finally {
            if (out != null) try { out.close(); } catch (Exception ignored) {}
        }
    }

    public static synchronized void clear(Context ctx) {
        mem.clear();
        File dir = new File(ctx.getApplicationContext().getCacheDir(), "catalog_v1");
        File[] fs = dir.listFiles();
        if (fs != null) for (File f : fs) f.delete();
    }
}
