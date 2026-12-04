package com.indexapps.store;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.text.Html;
import android.util.DisplayMetrics;
import com.google.android.finsky.remoting.protos.AndroidAppDelivery;
import com.google.android.finsky.remoting.protos.Browse;
import com.google.android.finsky.remoting.protos.Buy;
import com.google.android.finsky.remoting.protos.Common;
import com.google.android.finsky.remoting.protos.Containers;
import com.google.android.finsky.remoting.protos.Details;
import com.google.android.finsky.remoting.protos.Doc;
import com.google.android.finsky.remoting.protos.DocAnnotations;
import com.google.android.finsky.remoting.protos.DocDetails;
import com.google.android.finsky.remoting.protos.DocList;
import com.google.android.finsky.remoting.protos.DocumentV1;
import com.google.android.finsky.remoting.protos.DocumentV2;
import com.google.android.finsky.remoting.protos.Rating;
import com.google.android.finsky.remoting.protos.Response;
import com.google.android.finsky.remoting.protos.Rev;
import com.google.android.finsky.remoting.protos.ReviewResponse;
import com.google.android.finsky.remoting.protos.Search;
import com.google.android.finsky.remoting.protos.Toc;
import com.google.protobuf.micro.InvalidProtocolBufferMicroException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import javax.net.ssl.SSLException;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Full native OldMarket / FDFE Protobuf client (Vending 3.4.7 protocol).
 * Supports TOC, Browse categories, Server sorting tabs/charts, Promo banners,
 * List pagination, DocV2 & DocV1/Bucket fallback, Search + suggestions,
 * Details + permissions + related/moreBy, Purchase + Delivery fallback,
 * Reviews, Flagging, Library, and TOS acceptance.
 */
public final class FdfeClient {
    private FdfeClient() {}

    public static class DeliveryInfo {
        public String downloadUrl;
        public String cookieHeader;
        public long downloadSize;
        public String signature;
    }

    public static class ReviewItem {
        public String author;
        public int rating;
        public String title;
        public String comment;
        public String version;
        public long timestamp;
    }

    public static String describeError(Context ctx, Throwable e) {
        if (e == null) {
            return ctx != null ? Strings.t(ctx, "Неизвестная ошибка", "Unknown error") : "Unknown error";
        }
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        if (root != e && (root instanceof UnknownHostException
                || root instanceof SocketTimeoutException
                || root instanceof ConnectException
                || root instanceof SSLException
                || root instanceof InvalidProtocolBufferMicroException
                || root instanceof EOFException)) {
            e = root;
        }
        String msg = e.getMessage();
        if (e instanceof UnknownHostException) {
            return ctx != null
                    ? Strings.t(ctx, "Сервер не найден. Проверьте интернет или VPN.", "Server not found. Check internet or VPN.")
                    : "Host unreachable";
        }
        if (e instanceof SocketTimeoutException) {
            return ctx != null
                    ? Strings.t(ctx, "Сервер не ответил вовремя (таймаут соединения).", "Server timed out.")
                    : "Connection timeout";
        }
        if (e instanceof ConnectException) {
            return ctx != null
                    ? Strings.t(ctx, "Не удалось подключиться к серверу (соединение отклонено).", "Could not connect to server (connection refused).")
                    : "Connection refused";
        }
        if (e instanceof MalformedURLException) {
            return ctx != null
                    ? Strings.t(ctx, "Некорректный адрес сервера.", "Invalid server URL.")
                    : "Invalid URL";
        }
        if (e instanceof SSLException) {
            return ctx != null
                    ? Strings.t(ctx, "Ошибка защищённого соединения (SSL).", "SSL connection error.")
                    : "SSL error";
        }
        if (e instanceof java.util.zip.ZipException) {
            return ctx != null
                    ? Strings.t(ctx, "Ошибка распаковки ответа сервера (GZIP).", "Server GZIP decompression error.")
                    : "GZIP error";
        }
        if (e instanceof InvalidProtocolBufferMicroException || e instanceof EOFException) {
            return ctx != null
                    ? Strings.t(ctx, "Сервер вернул некорректный ответ FDFE.", "Invalid FDFE response from server.")
                    : "Invalid protobuf response";
        }
        if (e instanceof org.json.JSONException) {
            return ctx != null
                    ? Strings.t(ctx, "Сервер вернул некорректный JSON.", "Invalid JSON response from server.")
                    : "Invalid JSON response";
        }
        if (e instanceof java.io.FileNotFoundException) {
            return ctx != null
                    ? Strings.t(ctx, "Файл или ресурс не найден (404).", "File or resource not found (404).")
                    : "File not found";
        }
        if (e instanceof SecurityException) {
            return ctx != null
                    ? Strings.t(ctx, "Недостаточно прав доступа.", "Permission denied.")
                    : "Permission denied";
        }
        if (msg != null) {
            if (msg.contains("HTTP 404")) {
                return ctx != null ? Strings.t(ctx, "Раздел не найден на сервере (404).", "Not found on server (404).") : "HTTP 404";
            }
            if (msg.contains("HTTP 401") || msg.contains("HTTP 403")) {
                return ctx != null ? Strings.t(ctx, "Доступ запрещён сервером (403).", "Access denied by server (403).") : "HTTP 403";
            }
            if (msg.contains("HTTP 500") || msg.contains("HTTP 502") || msg.contains("HTTP 503")) {
                return ctx != null ? Strings.t(ctx, "Временная ошибка сервера (" + msg + ").", "Temporary server error (" + msg + ").") : msg;
            }
            if (msg.trim().length() > 0) return msg;
        }
        return e.getClass().getSimpleName();
    }

    public static ApiClient.CatalogResult fetchCatalog(Context ctx, String baseUrl) throws Exception {
        Response.ResponseWrapper tocWrap = getProto(ctx, joinUrl(baseUrl, "toc"));
        if (tocWrap == null || !tocWrap.hasPayload() || !tocWrap.getPayload().hasTocResponse()) {
            throw new Exception(ctx != null
                    ? Strings.t(ctx, "Сервер не вернул конфигурацию /toc", "Invalid FDFE /toc response")
                    : "Invalid FDFE /toc response");
        }
        Toc.TocResponse toc = tocWrap.getPayload().getTocResponse();

        String appsLandingUrl = null;
        String libraryUrl = null;
        for (Toc.CorpusMetadata c : toc.getCorpusList()) {
            if (c.getBackend() == 3) {
                if (notEmpty(c.getLandingUrl())) appsLandingUrl = c.getLandingUrl();
                if (notEmpty(c.getLibraryUrl())) libraryUrl = c.getLibraryUrl();
                break;
            }
        }
        if (!notEmpty(appsLandingUrl)) {
            appsLandingUrl = toc.getHomeUrl();
        }
        if (!notEmpty(appsLandingUrl)) {
            for (Toc.CorpusMetadata c : toc.getCorpusList()) {
                if (notEmpty(c.getLandingUrl())) {
                    appsLandingUrl = c.getLandingUrl();
                    break;
                }
            }
        }
        if (!notEmpty(appsLandingUrl)) {
            appsLandingUrl = "browse?c=3";
        }

        ApiClient.CatalogResult result = fetchBrowseOrListInternal(ctx, baseUrl, appsLandingUrl, 0);
        if (result.apps.isEmpty() && notEmpty(toc.getHomeUrl()) && !toc.getHomeUrl().equals(appsLandingUrl)) {
            try {
                ApiClient.CatalogResult homeRes = fetchBrowseOrListInternal(ctx, baseUrl, toc.getHomeUrl(), 0);
                mergeFallbackCatalog(result, homeRes);
            } catch (Exception ignored) {}
        }

        result.homeSectionUrl = appsLandingUrl;
        result.libraryUrl = libraryUrl;
        if (!notEmpty(result.gamesSectionUrl) && baseUrl != null && baseUrl.contains("oldmarket.xyz")) {
            result.gamesSectionUrl = "list?sec=games";
        }
        if (!notEmpty(result.appsSectionUrl) && baseUrl != null && baseUrl.contains("oldmarket.xyz")) {
            result.appsSectionUrl = "list?sec=apps";
        }
        if (result.bannerItems.isEmpty() && result.bannerUrls.isEmpty()
                && (baseUrl == null || !baseUrl.contains("oldmarket.xyz"))) {
            fetchFallbackJsonBanners(baseUrl, result);
        }
        return result;
    }

    public static ApiClient.CatalogResult fetchBrowseOrList(Context ctx, String baseUrl, String relUrl) throws Exception {
        return fetchBrowseOrListInternal(ctx, baseUrl, relUrl, 0);
    }

    private static ApiClient.CatalogResult fetchBrowseOrListInternal(
            Context ctx, String baseUrl, String relUrl, int depth) throws Exception {
        ApiClient.CatalogResult result = new ApiClient.CatalogResult();
        Map<String, AppItem> mainApps = new LinkedHashMap<String, AppItem>();
        Map<String, AppItem> promoApps = new LinkedHashMap<String, AppItem>();
        Map<String, ApiClient.ServerCategory> catMap = new LinkedHashMap<String, ApiClient.ServerCategory>();
        Map<String, ApiClient.ServerTab> tabMap = new LinkedHashMap<String, ApiClient.ServerTab>();
        Map<String, ApiClient.BannerItem> bannerMap = new LinkedHashMap<String, ApiClient.BannerItem>();
        String[] nextHolder = new String[1];
        String[] sectionHolder = new String[2]; // [0]=appsSectionUrl, [1]=gamesSectionUrl

        Response.ResponseWrapper wrap = getProto(ctx, joinUrl(baseUrl, relUrl));
        if (wrap != null && wrap.hasPayload()) {
            Response.Payload p = wrap.getPayload();
            if (p.hasBrowseResponse()) {
                Browse.BrowseResponse br = p.getBrowseResponse();
                for (Browse.BrowseLink link : br.getCategoryList()) {
                    if (notEmpty(link.getDataUrl()) && notEmpty(link.getName())) {
                        String lowUrl = link.getDataUrl().toLowerCase(Locale.US);
                        if (lowUrl.contains("cat=notworked") || lowUrl.contains("cat=not_worked")) continue;
                        catMap.put(link.getDataUrl(), new ApiClient.ServerCategory(link.getName(), link.getDataUrl()));
                    }
                }
                final Map<String, ApiClient.BannerItem> promoBanners = new LinkedHashMap<String, ApiClient.BannerItem>();
                final String[] promoSections = new String[2];
                Thread promoThread = null;
                if (notEmpty(br.getPromoUrl())) {
                    final Context fctx = ctx;
                    final String fbase = baseUrl;
                    final String promoUrl = br.getPromoUrl();
                    final Map<String, AppItem> fPromoApps = promoApps;
                    promoThread = new Thread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                collectFromSingleUrl(fctx, fbase, promoUrl, fPromoApps, null, promoBanners, null, promoSections, true);
                            } catch (Exception ignored) {}
                        }
                    });
                    promoThread.start();
                }
                if (notEmpty(br.getContentsUrl())) {
                    collectFromSingleUrl(ctx, baseUrl, br.getContentsUrl(), mainApps, tabMap, bannerMap, nextHolder, sectionHolder, false);
                }
                boolean promoJoined = false;
                if (promoThread != null) {
                    try {
                        promoThread.join();
                        promoJoined = true;
                    } catch (InterruptedException ignored) {}
                    if (promoJoined) {
                        Map<String, ApiClient.BannerItem> merged = new LinkedHashMap<String, ApiClient.BannerItem>(promoBanners);
                        for (Map.Entry<String, ApiClient.BannerItem> en : bannerMap.entrySet()) {
                            if (!merged.containsKey(en.getKey())) merged.put(en.getKey(), en.getValue());
                        }
                        bannerMap.clear();
                        bannerMap.putAll(merged);
                        if (!notEmpty(sectionHolder[0]) && notEmpty(promoSections[0])) sectionHolder[0] = promoSections[0];
                        if (!notEmpty(sectionHolder[1]) && notEmpty(promoSections[1])) sectionHolder[1] = promoSections[1];
                    }
                }

                // If contentsUrl returned FDFE sorting tabs (e.g. list?sec=apps&tabs=1) with 0 inline apps,
                // follow the first server tab automatically to load the actual paginated app list.
                if (mainApps.isEmpty() && !tabMap.isEmpty() && depth < 1) {
                    ApiClient.ServerTab firstTab = tabMap.values().iterator().next();
                    try {
                        ApiClient.CatalogResult tabRes = fetchTabList(ctx, baseUrl, firstTab.browseUrl);
                        result.activeTabUrl = firstTab.browseUrl;
                        result.activeTabTitle = firstTab.title;
                        for (AppItem a : tabRes.apps) {
                            if (notEmpty(a.packageName) && !mainApps.containsKey(a.packageName)) {
                                mainApps.put(a.packageName, a);
                            }
                        }
                        if (notEmpty(tabRes.nextPageUrl)) {
                            nextHolder[0] = tabRes.nextPageUrl;
                        }
                        if (bannerMap.isEmpty() && !tabRes.bannerItems.isEmpty()) {
                            for (ApiClient.BannerItem bi : tabRes.bannerItems) {
                                bannerMap.put(bi.imageUrl, bi);
                            }
                        }
                        if (catMap.isEmpty() && !tabRes.categories.isEmpty()) {
                            for (ApiClient.ServerCategory sc : tabRes.categories) {
                                catMap.put(sc.dataUrl, sc);
                            }
                        }
                    } catch (Exception ignored) {}
                }

                if (mainApps.isEmpty() && promoJoined && !promoApps.isEmpty()) {
                    mainApps.putAll(promoApps);
                }
                if (mainApps.isEmpty() && !catMap.isEmpty() && depth < 1) {
                    ApiClient.ServerCategory firstCat = catMap.values().iterator().next();
                    try {
                        ApiClient.CatalogResult catRes = fetchBrowseOrListInternal(ctx, baseUrl, firstCat.dataUrl, depth + 1);
                        for (AppItem a : catRes.apps) {
                            if (notEmpty(a.packageName) && !mainApps.containsKey(a.packageName)) {
                                mainApps.put(a.packageName, a);
                            }
                        }
                        if (!notEmpty(nextHolder[0])) nextHolder[0] = catRes.nextPageUrl;
                    } catch (Exception ignored) {}
                }
            } else if (p.hasListResponse()) {
                collectListResponse(baseUrl, p.getListResponse(), mainApps, tabMap, bannerMap, nextHolder, sectionHolder, false);
                if (mainApps.isEmpty() && !tabMap.isEmpty() && depth < 1) {
                    ApiClient.ServerTab firstTab = tabMap.values().iterator().next();
                    try {
                        ApiClient.CatalogResult tabRes = fetchTabList(ctx, baseUrl, firstTab.browseUrl);
                        result.activeTabUrl = firstTab.browseUrl;
                        result.activeTabTitle = firstTab.title;
                        for (AppItem a : tabRes.apps) {
                            if (notEmpty(a.packageName) && !mainApps.containsKey(a.packageName)) {
                                mainApps.put(a.packageName, a);
                            }
                        }
                        if (notEmpty(tabRes.nextPageUrl)) nextHolder[0] = tabRes.nextPageUrl;
                    } catch (Exception ignored) {}
                }
            }
        }

        result.apps.addAll(mainApps.values());
        result.categories.addAll(catMap.values());
        result.tabs.addAll(tabMap.values());
        result.nextPageUrl = nextHolder[0];
        result.appsSectionUrl = sectionHolder[0];
        result.gamesSectionUrl = sectionHolder[1];

        for (ApiClient.BannerItem bi : bannerMap.values()) {
            result.bannerItems.add(bi);
            result.bannerUrls.add(bi.imageUrl);
        }
        if (!result.bannerUrls.isEmpty()) {
            result.bannerUrl = result.bannerUrls.get(0);
        }
        android.util.Log.i("InDEXApps", "FDFE rel=" + relUrl + " apps=" + result.apps.size()
                + " cats=" + result.categories.size() + " tabs=" + result.tabs.size()
                + " banners=" + result.bannerItems.size() + " next=" + result.nextPageUrl
                + " gamesUrl=" + result.gamesSectionUrl + " appsUrl=" + result.appsSectionUrl);
        return result;
    }

    /**
     * Fetches a server sorting tab (e.g. browse?sec=apps&tab=popular -> list?sec=apps&tab=popular).
     * Tries the direct FDFE list? URL first (OldMarket / Vending tab convention), then falls back to browse?.
     */
    public static ApiClient.CatalogResult fetchTabList(Context ctx, String baseUrl, String tabUrl) throws Exception {
        if (notEmpty(tabUrl) && tabUrl.startsWith("browse?")) {
            String listUrl = "list?" + tabUrl.substring("browse?".length());
            try {
                ApiClient.CatalogResult listRes = fetchBrowseOrListInternal(ctx, baseUrl, listUrl, 1);
                if (!listRes.apps.isEmpty()) {
                    return listRes;
                }
            } catch (Exception ignored) {}
        }
        return fetchBrowseOrListInternal(ctx, baseUrl, tabUrl, 1);
    }

    private static void mergeFallbackCatalog(ApiClient.CatalogResult dst, ApiClient.CatalogResult src) {
        if (src == null) return;
        if (dst.apps.isEmpty()) dst.apps.addAll(src.apps);
        if (dst.categories.isEmpty()) dst.categories.addAll(src.categories);
        if (dst.tabs.isEmpty()) dst.tabs.addAll(src.tabs);
        if (dst.bannerItems.isEmpty()) {
            dst.bannerItems.addAll(src.bannerItems);
            dst.bannerUrls.addAll(src.bannerUrls);
            dst.bannerUrl = src.bannerUrl;
        }
        if (!notEmpty(dst.nextPageUrl)) dst.nextPageUrl = src.nextPageUrl;
        if (!notEmpty(dst.appsSectionUrl)) dst.appsSectionUrl = src.appsSectionUrl;
        if (!notEmpty(dst.gamesSectionUrl)) dst.gamesSectionUrl = src.gamesSectionUrl;
    }

    private static void fetchFallbackJsonBanners(String baseUrl, ApiClient.CatalogResult result) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(ApiClient.apiRoot(baseUrl) + "/api/catalog.json").openConnection();
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(2000);
            if (conn.getResponseCode() == 200) {
                String json = new String(readBytes(conn), "UTF-8");
                JSONObject obj = new JSONObject(json);
                JSONArray arr = obj.optJSONArray("bannerUrls");
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        String bu = arr.optString(i, "");
                        if (bu.length() > 0) {
                            String resolved = ApiClient.resolveUrl(baseUrl, bu);
                            result.bannerUrls.add(resolved);
                            result.bannerItems.add(new ApiClient.BannerItem(resolved, "", "", null));
                        }
                    }
                }
                if (result.bannerUrls.isEmpty()) {
                    String single = obj.optString("bannerUrl", "");
                    if (single.length() > 0) {
                        String resolved = ApiClient.resolveUrl(baseUrl, single);
                        result.bannerUrls.add(resolved);
                        result.bannerItems.add(new ApiClient.BannerItem(resolved, "", "", null));
                    }
                }
                if (!result.bannerUrls.isEmpty()) {
                    result.bannerUrl = result.bannerUrls.get(0);
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    public static ApiClient.SearchResult searchDetailed(Context ctx, String baseUrl, String query) throws Exception {
        String encoded = URLEncoder.encode(query, "UTF-8");
        Response.ResponseWrapper wrap = getProto(ctx, joinUrl(baseUrl, "search?c=3&q=" + encoded));
        ApiClient.SearchResult res = new ApiClient.SearchResult();
        Map<String, AppItem> unique = new LinkedHashMap<String, AppItem>();
        String[] nextHolder = new String[1];
        if (wrap != null && wrap.hasPayload() && wrap.getPayload().hasSearchResponse()) {
            Search.SearchResponse sr = wrap.getPayload().getSearchResponse();
            if (sr.hasSuggestedQuery() && notEmpty(sr.getSuggestedQuery())) {
                res.suggestedQuery = sr.getSuggestedQuery();
            }
            collectDocs(baseUrl, sr.getDocList(), unique, null, null, nextHolder, null, false);
            collectBuckets(baseUrl, sr.getBucketList(), unique, nextHolder);
        }
        res.apps.addAll(unique.values());
        res.nextPageUrl = nextHolder[0];
        return res;
    }

    public static ArrayList<AppItem> search(Context ctx, String baseUrl, String query) throws Exception {
        return searchDetailed(ctx, baseUrl, query).apps;
    }

    public static AppItem fetchDetails(Context ctx, String baseUrl, String packageName) throws Exception {
        String encoded = URLEncoder.encode(packageName, "UTF-8");
        return fetchDetailsByUrl(ctx, baseUrl, "details?doc=" + encoded);
    }

    public static AppItem fetchDetailsByUrl(Context ctx, String baseUrl, String relUrl) throws Exception {
        Response.ResponseWrapper wrap = getProto(ctx, joinUrl(baseUrl, relUrl));
        if (wrap != null && wrap.hasPayload() && wrap.getPayload().hasDetailsResponse()) {
            Details.DetailsResponse dr = wrap.getPayload().getDetailsResponse();
            if (dr.hasDocV2() && dr.getDocV2() != null) {
                return mapDocV2(baseUrl, dr.getDocV2());
            }
            if (dr.hasDocV1() && dr.getDocV1() != null) {
                return mapDocV1(baseUrl, dr.getDocV1());
            }
        }
        return null;
    }

    public static DeliveryInfo acquireDelivery(Context ctx, String baseUrl, String packageName) throws Exception {
        return acquireDelivery(ctx, baseUrl, packageName, 0);
    }

    public static DeliveryInfo acquireDelivery(Context ctx, String baseUrl, String packageName, int versionCode) throws Exception {
        String encodedPkg = URLEncoder.encode(packageName, "UTF-8");
        String form = "doc=" + encodedPkg + "&ot=1" + (versionCode > 0 ? ("&vc=" + versionCode) : "");

        AndroidAppDelivery.AndroidAppDeliveryData data = null;
        String serverError = null;

        // 1. Try POST /purchase (standard Vending 3.4.7 free/paid acquisition)
        try {
            Response.ResponseWrapper wrap = postFormProto(ctx, joinUrl(baseUrl, "purchase"), form);
            if (wrap != null && wrap.hasPayload()) {
                Response.Payload p = wrap.getPayload();
                if (p.hasBuyResponse()) {
                    Buy.BuyResponse br = p.getBuyResponse();
                    if (br.getPurchaseStatusResponse() != null) {
                        data = br.getPurchaseStatusResponse().getAppDeliveryData();
                        if (data == null && notEmpty(br.getPurchaseStatusResponse().getStatusMsg())) {
                            serverError = br.getPurchaseStatusResponse().getStatusMsg();
                        }
                    }
                    if (data == null && br.getPurchaseResponse() != null
                            && notEmpty(br.getPurchaseResponse().getLocalizedErrorMessage())) {
                        serverError = br.getPurchaseResponse().getLocalizedErrorMessage();
                    }
                    if (data == null && notEmpty(br.getPurchaseStatusUrl())) {
                        try {
                            Response.ResponseWrapper psWrap = getProto(ctx, joinUrl(baseUrl, br.getPurchaseStatusUrl()));
                            if (psWrap != null && psWrap.hasPayload() && psWrap.getPayload().hasPurchaseStatusResponse()) {
                                data = psWrap.getPayload().getPurchaseStatusResponse().getAppDeliveryData();
                            }
                        } catch (Exception ignored) {}
                    }
                } else if (p.hasPurchaseStatusResponse()) {
                    data = p.getPurchaseStatusResponse().getAppDeliveryData();
                    if (data == null && notEmpty(p.getPurchaseStatusResponse().getStatusMsg())) {
                        serverError = p.getPurchaseStatusResponse().getStatusMsg();
                    }
                } else if (p.hasDeliveryResponse()) {
                    data = p.getDeliveryResponse().getAppDeliveryData();
                }
            }
        } catch (Exception purchaseEx) {
            serverError = purchaseEx.getMessage();
        }

        // 2. Fallback: GET /delivery?doc=...&ot=1&vc=...
        if (data == null) {
            try {
                Response.ResponseWrapper wrap = getProto(ctx, joinUrl(baseUrl, "delivery?" + form));
                if (wrap != null && wrap.hasPayload() && wrap.getPayload().hasDeliveryResponse()) {
                    data = wrap.getPayload().getDeliveryResponse().getAppDeliveryData();
                }
            } catch (Exception ignored) {}
        }

        // 3. Fallback: POST /delivery
        if (data == null) {
            try {
                Response.ResponseWrapper wrap = postFormProto(ctx, joinUrl(baseUrl, "delivery"), form);
                if (wrap != null && wrap.hasPayload() && wrap.getPayload().hasDeliveryResponse()) {
                    data = wrap.getPayload().getDeliveryResponse().getAppDeliveryData();
                }
            } catch (Exception ignored) {}
        }

        if (data == null) {
            if (notEmpty(serverError)) {
                throw new Exception(serverError);
            }
            throw new Exception(ctx != null
                    ? Strings.t(ctx, "Сервер не выдал ссылку для скачивания APK", "No delivery data returned by server")
                    : "No delivery data returned by server");
        }

        DeliveryInfo info = new DeliveryInfo();
        info.downloadUrl = ApiClient.resolveUrl(baseUrl, data.getDownloadUrl());
        info.downloadSize = data.getDownloadSize();
        info.signature = data.getSignature();
        List<AndroidAppDelivery.HttpCookie> cookies = data.getDownloadAuthCookieList();
        if (cookies != null && !cookies.isEmpty()) {
            StringBuilder cb = new StringBuilder();
            for (AndroidAppDelivery.HttpCookie c : cookies) {
                if (cb.length() > 0) cb.append("; ");
                cb.append(c.getName()).append("=").append(c.getValue());
            }
            info.cookieHeader = cb.toString();
        }
        if (!notEmpty(info.downloadUrl)) {
            throw new Exception(ctx != null
                    ? Strings.t(ctx, "Пустая ссылка загрузки APK", "Empty download URL from server")
                    : "Empty download URL from server");
        }
        return info;
    }

    public static ArrayList<ReviewItem> fetchReviews(Context ctx, String baseUrl, String packageName) throws Exception {
        return fetchReviewsByUrl(ctx, baseUrl, null, packageName);
    }

    public static ArrayList<ReviewItem> fetchReviewsByUrl(
            Context ctx, String baseUrl, String reviewsUrl, String packageName) throws Exception {
        String rel = notEmpty(reviewsUrl)
                ? reviewsUrl
                : ("rev?doc=" + URLEncoder.encode(packageName, "UTF-8"));
        Response.ResponseWrapper wrap = getProto(ctx, joinUrl(baseUrl, rel));
        return parseReviewList(wrap);
    }

    public static ArrayList<ReviewItem> submitReview(Context ctx, String baseUrl, String packageName,
                                                     String title, String content, int rating) throws Exception {
        String author = (ctx != null && Prefs.getAccountName(ctx).length() > 0)
                ? Prefs.getAccountName(ctx) : "";
        String body = "doc=" + URLEncoder.encode(packageName, "UTF-8")
                + "&title=" + URLEncoder.encode(title != null ? title : "", "UTF-8")
                + "&content=" + URLEncoder.encode(content != null ? content : "", "UTF-8")
                + "&rating=" + rating
                + (author.length() > 0 ? ("&author=" + URLEncoder.encode(author, "UTF-8")) : "");
        try {
            Response.ResponseWrapper wrap = postFormProto(ctx, joinUrl(baseUrl, "addReview"), body);
            return parseReviewList(wrap);
        } catch (Exception fdfeErr) {
            if (ApiClient.submitJsonReview(ctx, baseUrl, packageName, title, content, rating)) {
                return fetchReviews(ctx, baseUrl, packageName);
            }
            throw fdfeErr;
        }
    }

    private static ArrayList<ReviewItem> parseReviewList(Response.ResponseWrapper wrap) {
        ArrayList<ReviewItem> out = new ArrayList<ReviewItem>();
        if (wrap != null && wrap.hasPayload() && wrap.getPayload().hasReviewResponse()) {
            ReviewResponse rr = wrap.getPayload().getReviewResponse();
            if (rr.getGetResponse() != null && rr.getGetResponse().getReviewList() != null) {
                for (Rev.Review r : rr.getGetResponse().getReviewList()) {
                    ReviewItem ri = new ReviewItem();
                    ri.author = notEmpty(r.getAuthorName()) ? r.getAuthorName() : "User";
                    ri.rating = r.getStarRating();
                    ri.title = r.getTitle() != null ? r.getTitle() : "";
                    ri.comment = r.getComment() != null ? r.getComment() : "";
                    ri.version = r.getDocumentVersion() != null ? r.getDocumentVersion() : "";
                    ri.timestamp = r.getTimestampMsec();
                    out.add(ri);
                }
            }
        }
        return out;
    }

    public static ApiClient.TestResult testConnection(Context ctx, String baseUrl) {
        ApiClient.TestResult tr = new ApiClient.TestResult();
        long start = System.currentTimeMillis();
        try {
            ApiClient.CatalogResult cat = fetchCatalog(ctx, baseUrl);
            tr.ok = true;
            tr.appCount = cat.apps.size();
            tr.categoryCount = cat.categories.size();
            tr.tabCount = cat.tabs.size();
        } catch (Exception e) {
            tr.ok = false;
            tr.error = describeError(ctx, e);
        }
        tr.elapsedMs = System.currentTimeMillis() - start;
        return tr;
    }

    public static void flagContent(Context ctx, String baseUrl, String packageName, String reason) throws Exception {
        String body = "doc=" + URLEncoder.encode(packageName, "UTF-8")
                + "&cfl=1&msg=" + URLEncoder.encode(reason != null ? reason : "", "UTF-8");
        postFormProto(ctx, joinUrl(baseUrl, "flagContent"), body);
    }

    private static void collectFromSingleUrl(Context ctx, String baseUrl, String relUrl,
                                             Map<String, AppItem> out,
                                             Map<String, ApiClient.ServerTab> tabs,
                                             Map<String, ApiClient.BannerItem> banners,
                                             String[] nextHolder,
                                             String[] sectionHolder,
                                             boolean isPromo) throws Exception {
        Response.ResponseWrapper wrap = getProto(ctx, joinUrl(baseUrl, relUrl));
        if (wrap != null && wrap.hasPayload()) {
            Response.Payload p = wrap.getPayload();
            if (p.hasListResponse()) {
                collectListResponse(baseUrl, p.getListResponse(), out, tabs, banners, nextHolder, sectionHolder, isPromo);
            } else if (p.hasBrowseResponse()) {
                Browse.BrowseResponse br = p.getBrowseResponse();
                if (notEmpty(br.getContentsUrl())) {
                    Response.ResponseWrapper w2 = getProto(ctx, joinUrl(baseUrl, br.getContentsUrl()));
                    if (w2 != null && w2.hasPayload() && w2.getPayload().hasListResponse()) {
                        collectListResponse(baseUrl, w2.getPayload().getListResponse(), out, tabs, banners, nextHolder, sectionHolder, isPromo);
                    }
                }
            }
        }
    }

    private static void collectListResponse(String baseUrl,
                                            DocList.ListResponse lr,
                                            Map<String, AppItem> out,
                                            Map<String, ApiClient.ServerTab> tabs,
                                            Map<String, ApiClient.BannerItem> banners,
                                            String[] nextHolder,
                                            String[] sectionHolder,
                                            boolean isPromo) {
        if (lr == null) return;
        collectDocs(baseUrl, lr.getDocList(), out, tabs, banners, nextHolder, sectionHolder, isPromo);
        collectBuckets(baseUrl, lr.getBucketList(), out, nextHolder);
    }

    private static void collectBuckets(String baseUrl,
                                       List<DocList.Bucket> buckets,
                                       Map<String, AppItem> out,
                                       String[] nextHolder) {
        if (buckets == null) return;
        for (DocList.Bucket b : buckets) {
            if (b == null) continue;
            if (nextHolder != null && !notEmpty(nextHolder[0]) && notEmpty(b.getNextPageUrl())) {
                nextHolder[0] = b.getNextPageUrl();
            }
            if (b.getDocumentList() != null) {
                for (DocumentV1.DocV1 dv1 : b.getDocumentList()) {
                    AppItem item = mapDocV1(baseUrl, dv1);
                    if (item != null && notEmpty(item.packageName) && !out.containsKey(item.packageName)) {
                        out.put(item.packageName, item);
                    }
                }
            }
        }
    }

    private static void collectDocs(String baseUrl,
                                    List<DocumentV2.DocV2> docs,
                                    Map<String, AppItem> out,
                                    Map<String, ApiClient.ServerTab> tabs,
                                    Map<String, ApiClient.BannerItem> banners,
                                    String[] nextHolder,
                                    String[] sectionHolder,
                                    boolean isPromo) {
        if (docs == null) return;
        for (DocumentV2.DocV2 d : docs) {
            if (d == null) continue;
            boolean hasAppDetails = d.getDetails() != null && d.getDetails().getAppDetails() != null;
            Containers.ContainerMetadata cm = d.getContainerMetadata();

            if (cm != null) {
                if (nextHolder != null && !notEmpty(nextHolder[0]) && notEmpty(cm.getNextPageUrl())) {
                    nextHolder[0] = cm.getNextPageUrl();
                }
                String bUrl = cm.getBrowseUrl();
                if (notEmpty(bUrl)) {
                    String lowUrl = bUrl.toLowerCase(Locale.US);
                    String lowId = d.getDocid() != null ? d.getDocid().toLowerCase(Locale.US) : "";
                    String lowTitle = d.getTitle() != null ? d.getTitle().toLowerCase(Locale.US) : "";
                    if (sectionHolder != null) {
                        if (!notEmpty(sectionHolder[1]) && (lowUrl.contains("cat=games") || lowUrl.contains("sec=games") || lowId.contains("games"))) {
                            sectionHolder[1] = bUrl;
                        } else if (!notEmpty(sectionHolder[0]) && (lowUrl.contains("cat=apps") || lowUrl.contains("sec=apps") || lowUrl.contains("cat=application"))) {
                            sectionHolder[0] = bUrl;
                        }
                    }
                    // Detect FDFE tab / chart containers (non-promo container stub with browseUrl & 0 inline children)
                    if (!isPromo && !hasAppDetails && d.getChildCount() == 0 && tabs != null && notEmpty(d.getTitle())) {
                        if (!tabs.containsKey(bUrl)) {
                            tabs.put(bUrl, new ApiClient.ServerTab(d.getDocid(), d.getTitle(), bUrl));
                        }
                    }
                }
            }

            if (hasAppDetails) {
                AppItem item = mapDocV2(baseUrl, d);
                if (banners != null && notEmpty(item.featureGraphicUrl) && !banners.containsKey(item.featureGraphicUrl)) {
                    banners.put(item.featureGraphicUrl, new ApiClient.BannerItem(item.featureGraphicUrl, item.name, "", item));
                }
                if (notEmpty(item.packageName) && !out.containsKey(item.packageName)) {
                    out.put(item.packageName, item);
                }
            } else if (banners != null && d.getImageList() != null) {
                String targetBrowse = cm != null ? cm.getBrowseUrl() : "";
                for (Doc.Image img : d.getImageList()) {
                    if (img.getImageType() == 2 && notEmpty(img.getImageUrl())) {
                        String resolved = ApiClient.resolveUrl(baseUrl, img.getImageUrl());
                        if (!banners.containsKey(resolved)) {
                            banners.put(resolved, new ApiClient.BannerItem(resolved, d.getTitle(), targetBrowse, null));
                        }
                    }
                }
            }

            if (d.getChildCount() > 0) {
                collectDocs(baseUrl, d.getChildList(), out, tabs, banners, nextHolder, sectionHolder, isPromo);
            }
        }
    }

    private static AppItem mapDocV2(String baseUrl, DocumentV2.DocV2 d) {
        AppItem item = new AppItem();
        item.id = notEmpty(d.getDocid()) ? d.getDocid() : d.getBackendDocid();
        item.name = notEmpty(d.getTitle()) ? d.getTitle() : "Unknown";
        item.developer = d.getCreator() != null ? d.getCreator() : "";
        item.detailsUrl = d.getDetailsUrl() != null ? d.getDetailsUrl() : "";
        item.shareUrl = d.getShareUrl() != null ? d.getShareUrl() : "";
        item.reviewsUrl = d.getReviewsUrl() != null ? d.getReviewsUrl() : "";
        item.minSdk = 9;
        item.abi = "universal";

        if (d.getAggregateRating() != null) {
            Rating.AggregateRating ar = d.getAggregateRating();
            item.starRating = ar.getStarRating();
            item.ratingsCount = ar.getRatingsCount();
        }
        if (d.getOfferList() != null && !d.getOfferList().isEmpty()) {
            Common.Offer of = d.getOfferList().get(0);
            if (of != null && notEmpty(of.getFormattedAmount())) {
                item.priceLabel = of.getFormattedAmount();
            }
        }

        if (d.getAnnotations() != null) {
            DocAnnotations.Annotations ann = d.getAnnotations();
            if (ann.hasSectionRelated() && ann.getSectionRelated() != null) {
                DocAnnotations.SectionMetadata sm = ann.getSectionRelated();
                if (notEmpty(sm.getListUrl())) {
                    item.relatedTitle = sm.getHeader();
                    item.relatedListUrl = sm.getListUrl();
                } else if (notEmpty(sm.getBrowseUrl())) {
                    item.relatedTitle = sm.getHeader();
                    item.relatedListUrl = sm.getBrowseUrl();
                }
            }
            if (ann.hasSectionMoreBy() && ann.getSectionMoreBy() != null) {
                DocAnnotations.SectionMetadata sm = ann.getSectionMoreBy();
                if (notEmpty(sm.getListUrl())) {
                    item.moreByTitle = sm.getHeader();
                    item.moreByListUrl = sm.getListUrl();
                } else if (notEmpty(sm.getBrowseUrl())) {
                    item.moreByTitle = sm.getHeader();
                    item.moreByListUrl = sm.getBrowseUrl();
                }
            }
        }

        String descHtml = d.getDescriptionHtml();
        String plainDesc = notEmpty(descHtml) ? Html.fromHtml(descHtml).toString().trim() : "";
        item.descEn = plainDesc;
        item.descRu = plainDesc;
        item.summaryEn = plainDesc.length() > 90 ? plainDesc.substring(0, 90) + "..." : plainDesc;
        item.summaryRu = item.summaryEn;

        if (d.getDetails() != null && d.getDetails().getAppDetails() != null) {
            applyAppDetails(item, d.getDetails().getAppDetails());
        } else {
            item.packageName = item.id;
            item.category = "Apps";
        }

        if (d.getImageList() != null) {
            for (Doc.Image img : d.getImageList()) {
                if (!notEmpty(img.getImageUrl())) continue;
                String resolved = ApiClient.resolveUrl(baseUrl, img.getImageUrl());
                int type = img.getImageType();
                if ((type == 4 || type == 0) && !notEmpty(item.iconUrl)) {
                    item.iconUrl = resolved;
                } else if (type == 1) {
                    item.screenshots.add(resolved);
                } else if (type == 2 && !notEmpty(item.featureGraphicUrl)) {
                    item.featureGraphicUrl = resolved;
                }
            }
        }
        return item;
    }

    private static AppItem mapDocV1(String baseUrl, DocumentV1.DocV1 dv1) {
        if (dv1 == null) return null;
        AppItem item = new AppItem();
        item.id = dv1.getDocid();
        item.name = notEmpty(dv1.getTitle()) ? dv1.getTitle() : (dv1.getFinskyDoc() != null ? dv1.getFinskyDoc().getTitle() : "Unknown");
        item.developer = dv1.getCreator() != null ? dv1.getCreator() : "";
        item.detailsUrl = dv1.getDetailsUrl() != null ? dv1.getDetailsUrl() : "";
        item.shareUrl = dv1.getShareUrl() != null ? dv1.getShareUrl() : "";
        item.reviewsUrl = dv1.getReviewsUrl() != null ? dv1.getReviewsUrl() : "";
        item.relatedTitle = dv1.getRelatedHeader();
        item.relatedListUrl = notEmpty(dv1.getRelatedListUrl()) ? dv1.getRelatedListUrl() : dv1.getRelatedBrowseUrl();
        item.moreByTitle = dv1.getMoreByHeader();
        item.moreByListUrl = notEmpty(dv1.getMoreByListUrl()) ? dv1.getMoreByListUrl() : dv1.getMoreByBrowseUrl();
        item.minSdk = 9;
        item.abi = "universal";

        String descHtml = dv1.getDescriptionHtml();
        String plainDesc = notEmpty(descHtml) ? Html.fromHtml(descHtml).toString().trim() : "";
        item.descEn = plainDesc;
        item.descRu = plainDesc;
        item.summaryEn = plainDesc.length() > 90 ? plainDesc.substring(0, 90) + "..." : plainDesc;
        item.summaryRu = item.summaryEn;

        if (dv1.getDetails() != null && dv1.getDetails().getAppDetails() != null) {
            applyAppDetails(item, dv1.getDetails().getAppDetails());
        } else {
            item.packageName = item.id;
            item.category = "Apps";
        }

        if (dv1.getFinskyDoc() != null) {
            Doc.Document fd = dv1.getFinskyDoc();
            if (fd.getAggregateRating() != null) {
                item.starRating = fd.getAggregateRating().getStarRating();
                item.ratingsCount = fd.getAggregateRating().getRatingsCount();
            }
            if (fd.getOfferList() != null && !fd.getOfferList().isEmpty()) {
                Common.Offer of = fd.getOfferList().get(0);
                if (of != null && notEmpty(of.getFormattedAmount())) {
                    item.priceLabel = of.getFormattedAmount();
                }
            } else if (fd.getPriceDeprecated() != null && notEmpty(fd.getPriceDeprecated().getFormattedAmount())) {
                item.priceLabel = fd.getPriceDeprecated().getFormattedAmount();
            }
            if (fd.getImageList() != null) {
                for (Doc.Image img : fd.getImageList()) {
                    if (!notEmpty(img.getImageUrl())) continue;
                    String resolved = ApiClient.resolveUrl(baseUrl, img.getImageUrl());
                    int type = img.getImageType();
                    if ((type == 4 || type == 0) && !notEmpty(item.iconUrl)) {
                        item.iconUrl = resolved;
                    } else if (type == 1) {
                        item.screenshots.add(resolved);
                    } else if (type == 2 && !notEmpty(item.featureGraphicUrl)) {
                        item.featureGraphicUrl = resolved;
                    }
                }
            }
        }
        return item;
    }

    private static void applyAppDetails(AppItem item, DocDetails.AppDetails ad) {
        item.packageName = notEmpty(ad.getPackageName()) ? ad.getPackageName() : item.id;
        if (!notEmpty(item.id)) item.id = item.packageName;
        item.versionName = notEmpty(ad.getVersionString())
                ? ad.getVersionString() : String.valueOf(ad.getVersionCode());
        item.versionCode = ad.getVersionCode();
        item.sizeBytes = ad.getInstallationSize();
        item.contentRating = ad.getContentRating();
        if (notEmpty(ad.getDeveloperName())) {
            item.developer = ad.getDeveloperName();
        }
        if (notEmpty(ad.getDeveloperEmail())) {
            item.developerEmail = ad.getDeveloperEmail();
        }
        if (notEmpty(ad.getDeveloperWebsite())) {
            item.developerWebsite = ad.getDeveloperWebsite();
        }
        item.numDownloads = ad.getNumDownloads() != null ? ad.getNumDownloads() : "";
        if (notEmpty(ad.getRecentChangesHtml())) {
            item.recentChanges = Html.fromHtml(ad.getRecentChangesHtml()).toString().trim();
        }
        if (notEmpty(ad.getUploadDate())) {
            item.updatedAt = ad.getUploadDate();
        }
        List<String> perms = ad.getPermissionList();
        if (perms != null && !perms.isEmpty()) {
            item.permissions.addAll(perms);
        }
        List<String> cats = ad.getAppCategoryList();
        if (cats != null && !cats.isEmpty()) {
            String c = cats.get(0);
            item.rawCategory = c;
            String up = c != null ? c.toUpperCase(Locale.US) : "";
            item.category = isGameCategory(up) ? "Games" : "Apps";
        } else {
            item.category = "Apps";
        }
    }

    private static boolean isGameCategory(String up) {
        if (up == null || up.length() == 0) return false;
        return up.contains("GAME") || up.contains("ИГР")
                || up.equals("SIMULATORS") || up.equals("ARCADE") || up.equals("ACTION")
                || up.equals("ADVENTURE") || up.equals("RACING") || up.equals("PUZZLE")
                || up.equals("STRATEGY") || up.equals("CASUAL") || up.equals("SPORTS")
                || up.equals("RPG") || up.equals("SHOOTER") || up.equals("PLATFORMER")
                || up.equals("SANDBOX") || up.equals("CARD") || up.equals("BOARD")
                || up.equals("HORROR") || up.equals("FIGHTING") || up.equals("SURVIVAL")
                || up.equals("QUEST") || up.equals("TRIVIA") || up.equals("WORD")
                || up.equals("MUSIC_GAMES") || up.equals("FAMILY") || up.equals("ROLE_PLAYING");
    }

    public static String finskyUserAgent() {
        return String.format(Locale.US, "Android-Finsky/3.4.7 (api=3,versionCode=8010007,sdk=%d)", Build.VERSION.SDK_INT);
    }

    public static String effectiveUserAgent(Context ctx) {
        String mode = ctx != null ? Prefs.getUserAgentMode(ctx) : "index";
        if ("finsky".equals(mode)) {
            return finskyUserAgent();
        }
        if ("dalvik".equals(mode)) {
            return "Dalvik/1.6.0 (Linux; U; Android " + Build.VERSION.RELEASE + "; " + Build.MODEL + ")";
        }
        return "InDEX-Apps/26.0.1 (Android " + Build.VERSION.RELEASE + ")";
    }

    private static Response.ResponseWrapper getProto(Context ctx, String urlStr) throws Exception {
        int maxAttempts = ctx != null ? Prefs.getNetworkRetries(ctx) : 2;
        Exception lastEx = null;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            HttpURLConnection conn = null;
            try {
                int t = ctx != null ? Prefs.getNetworkTimeoutMs(ctx) : 8000;
                conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(t);
                conn.setReadTimeout(t + 6000);
                conn.setRequestMethod("GET");
                applyHeaders(ctx, conn);
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    throw new Exception("HTTP " + code);
                }
                return parseWrapper(readBytes(conn));
            } catch (java.io.IOException e) {
                lastEx = e;
                if (attempt + 1 < maxAttempts) continue;
                throw e;
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
        throw lastEx != null ? lastEx : new java.io.IOException("GET failed");
    }

    private static Response.ResponseWrapper postFormProto(Context ctx, String urlStr, String formBody) throws Exception {
        int maxAttempts = ctx != null ? Prefs.getNetworkRetries(ctx) : 2;
        Exception lastEx = null;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            HttpURLConnection conn = null;
            try {
                int t = ctx != null ? Prefs.getNetworkTimeoutMs(ctx) : 8000;
                conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(t);
                conn.setReadTimeout(t + 6000);
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                applyHeaders(ctx, conn);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
                byte[] bytes = formBody.getBytes("UTF-8");
                conn.setFixedLengthStreamingMode(bytes.length);
                OutputStream os = null;
                try {
                    os = conn.getOutputStream();
                    os.write(bytes);
                    os.flush();
                } finally {
                    if (os != null) try { os.close(); } catch (Exception ignored) {}
                }
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    throw new Exception("HTTP " + code);
                }
                return parseWrapper(readBytes(conn));
            } catch (java.io.IOException e) {
                lastEx = e;
                if (attempt + 1 < maxAttempts) continue;
                throw e;
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
        throw lastEx != null ? lastEx : new java.io.IOException("POST failed");
    }

    private static void applyHeaders(Context ctx, HttpURLConnection conn) {
        if (Build.VERSION.SDK_INT < 19) {
            conn.setRequestProperty("Connection", "close");
        }
        conn.setRequestProperty("User-Agent", effectiveUserAgent(ctx));
        conn.setRequestProperty("Accept-Encoding", "gzip");
        conn.setRequestProperty("X-DFE-Client-Id", "am-android-google");
        conn.setRequestProperty("X-DFE-Filter-Level", "0");

        if (ctx != null && Strings.isRu(ctx)) {
            conn.setRequestProperty("Accept-Language", "ru-RU");
        } else {
            Locale loc = Locale.getDefault();
            String lang = loc.getLanguage();
            String country = loc.getCountry();
            conn.setRequestProperty("Accept-Language", notEmpty(country) ? (lang + "-" + country) : lang);
        }

        String androidId = "387a6b249f001122";
        String swDp = "360";
        if (ctx != null) {
            try {
                String s = Settings.Secure.getString(ctx.getContentResolver(), Settings.Secure.ANDROID_ID);
                if (notEmpty(s)) androidId = s;
            } catch (Exception ignored) {}
            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            int minDp = Math.min((int) (dm.widthPixels / dm.density), (int) (dm.heightPixels / dm.density));
            swDp = String.valueOf(minDp);
        }
        conn.setRequestProperty("X-DFE-Device-Id", androidId);
        conn.setRequestProperty("X-DFE-Public-Android-Id", androidId);
        conn.setRequestProperty("X-DFE-SmallestScreenWidthDp", swDp);
        if (ctx != null && Prefs.isLoggedIn(ctx)) {
            String tok = Prefs.getAccountToken(ctx);
            if (notEmpty(tok)) {
                conn.setRequestProperty("Authorization", "Bearer " + tok);
                conn.setRequestProperty("X-Auth-Token", tok);
                conn.setRequestProperty("X-Account-Token", tok);
            }
        }
    }

    private static byte[] readBytes(HttpURLConnection conn) throws Exception {
        InputStream is = null;
        try {
            is = conn.getInputStream();
            String enc = conn.getContentEncoding();
            if (enc != null && enc.toLowerCase(Locale.US).contains("gzip")) {
                is = new GZIPInputStream(is);
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        } finally {
            if (is != null) try { is.close(); } catch (Exception ignored) {}
        }
    }

    private static Response.ResponseWrapper parseWrapper(byte[] data) throws Exception {
        if (data == null || data.length == 0) return null;
        if (data.length >= 2 && (data[0] & 0xFF) == 0x1F && (data[1] & 0xFF) == 0x8B) {
            GZIPInputStream gis = null;
            try {
                gis = new GZIPInputStream(new ByteArrayInputStream(data));
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = gis.read(buf)) != -1) {
                    baos.write(buf, 0, n);
                }
                data = baos.toByteArray();
            } finally {
                if (gis != null) try { gis.close(); } catch (Exception ignored) {}
            }
        }
        return Response.ResponseWrapper.parseFrom(data);
    }

    private static String joinUrl(String base, String rel) {
        if (base == null) base = Prefs.DEFAULT_SERVER_URL;
        if (rel == null) return base;
        if (rel.startsWith("http://") || rel.startsWith("https://")) return rel;
        while (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        while (rel.startsWith("/")) rel = rel.substring(1);
        return base + "/" + rel;
    }

    private static boolean notEmpty(String s) {
        return s != null && s.trim().length() > 0;
    }
}
