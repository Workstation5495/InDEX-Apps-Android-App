package com.indexapps.store;

import android.content.Context;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * Application metadata model returned by FDFE / OldMarket server.
 */
public class AppItem implements Serializable {
    private static final long serialVersionUID = 2L;

    public String id;
    public String packageName;
    public String name;
    public String developer;
    public String developerEmail;
    public String developerWebsite;
    public String category;
    public String rawCategory;
    public String versionName;
    public int versionCode;
    public int minSdk;
    public int contentRating;
    public String abi;
    public long sizeBytes;
    public String sha256;
    public String iconUrl;
    public String apkUrl;
    public String summaryRu;
    public String summaryEn;
    public String descRu;
    public String descEn;
    public String updatedAt;
    public String numDownloads;
    public String recentChanges;
    public float starRating;
    public long ratingsCount;
    public String priceLabel;
    public String detailsUrl;
    public String shareUrl;
    public String reviewsUrl;
    public String featureGraphicUrl;
    public String relatedTitle;
    public String relatedListUrl;
    public String moreByTitle;
    public String moreByListUrl;
    public ArrayList<String> screenshots = new ArrayList<String>();
    public ArrayList<String> permissions = new ArrayList<String>();

    public String getSummary(Context ctx) {
        if (Strings.isRu(ctx)) {
            return notEmpty(summaryRu) ? summaryRu : (notEmpty(summaryEn) ? summaryEn : "");
        }
        return notEmpty(summaryEn) ? summaryEn : (notEmpty(summaryRu) ? summaryRu : "");
    }

    public String getDescription(Context ctx) {
        if (Strings.isRu(ctx)) {
            return notEmpty(descRu) ? descRu : (notEmpty(descEn) ? descEn : getSummary(ctx));
        }
        return notEmpty(descEn) ? descEn : (notEmpty(descRu) ? descRu : getSummary(ctx));
    }

    public String formatSize() {
        if (sizeBytes <= 0) return "?";
        if (sizeBytes < 1024) return sizeBytes + " B";
        if (sizeBytes < 1024 * 1024) return (sizeBytes / 1024) + " KB";
        long tenths = (sizeBytes * 10) / (1024 * 1024);
        return (tenths / 10) + "." + (tenths % 10) + " MB";
    }

    public static String sdkToAndroidVersion(int sdk) {
        switch (sdk) {
            case 7: return "2.1";
            case 8: return "2.2";
            case 9: return "2.3";
            case 10: return "2.3.3";
            case 11: return "3.0";
            case 14: return "4.0";
            case 15: return "4.0.3";
            case 16: return "4.1";
            case 17: return "4.2";
            case 18: return "4.3";
            case 19: return "4.4";
            default: return "API " + sdk;
        }
    }

    private static boolean notEmpty(String s) {
        return s != null && s.trim().length() > 0;
    }
}
