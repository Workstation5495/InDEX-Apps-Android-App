package com.indexapps.store;

import android.content.Context;
import android.os.Build;
import org.json.JSONObject;
import java.io.BufferedReader;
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
        if (ctx != null && "dalvik".equals(Prefs.getUserAgentMode(ctx))) {
            return "Dalvik/1.6.0 (Linux; U; Android " + Build.VERSION.RELEASE + "; " + Build.MODEL + ")";
        }
        return "InDEX-Apps/26.0.0 (Android " + Build.VERSION.RELEASE + ")";
    }

    private static int timeout(Context ctx) {
        return ctx != null ? Prefs.getNetworkTimeoutMs(ctx) : 8000;
    }

    public static CatalogResult fetchCatalog(Context ctx, String baseUrl) throws Exception {
        return FdfeClient.fetchCatalog(ctx, baseUrl);
    }

    public static Recommendation sendCheckin(Context ctx, String baseUrl, int installedCount) throws Exception {
        JSONObject payload = new JSONObject();
        payload.put("appVersion", "26.0.0");
        payload.put("lang", Prefs.getLanguage(ctx));
        payload.put("sdk", Build.VERSION.SDK_INT);

        String resp = postJson(ctx, baseUrl + "/api/checkin", payload.toString());
        if (resp == null || resp.trim().length() == 0) return null;
        JSONObject root = new JSONObject(resp);
        JSONObject rec = root.optJSONObject("recommendation");
        if (rec == null) return null;

        Recommendation r = new Recommendation();
        r.title = rec.optString("title", "InDEX Apps");
        r.message = rec.optString("message", "");
        r.appId = rec.optString("appId", "");
        r.iconUrl = resolveUrl(baseUrl, rec.optString("iconUrl", ""));
        return r.message.length() > 0 ? r : null;
    }

    public static boolean testConnection(String baseUrl) {
        return testConnectionDetailed(null, baseUrl).ok;
    }

    public static TestResult testConnectionDetailed(Context ctx, String baseUrl) {
        return FdfeClient.testConnection(ctx, baseUrl);
    }

    public static String resolveUrl(String baseUrl, String path) {
        if (path == null || path.trim().length() == 0) return "";
        if (path.startsWith("http://") || path.startsWith("https://")) return path;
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

    private static String postJson(Context ctx, String urlStr, String jsonBody) throws Exception {
        HttpURLConnection conn = null;
        try {
            int t = timeout(ctx);
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(t);
            conn.setReadTimeout(t + 4000);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("User-Agent", userAgent(ctx));
            byte[] bytes = jsonBody.getBytes("UTF-8");
            conn.setFixedLengthStreamingMode(bytes.length);
            OutputStream os = conn.getOutputStream();
            os.write(bytes);
            os.flush();
            os.close();
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new Exception("HTTP " + code);
            }
            return readStream(conn.getInputStream());
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String readStream(InputStream is) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line).append('\n');
        }
        br.close();
        return sb.toString();
    }
}
