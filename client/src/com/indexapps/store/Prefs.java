package com.indexapps.store;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.File;

/**
 * Persistent preferences for InDEX Apps v26.0.0.
 */
public final class Prefs {
    private static final String NAME = "index_apps_prefs";

    public static final String DESIGN_ORIG_DARK = "orig_dark";
    public static final String DESIGN_ORIG_LIGHT = "orig_light";
    public static final String DESIGN_CLASSIC_DARK = "classic_dark";
    public static final String DESIGN_CLASSIC_LIGHT = "classic_light";
    public static final String DESIGN_HOLO_DARK = "holo_dark";
    public static final String DESIGN_HOLO_LIGHT = "holo_light";

    private Prefs() {}

    private static SharedPreferences sp(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static boolean isInitialized(Context ctx) {
        return sp(ctx).getBoolean("initialized", false);
    }

    public static void setInitialized(Context ctx, boolean init) {
        sp(ctx).edit().putBoolean("initialized", init).commit();
    }

    // General
    public static String getLanguage(Context ctx) {
        return sp(ctx).getString("language", "en");
    }

    public static void setLanguage(Context ctx, String lang) {
        sp(ctx).edit().putString("language", lang).commit();
    }

    public static String getDesignMode(Context ctx) {
        String val = sp(ctx).getString("design_mode", DESIGN_ORIG_DARK);
        if (DESIGN_ORIG_LIGHT.equals(val) || DESIGN_HOLO_LIGHT.equals(val) || DESIGN_CLASSIC_LIGHT.equals(val)) {
            return DESIGN_ORIG_LIGHT;
        }
        return DESIGN_ORIG_DARK;
    }

    public static void setDesignMode(Context ctx, String mode) {
        sp(ctx).edit().putString("design_mode", mode).commit();
    }

    public static String getOrientation(Context ctx) {
        return sp(ctx).getString("screen_orientation", "sensor");
    }

    public static int getDefaultCategory(Context ctx) {
        try {
            return Integer.parseInt(sp(ctx).getString("default_category", "0"));
        } catch (Exception e) {
            return 0;
        }
    }

    public static int getDefaultSort(Context ctx) {
        try {
            return Integer.parseInt(sp(ctx).getString("default_sort", "0"));
        } catch (Exception e) {
            return 0;
        }
    }

    public static boolean isConfirmExit(Context ctx) {
        return sp(ctx).getBoolean("confirm_exit", false);
    }

    // Banner & Header
    public static String getCustomTitle(Context ctx) {
        return sp(ctx).getString("custom_title", "InDEX Apps");
    }

    public static void setCustomTitle(Context ctx, String title) {
        String clean = (title == null || title.trim().length() == 0) ? "InDEX Apps" : title.trim();
        sp(ctx).edit().putString("custom_title", clean).commit();
    }

    public static boolean isShowBanner(Context ctx) {
        return sp(ctx).getBoolean("show_banner", true);
    }

    public static void setShowBanner(Context ctx, boolean show) {
        sp(ctx).edit().putBoolean("show_banner", show).commit();
    }

    public static int getBannerHeightDp(Context ctx) {
        try {
            return Integer.parseInt(sp(ctx).getString("banner_height", "0"));
        } catch (Exception e) {
            return 0;
        }
    }

    public static String getBannerScale(Context ctx) {
        return sp(ctx).getString("banner_scale", "center_crop");
    }

    public static boolean isBannerBorder(Context ctx) {
        return sp(ctx).getBoolean("banner_border", true);
    }

    public static File getCustomBannerFile(Context ctx) {
        return new File(ctx.getApplicationContext().getFilesDir(), "custom_banner.png");
    }

    public static File getCustomIconFile(Context ctx) {
        return new File(ctx.getApplicationContext().getFilesDir(), "custom_icon.png");
    }

    // Catalog & List
    public static boolean isHideIncompatible(Context ctx) {
        return sp(ctx).getBoolean("hide_incompatible", true);
    }

    public static boolean isShowMetaInList(Context ctx) {
        return sp(ctx).getBoolean("show_meta_in_list", true);
    }

    public static boolean isShowDevInList(Context ctx) {
        return sp(ctx).getBoolean("show_dev_in_list", true);
    }

    public static int getListIconSizeDp(Context ctx) {
        try {
            return Integer.parseInt(sp(ctx).getString("list_icon_size", "48"));
        } catch (Exception e) {
            return 48;
        }
    }

    public static boolean isCompactRows(Context ctx) {
        return sp(ctx).getBoolean("compact_rows", false);
    }

    public static boolean isAutoRefreshResume(Context ctx) {
        return sp(ctx).getBoolean("auto_refresh_resume", false);
    }

    public static boolean isEnableImageCache(Context ctx) {
        return sp(ctx).getBoolean("enable_image_cache", true);
    }

    // Server & Network
    public static String getServerUrl(Context ctx) {
        return sp(ctx).getString("server_url", "http://api.oldmarket.xyz:5000/fdfe");
    }

    public static void setServerUrl(Context ctx, String url) {
        String clean = url == null ? "" : url.trim();
        while (clean.endsWith("/")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        sp(ctx).edit().putString("server_url", clean).commit();
    }

    public static int getNetworkTimeoutMs(Context ctx) {
        try {
            return Integer.parseInt(sp(ctx).getString("network_timeout", "8000"));
        } catch (Exception e) {
            return 8000;
        }
    }

    public static String getUserAgentMode(Context ctx) {
        return sp(ctx).getString("user_agent_mode", "index");
    }

    public static boolean isVerifySha256(Context ctx) {
        return sp(ctx).getBoolean("verify_sha256", true);
    }

    // Downloads & Storage
    public static boolean isWifiOnly(Context ctx) {
        return sp(ctx).getBoolean("wifi_only", false);
    }

    public static boolean isAutoInstall(Context ctx) {
        return sp(ctx).getBoolean("auto_install", true);
    }

    public static boolean isDeleteOldApks(Context ctx) {
        return sp(ctx).getBoolean("delete_apk_after", false);
    }

    public static boolean isKeepDlNotif(Context ctx) {
        return sp(ctx).getBoolean("keep_dl_notif", true);
    }

    // Notifications & Background
    public static boolean isBgSyncEnabled(Context ctx) {
        return sp(ctx).getBoolean("bg_sync_enabled", true);
    }

    public static void setBgSyncEnabled(Context ctx, boolean enabled) {
        sp(ctx).edit().putBoolean("bg_sync_enabled", enabled).commit();
    }

    public static boolean isNotifySound(Context ctx) {
        return sp(ctx).getBoolean("notify_sound", true);
    }

    public static boolean isNotifyVibrate(Context ctx) {
        return sp(ctx).getBoolean("notify_vibrate", true);
    }

    public static int getBgSyncIntervalHours(Context ctx) {
        return sp(ctx).getInt("bg_sync_hours", 4);
    }

    public static void setBgSyncIntervalHours(Context ctx, int hours) {
        sp(ctx).edit().putInt("bg_sync_hours", hours).commit();
    }

    public static boolean isWelcomeShown(Context ctx) {
        return sp(ctx).getBoolean("welcome_shown_v1", false);
    }

    public static void setWelcomeShown(Context ctx, boolean shown) {
        sp(ctx).edit().putBoolean("welcome_shown_v1", shown).commit();
    }



    public static void resetAll(Context ctx) {
        sp(ctx).edit().clear().commit();
        File cb = getCustomBannerFile(ctx);
        if (cb.exists()) cb.delete();
        File ci = getCustomIconFile(ctx);
        if (ci.exists()) ci.delete();
    }
}
