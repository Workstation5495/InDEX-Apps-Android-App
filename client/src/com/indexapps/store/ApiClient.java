package com.indexapps.store;

import android.content.Context;
import android.os.Build;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * Store API facade and shared server data models (API 9+).
 */
public final class ApiClient {
    static {
        if (Build.VERSION.SDK_INT < 19) {
            System.setProperty("http.keepAlive", "false");
        }
    }
    private ApiClient() {}

    public static class ServerCategory implements Serializable {
        private static final long serialVersionUID = 1L;
        public String name;
        public String dataUrl;

        public ServerCategory(String name, String dataUrl) {
            this.name = name;
            this.dataUrl = dataUrl;
        }
    }

    public static class ServerTab implements Serializable {
        private static final long serialVersionUID = 1L;
        public String id;
        public String title;
        public String browseUrl;

        public ServerTab(String id, String title, String browseUrl) {
            this.id = id;
            this.title = title;
            this.browseUrl = browseUrl;
        }
    }

    public static class BannerItem implements Serializable {
        private static final long serialVersionUID = 1L;
        public String imageUrl;
        public String title;
        public String targetUrl;
        public AppItem targetApp;

        public BannerItem(String imageUrl, String title, String targetUrl, AppItem targetApp) {
            this.imageUrl = imageUrl;
            this.title = title;
            this.targetUrl = targetUrl;
            this.targetApp = targetApp;
        }
    }

    public static class CatalogResult implements Serializable {
        private static final long serialVersionUID = 1L;
        public String bannerUrl;
        public ArrayList<String> bannerUrls = new ArrayList<String>();
        public ArrayList<BannerItem> bannerItems = new ArrayList<BannerItem>();
        public ArrayList<ServerCategory> categories = new ArrayList<ServerCategory>();
        public ArrayList<ServerTab> tabs = new ArrayList<ServerTab>();
        public String activeTabUrl;
        public String activeTabTitle;
        public String appsSectionUrl;
        public String gamesSectionUrl;
        public String homeSectionUrl;
        public String libraryUrl;
        public String nextPageUrl;
        public ArrayList<AppItem> apps = new ArrayList<AppItem>();
    }

    public static class SearchResult {
        public ArrayList<AppItem> apps = new ArrayList<AppItem>();
        public String nextPageUrl;
        public String suggestedQuery;
    }

    public static class Recommendation {
        public String title;
        public String message;
        public String appId;
        public String iconUrl;
    }

    public static class TestResult {
        public boolean ok;
        public int appCount;
        public int categoryCount;
        public int tabCount;
        public long elapsedMs;
        public String error;
    }

    private static String userAgent(Context ctx) {
        return FdfeClient.effectiveUserAgent(ctx);
    }

    private static int timeout(Context ctx) {
        return ctx != null ? Prefs.getNetworkTimeoutMs(ctx) : 8000;
    }

    public static CatalogResult fetchCatalog(Context ctx, String baseUrl) throws Exception {
        return FdfeClient.fetchCatalog(ctx, baseUrl);
    }

    public static boolean testConnection(String baseUrl) {
        return testConnectionDetailed(null, baseUrl).ok;
    }

    public static TestResult testConnectionDetailed(Context ctx, String baseUrl) {
        return FdfeClient.testConnection(ctx, baseUrl);
    }

    public static String apiRoot(String baseUrl) {
        String b = (baseUrl == null || baseUrl.trim().length() == 0) ? Prefs.DEFAULT_SERVER_URL : baseUrl.trim();
        while (b.endsWith("/")) b = b.substring(0, b.length() - 1);
        if (b.endsWith("/fdfe")) {
            b = b.substring(0, b.length() - 5);
        }
        return b;
    }

    public static class AuthResult {
        public boolean ok;
        public boolean unsupported;
        public boolean needCaptcha;
        public String username;
        public String email;
        public String token;
        public String error;
    }

    public static class CaptchaResult {
        public boolean ok;
        public boolean unsupported;
        public String id;
        public byte[] imageBytes;
        public String error;
    }

    public static CaptchaResult fetchAccountCaptcha(Context ctx, String baseUrl) {
        CaptchaResult res = new CaptchaResult();
        HttpURLConnection conn = null;
        try {
            String root = apiRoot(baseUrl);
            conn = (HttpURLConnection) new URL(root + "/account/captcha").openConnection();
            int t = timeout(ctx);
            conn.setConnectTimeout(t);
            conn.setReadTimeout(t + 4000);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Connection", "close");
            conn.setRequestProperty("User-Agent", userAgent(ctx));
            int code = conn.getResponseCode();
            if (code == 404 || code == 405) {
                res.unsupported = true;
                return res;
            }
            InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            String body = is != null ? readStream(is) : "";
            JSONObject obj = body.trim().startsWith("{") ? new JSONObject(body) : null;
            if (code >= 200 && code < 300 && obj != null) {
                res.id = obj.optString("id", "");
                String img = obj.optString("image", "");
                int comma = img.indexOf(',');
                if (comma >= 0) img = img.substring(comma + 1);
                if (res.id.length() > 0 && img.length() > 0) {
                    res.imageBytes = android.util.Base64.decode(img, android.util.Base64.DEFAULT);
                    res.ok = res.imageBytes != null && res.imageBytes.length > 0;
                }
            }
            if (!res.ok) {
                res.error = obj != null ? obj.optString("message", obj.optString("error", "HTTP " + code)) : ("HTTP " + code);
            }
        } catch (Exception e) {
            res.error = FdfeClient.describeError(ctx, e);
        } finally {
            if (conn != null) conn.disconnect();
        }
        return res;
    }

    public static void logoutAccountRemote(final Context ctx, final String baseUrl, final String token) {
        if (token == null || token.length() == 0) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    postFormRaw(ctx, apiRoot(baseUrl) + "/account/logout", "", token);
                } catch (Exception ignored) {}
            }
        }).start();
    }

    public static AuthResult loginAccount(Context ctx, String baseUrl, String username, String password) {
        AuthResult res = new AuthResult();
        try {
            String root = apiRoot(baseUrl);
            String form = "nick=" + java.net.URLEncoder.encode(username, "UTF-8")
                    + "&password=" + java.net.URLEncoder.encode(password, "UTF-8");
            HttpResult hr = postFormRaw(ctx, root + "/account/login", form, null);
            if (hr.code == 404 || hr.code == 405) {
                JSONObject payload = new JSONObject();
                payload.put("username", username);
                payload.put("nick", username);
                payload.put("email", username);
                payload.put("password", password);
                hr = postJsonRaw(ctx, root + "/api/login", payload.toString(), null);
            }
            JSONObject obj = hr.body != null && hr.body.trim().startsWith("{") ? new JSONObject(hr.body) : null;
            if (obj != null && hr.code >= 200 && hr.code < 300 && obj.optBoolean("success", obj.optBoolean("ok", true))) {
                res.ok = true;
                res.username = obj.optString("nick", obj.optString("username", username));
                res.email = obj.optString("email", "");
                res.token = obj.optString("token", obj.optString("authToken", "session_" + res.username));
                int uid = obj.optInt("user_id", obj.optInt("id", 0));
                JSONObject uObj = obj.optJSONObject("user");
                if (uid == 0 && uObj != null) {
                    uid = uObj.optInt("id", 0);
                }
                String av = extractAvatarUrl(root, obj, uObj);
                if (uid == 0) {
                    try {
                        JSONObject jPayload = new JSONObject();
                        jPayload.put("username", username);
                        jPayload.put("nick", username);
                        jPayload.put("password", password);
                        HttpResult jHr = postJsonRaw(ctx, root + "/api/login", jPayload.toString(), null);
                        if (jHr.code >= 200 && jHr.code < 300 && jHr.body != null && jHr.body.trim().startsWith("{")) {
                            JSONObject jObj = new JSONObject(jHr.body);
                            int jUid = jObj.optInt("user_id", jObj.optInt("id", 0));
                            if (jUid > 0) uid = jUid;
                            if (av.length() == 0) {
                                av = extractAvatarUrl(root, jObj, jObj.optJSONObject("user"));
                            }
                        }
                    } catch (Exception ignored) {}
                }
                if (ctx != null) {
                    Prefs.setAccountName(ctx, res.username);
                    Prefs.setAccountEmail(ctx, res.email);
                    Prefs.setAccountToken(ctx, res.token);
                    Prefs.setAccountUserId(ctx, uid);
                    if (av.length() > 0) {
                        downloadAvatarToFile(ctx, av, Prefs.getAvatarFile(ctx));
                    }
                }
            } else {
                res.error = obj != null
                        ? obj.optString("message", obj.optString("error", "HTTP " + hr.code))
                        : ("HTTP " + hr.code);
            }
        } catch (Exception e) {
            res.error = FdfeClient.describeError(ctx, e);
        }
        return res;
    }

    private static String extractAvatarUrl(String root, JSONObject obj, JSONObject uObj) {
        String[] keys = new String[]{"avatar_url", "avatarUrl", "avatar", "photo", "image"};
        String raw = "";
        for (String k : keys) {
            String v = obj.optString(k, "");
            if (v.length() > 0 && !"null".equalsIgnoreCase(v)) { raw = v; break; }
            if (uObj != null) {
                v = uObj.optString(k, "");
                if (v.length() > 0 && !"null".equalsIgnoreCase(v)) { raw = v; break; }
            }
        }
        if (raw.length() == 0) return "";
        if (raw.startsWith("http://") || raw.startsWith("https://")) return raw;
        if (raw.startsWith("/")) return resolveUrl(root, raw);
        return resolveUrl(root, "/images/" + raw);
    }

    private static boolean downloadAvatarToFile(Context ctx, String urlStr, File target) {
        HttpURLConnection conn = null;
        InputStream is = null;
        java.io.FileOutputStream fos = null;
        android.graphics.Bitmap raw = null;
        android.graphics.Bitmap cropped = null;
        android.graphics.Bitmap out = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(timeout(ctx));
            conn.setReadTimeout(timeout(ctx) + 4000);
            conn.setRequestProperty("Connection", "close");
            conn.setRequestProperty("User-Agent", userAgent(ctx));
            if (conn.getResponseCode() >= 200 && conn.getResponseCode() < 300) {
                is = conn.getInputStream();
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                int total = 0;
                while ((n = is.read(buf)) != -1) {
                    total += n;
                    if (total > 2 * 1024 * 1024) break;
                    baos.write(buf, 0, n);
                }
                byte[] data = baos.toByteArray();
                android.graphics.BitmapFactory.Options bounds = new android.graphics.BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                android.graphics.BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
                int sample = 1;
                while (bounds.outWidth / sample > 320 || bounds.outHeight / sample > 320) sample *= 2;
                android.graphics.BitmapFactory.Options opts = new android.graphics.BitmapFactory.Options();
                opts.inSampleSize = sample;
                raw = android.graphics.BitmapFactory.decodeByteArray(data, 0, data.length, opts);
                if (raw != null) {
                    int s = Math.min(raw.getWidth(), raw.getHeight());
                    int x = (raw.getWidth() - s) / 2;
                    int y = (raw.getHeight() - s) / 2;
                    cropped = android.graphics.Bitmap.createBitmap(raw, x, y, s, s);
                    out = cropped.getWidth() > 160
                            ? android.graphics.Bitmap.createScaledBitmap(cropped, 160, 160, true)
                            : cropped;
                    fos = new java.io.FileOutputStream(target);
                    out.compress(android.graphics.Bitmap.CompressFormat.PNG, 95, fos);
                    fos.flush();
                    return true;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (fos != null) try { fos.close(); } catch (Exception ignored) {}
            if (is != null) try { is.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
            if (out != null && out != cropped && out != raw) out.recycle();
            if (cropped != null && cropped != raw) cropped.recycle();
            if (raw != null) raw.recycle();
        }
        return false;
    }

    public static AuthResult registerAccount(Context ctx, String baseUrl, String username, String email,
                                             String password, String captchaId, String captchaCode) {
        AuthResult res = new AuthResult();
        try {
            String root = apiRoot(baseUrl);
            if (captchaId != null && captchaId.length() > 0) {
                String form = "nick=" + java.net.URLEncoder.encode(username, "UTF-8")
                        + "&password=" + java.net.URLEncoder.encode(password, "UTF-8")
                        + "&captcha_id=" + java.net.URLEncoder.encode(captchaId, "UTF-8")
                        + "&captcha=" + java.net.URLEncoder.encode(captchaCode != null ? captchaCode : "", "UTF-8");
                if (email != null && email.trim().length() > 0) {
                    form += "&email=" + java.net.URLEncoder.encode(email.trim(), "UTF-8");
                }
                HttpResult hr = postFormRaw(ctx, root + "/account/register", form, null);
                if (hr.code >= 200 && hr.code < 300) {
                    return loginAccount(ctx, baseUrl, username, password);
                }
                if (hr.code != 404 && hr.code != 405) {
                    JSONObject obj = hr.body != null && hr.body.trim().startsWith("{") ? new JSONObject(hr.body) : null;
                    res.needCaptcha = true;
                    res.error = obj != null
                            ? obj.optString("message", obj.optString("error", "HTTP " + hr.code))
                            : ("HTTP " + hr.code);
                    return res;
                }
            }
            JSONObject payload = new JSONObject();
            payload.put("username", username);
            payload.put("nick", username);
            payload.put("email", email);
            payload.put("password", password);
            HttpResult hr = postJsonRaw(ctx, root + "/api/register", payload.toString(), null);
            if (hr.code == 404 || hr.code == 405) {
                res.unsupported = true;
                res.error = ctx != null ? Strings.t(ctx,
                        "Этот сервер не поддерживает регистрацию через API. Зарегистрируйтесь на сайте и войдите здесь.",
                        "This server does not support API registration. Register on the website and sign in here.")
                        : "Registration not supported (HTTP " + hr.code + ")";
                return res;
            }
            JSONObject obj = hr.body != null && hr.body.trim().startsWith("{") ? new JSONObject(hr.body) : null;
            if (obj != null && hr.code >= 200 && hr.code < 300 && obj.optBoolean("success", obj.optBoolean("ok", true))) {
                res.ok = true;
                res.username = obj.optString("username", obj.optString("nick", username));
                res.email = obj.optString("email", email);
                res.token = obj.optString("token", obj.optString("authToken", "session_" + res.username));
                int uid = obj.optInt("user_id", obj.optInt("id", 0));
                if (ctx != null) {
                    Prefs.setAccountName(ctx, res.username);
                    Prefs.setAccountEmail(ctx, res.email);
                    Prefs.setAccountToken(ctx, res.token);
                    Prefs.setAccountUserId(ctx, uid);
                }
            } else {
                res.error = obj != null
                        ? obj.optString("message", obj.optString("error", "HTTP " + hr.code))
                        : ("HTTP " + hr.code);
            }
        } catch (Exception e) {
            res.error = FdfeClient.describeError(ctx, e);
        }
        return res;
    }

    public static class DevListResult {
        public ArrayList<AppItem> apps = new ArrayList<AppItem>();
        public String error;
    }

    public static class AppVersion {
        public String versionName;
        public int versionCode;
        public int minSdk;
        public boolean isCurrent;
        public String apkUrl;
    }

    private static final java.util.Map<String, Integer> packageIdCache =
            new java.util.concurrent.ConcurrentHashMap<String, Integer>();

    public static Integer getCachedPackageId(Context ctx, String baseUrl, String packageName) {
        if (packageName == null || packageName.length() == 0) return null;
        Integer id = packageIdCache.get(packageName);
        if (id != null) return id;
        fetchAppVersions(ctx, baseUrl, packageName, "", 0);
        return packageIdCache.get(packageName);
    }

    public static boolean submitJsonReview(Context ctx, String baseUrl, String packageName,
                                           String title, String content, int rating) throws Exception {
        Integer numId = getCachedPackageId(ctx, baseUrl, packageName);
        if (numId == null || numId <= 0) return false;
        String root = apiRoot(baseUrl);
        JSONObject payload = new JSONObject();
        int uid = ctx != null ? Prefs.getAccountUserId(ctx) : 0;
        if (uid > 0) payload.put("user_id", uid);
        if (ctx != null && Prefs.getAccountName(ctx).length() > 0) {
            payload.put("username", Prefs.getAccountName(ctx));
        }
        payload.put("rating", rating);
        String msg = (title != null && title.length() > 0 && content != null && content.length() > 0)
                ? (title + ": " + content)
                : ((content != null && content.length() > 0) ? content : (title != null ? title : ""));
        payload.put("comment", msg);
        payload.put("title", title != null ? title : "");
        String tok = ctx != null ? Prefs.getAccountToken(ctx) : "";
        HttpResult hr = postJsonRaw(ctx, root + "/api/app/" + numId + "/review", payload.toString(), tok);
        if (hr.code >= 200 && hr.code < 300) {
            return true;
        }
        JSONObject obj = hr.body != null && hr.body.trim().startsWith("{") ? new JSONObject(hr.body) : null;
        throw new Exception(obj != null ? obj.optString("error", "HTTP " + hr.code) : ("HTTP " + hr.code));
    }

    public static void clearPackageIdCache() {
        packageIdCache.clear();
    }

    public static ArrayList<AppVersion> fetchAppVersions(Context ctx, String baseUrl, String packageName,
                                                         String curVerName, int curVerCode) {
        ArrayList<AppVersion> list = new ArrayList<AppVersion>();
        String root = apiRoot(baseUrl);
        HttpURLConnection conn = null;
        try {
            Integer numId = packageName != null ? packageIdCache.get(packageName) : null;
            if (numId == null && packageName != null && packageName.length() > 0) {
                conn = (HttpURLConnection) new URL(root + "/api/apps").openConnection();
                int t = timeout(ctx);
                conn.setConnectTimeout(t);
                conn.setReadTimeout(Math.max(t * 2, 15000));
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", userAgent(ctx));
                if (conn.getResponseCode() == 200) {
                    org.json.JSONArray arr = new org.json.JSONArray(readStream(conn.getInputStream()));
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.optJSONObject(i);
                        if (o == null) continue;
                        String pkg = o.optString("package_name", o.optString("package", o.optString("packageName", "")));
                        int id = o.optInt("id", 0);
                        if (pkg.length() > 0 && id > 0) {
                            packageIdCache.put(pkg, id);
                        }
                    }
                    numId = packageIdCache.get(packageName);
                }
                conn.disconnect();
                conn = null;
            }

            String verUrl = (numId != null && numId > 0)
                    ? (root + "/api/app/" + numId + "/versions")
                    : (root + "/api/versions?doc=" + java.net.URLEncoder.encode(packageName != null ? packageName : "", "UTF-8"));
            conn = (HttpURLConnection) new URL(verUrl).openConnection();
            int t = timeout(ctx);
            conn.setConnectTimeout(t);
            conn.setReadTimeout(t + 4000);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", userAgent(ctx));
            if (conn.getResponseCode() == 200) {
                String body = readStream(conn.getInputStream()).trim();
                org.json.JSONArray arr = body.startsWith("[")
                        ? new org.json.JSONArray(body)
                        : new JSONObject(body).optJSONArray("versions");
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.optJSONObject(i);
                        if (o == null) continue;
                        AppVersion av = new AppVersion();
                        av.versionName = o.optString("version", o.optString("versionName", ""));
                        av.versionCode = o.optInt("version_code", o.optInt("versionCode", 0));
                        av.minSdk = o.optInt("min_api", o.optInt("api", o.optInt("minSdk", 9)));
                        av.isCurrent = o.optBoolean("is_current", i == 0);
                        String apk = o.optString("apk_url", o.optString("apkUrl", ""));
                        if (apk.length() > 0) av.apkUrl = resolveUrl(root, apk);
                        if (av.versionName.length() > 0) list.add(av);
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
        if (list.isEmpty()) {
            AppVersion fallback = new AppVersion();
            fallback.versionName = curVerName != null && curVerName.length() > 0 ? curVerName : String.valueOf(curVerCode);
            fallback.versionCode = curVerCode;
            fallback.minSdk = 9;
            fallback.isCurrent = true;
            list.add(fallback);
        }
        return list;
    }

    public static DevListResult fetchDevApps(Context ctx, String baseUrl) {
        DevListResult res = new DevListResult();
        String root = apiRoot(baseUrl);
        String user = ctx != null ? Prefs.getAccountName(ctx) : "";
        HttpURLConnection conn = null;
        try {
            int t = timeout(ctx);
            conn = (HttpURLConnection) new URL(root + "/api/apps").openConnection();
            conn.setConnectTimeout(t);
            conn.setReadTimeout(Math.max(t * 2, 15000));
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", userAgent(ctx));
            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                org.json.JSONArray arr = new org.json.JSONArray(readStream(conn.getInputStream()));
                parseDevAppsJson(root, arr, res.apps, user);
            } else {
                res.error = "HTTP " + code;
            }
        } catch (Exception e) {
            res.error = FdfeClient.describeError(ctx, e);
        } finally {
            if (conn != null) conn.disconnect();
        }
        return res;
    }

    private static void parseDevAppsJson(String root, org.json.JSONArray arr, ArrayList<AppItem> out, String filterUser) {
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String dev = o.optString("developer", o.optString("author", ""));
            if (filterUser != null && filterUser.length() > 0 && !filterUser.equalsIgnoreCase(dev)) {
                continue;
            }
            AppItem a = new AppItem();
            a.packageName = o.optString("packageName", o.optString("package_name", o.optString("package", "")));
            a.id = o.optString("id", a.packageName);
            a.name = o.optString("name", a.packageName);
            a.developer = dev;
            a.versionName = o.optString("versionName", o.optString("version", "1.0"));
            a.versionCode = o.optInt("versionCode", o.optInt("version_code", 1));
            a.rawCategory = o.optString("category", "user");
            a.category = o.optBoolean("is_game", false) ? "Games" : "Apps";
            a.descEn = o.optString("descEn", o.optString("description", ""));
            a.descRu = o.optString("descRu", a.descEn);
            String icon = o.optString("iconUrl", o.optString("icon", ""));
            if (icon.length() > 0) {
                a.iconUrl = icon.startsWith("http") ? icon : (icon.startsWith("/") ? resolveUrl(root, icon) : resolveUrl(root, "/images/" + icon));
            }
            out.add(a);
        }
    }

    public static String resolveUrl(String baseUrl, String path) {
        if (path == null || path.trim().length() == 0) return "";
        if (path.startsWith("http://") || path.startsWith("https://")) return path;
        if (baseUrl == null || baseUrl.trim().length() == 0) baseUrl = Prefs.DEFAULT_SERVER_URL;
        if (path.startsWith("/")) {
            try {
                URL u = new URL(baseUrl);
                return u.getProtocol() + "://" + u.getAuthority() + path;
            } catch (Exception ignored) {
                return baseUrl + path;
            }
        }
        String b = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        return b + "/" + path;
    }

    private static class HttpResult {
        int code;
        String body;
    }

    private static HttpResult postFormRaw(Context ctx, String urlStr, String formBody, String token) throws Exception {
        return sendBodyRaw(ctx, "POST", urlStr, "application/x-www-form-urlencoded; charset=UTF-8", formBody, token);
    }

    private static HttpResult postJsonRaw(Context ctx, String urlStr, String jsonBody, String token) throws Exception {
        return sendBodyRaw(ctx, "POST", urlStr, "application/json; charset=UTF-8", jsonBody, token);
    }

    private static HttpResult sendBodyRaw(Context ctx, String method, String urlStr, String contentType, String body, String token) throws Exception {
        int maxAttempts = ctx != null ? Prefs.getNetworkRetries(ctx) : 2;
        Exception lastEx = null;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            HttpURLConnection conn = null;
            OutputStream os = null;
            try {
                int t = timeout(ctx);
                URL url = new URL(urlStr);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(t);
                conn.setReadTimeout(t + 4000);
                conn.setRequestMethod(method);
                conn.setDoOutput(true);
                conn.setUseCaches(false);
                conn.setRequestProperty("Connection", "close");
                conn.setRequestProperty("Content-Type", contentType);
                conn.setRequestProperty("User-Agent", userAgent(ctx));
                if (token != null && token.length() > 0) {
                    conn.setRequestProperty("Authorization", "Bearer " + token);
                }
                byte[] bytes = (body != null ? body : "").getBytes("UTF-8");
                conn.setFixedLengthStreamingMode(bytes.length);
                os = conn.getOutputStream();
                os.write(bytes);
                os.flush();
                os.close();
                os = null;
                HttpResult hr = new HttpResult();
                hr.code = conn.getResponseCode();
                InputStream is = hr.code >= 200 && hr.code < 300 ? conn.getInputStream() : conn.getErrorStream();
                hr.body = is != null ? readStream(is) : "";
                return hr;
            } catch (java.io.IOException e) {
                lastEx = e;
                if (attempt + 1 < maxAttempts) continue;
                throw e;
            } finally {
                if (os != null) try { os.close(); } catch (Exception ignored) {}
                if (conn != null) conn.disconnect();
            }
        }
        throw lastEx != null ? lastEx : new java.io.IOException("POST failed");
    }

    private static String readStream(InputStream is) throws Exception {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        } finally {
            if (br != null) try { br.close(); } catch (Exception ignored) {}
        }
    }
}
