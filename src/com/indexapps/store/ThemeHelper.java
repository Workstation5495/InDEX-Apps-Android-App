package com.indexapps.store;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.View;
import android.widget.Button;

/**
 * Unified theme engine supporting:
 * - Original Dark / Original Light (2011-2012 NVIDIA Tegra Zone-inspired metallic + #76B900 lime green)
 * - Holo Dark / Holo Light (Android 3.0 - 4.4)
 * - Classic Dark / Classic Light (Android 2.x)
 */
public final class ThemeHelper {
    public static final int TEGRA_GREEN = Color.parseColor("#6BA300");
    public static final int TEGRA_GREEN_TOP = Color.parseColor("#74B200");
    public static final int TEGRA_GREEN_BOT = Color.parseColor("#528000");
    public static final int TEGRA_GREEN_BORDER = Color.parseColor("#3B5C00");

    private ThemeHelper() {}

    public static boolean isOriginal(Context ctx) {
        String mode = Prefs.getDesignMode(ctx);
        return Prefs.DESIGN_ORIG_DARK.equals(mode) || Prefs.DESIGN_ORIG_LIGHT.equals(mode);
    }

    public static boolean isOriginalLight(Context ctx) {
        return Prefs.DESIGN_ORIG_LIGHT.equals(Prefs.getDesignMode(ctx));
    }

    public static boolean isClassic(Context ctx) {
        String mode = Prefs.getDesignMode(ctx);
        return Prefs.DESIGN_CLASSIC_DARK.equals(mode) || Prefs.DESIGN_CLASSIC_LIGHT.equals(mode);
    }

    public static void applyActivityTheme(Activity act, boolean withActionBar) {
        String mode = Prefs.getDesignMode(act);
        boolean classic = isClassic(act);

        if (Build.VERSION.SDK_INT >= 11 && !classic) {
            if (Prefs.DESIGN_ORIG_LIGHT.equals(mode)) {
                if (withActionBar && Build.VERSION.SDK_INT >= 14) {
                    act.setTheme(android.R.style.Theme_Holo_Light_DarkActionBar);
                } else {
                    act.setTheme(withActionBar
                            ? android.R.style.Theme_Holo_Light
                            : android.R.style.Theme_Holo_Light_NoActionBar);
                }
            } else if (Prefs.DESIGN_HOLO_LIGHT.equals(mode)) {
                act.setTheme(withActionBar
                        ? android.R.style.Theme_Holo_Light
                        : android.R.style.Theme_Holo_Light_NoActionBar);
            } else {
                act.setTheme(withActionBar
                        ? android.R.style.Theme_Holo
                        : android.R.style.Theme_Holo_NoActionBar);
            }
        } else {
            boolean light = Prefs.DESIGN_HOLO_LIGHT.equals(mode)
                    || Prefs.DESIGN_CLASSIC_LIGHT.equals(mode)
                    || Prefs.DESIGN_ORIG_LIGHT.equals(mode);
            if (withActionBar) {
                act.setTheme(light ? android.R.style.Theme_Light : android.R.style.Theme_Black);
            } else {
                act.setTheme(light ? android.R.style.Theme_Light_NoTitleBar : android.R.style.Theme_Black_NoTitleBar);
            }
        }
    }

    public static void applyOrientation(Activity act) {
        String ori = Prefs.getOrientation(act);
        if ("landscape".equals(ori)) {
            act.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        } else if ("sensor".equals(ori)) {
            act.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR);
        } else {
            act.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }
    }

    public static int accentColor(Context ctx) {
        String mode = Prefs.getDesignMode(ctx);
        if (Prefs.DESIGN_ORIG_DARK.equals(mode) || Prefs.DESIGN_ORIG_LIGHT.equals(mode)) return TEGRA_GREEN;
        if (Prefs.DESIGN_CLASSIC_DARK.equals(mode)) return 0xFF99CC00;
        if (Prefs.DESIGN_CLASSIC_LIGHT.equals(mode)) return 0xFF669900;
        return 0xFF33B5E5;
    }

    public static int origBgColor(Context ctx) {
        return isOriginalLight(ctx) ? Color.parseColor("#E3E7E2") : Color.parseColor("#111315");
    }

    @SuppressWarnings("deprecation")
    public static void styleOriginalActionBar(Context ctx, View bar) {
        int top = isOriginalLight(ctx) ? Color.parseColor("#FFFFFF") : Color.parseColor("#2A2E33");
        int bot = isOriginalLight(ctx) ? Color.parseColor("#E8ECE7") : Color.parseColor("#1A1D20");
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{top, bot});
        bar.setBackgroundDrawable(gd);
    }

    @SuppressWarnings("deprecation")
    public static void styleOriginalRow(Context ctx, View row) {
        int top = isOriginalLight(ctx) ? Color.parseColor("#FFFFFF") : Color.parseColor("#22262B");
        int bot = isOriginalLight(ctx) ? Color.parseColor("#EEF1ED") : Color.parseColor("#181B1F");
        int stroke = isOriginalLight(ctx) ? Color.parseColor("#C2C8C0") : Color.parseColor("#32383F");
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bot});
        gd.setCornerRadius(0f);
        gd.setStroke(1, stroke);
        row.setBackgroundDrawable(gd);
    }

    public static int bannerBorderColor(Context ctx) {
        return isLightTheme(ctx) ? Color.parseColor("#5C9400") : Color.parseColor("#76B900");
    }

    public static boolean isLightTheme(Context ctx) {
        String mode = Prefs.getDesignMode(ctx);
        return Prefs.DESIGN_ORIG_LIGHT.equals(mode)
                || Prefs.DESIGN_HOLO_LIGHT.equals(mode)
                || Prefs.DESIGN_CLASSIC_LIGHT.equals(mode);
    }

    @SuppressWarnings("deprecation")
    public static void styleOriginalAccentButton(Context ctx, Button btn) {
        int borderColor = isLightTheme(ctx) ? Color.parseColor("#22262B") : Color.WHITE;
        int strokePx = Math.max(2, dp(ctx, 1));
        float rad = 0f;

        GradientDrawable normal = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{TEGRA_GREEN_TOP, TEGRA_GREEN_BOT});
        normal.setCornerRadius(rad);
        normal.setStroke(strokePx, borderColor);

        GradientDrawable pressed = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{TEGRA_GREEN_BOT, TEGRA_GREEN_BORDER});
        pressed.setCornerRadius(rad);
        pressed.setStroke(strokePx, borderColor);

        StateListDrawable sld = new StateListDrawable();
        sld.addState(new int[]{android.R.attr.state_pressed}, pressed);
        sld.addState(new int[]{}, normal);

        btn.setBackgroundDrawable(sld);
        btn.setTextColor(Color.WHITE);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setShadowLayer(1.5f, 0f, 1f, 0x88000000);
    }

    @SuppressWarnings("deprecation")
    public static void styleOriginalNeutralButton(Context ctx, Button btn) {
        boolean light = isLightTheme(ctx);
        int top = light ? Color.parseColor("#ECEFEC") : Color.parseColor("#3B4148");
        int bot = light ? Color.parseColor("#D0D5CE") : Color.parseColor("#23272C");
        int topP = light ? Color.parseColor("#D0D5CE") : Color.parseColor("#23272C");
        int botP = light ? Color.parseColor("#BAC0B8") : Color.parseColor("#181B1F");
        int border = light ? Color.parseColor("#22262B") : Color.parseColor("#C8D0D8");
        int strokePx = Math.max(2, dp(ctx, 1));
        float rad = 0f;

        GradientDrawable normal = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bot});
        normal.setCornerRadius(rad);
        normal.setStroke(strokePx, border);

        GradientDrawable pressed = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topP, botP});
        pressed.setCornerRadius(rad);
        pressed.setStroke(strokePx, border);

        StateListDrawable sld = new StateListDrawable();
        sld.addState(new int[]{android.R.attr.state_pressed}, pressed);
        sld.addState(new int[]{}, normal);

        btn.setBackgroundDrawable(sld);
        btn.setTextColor(light ? Color.parseColor("#1A1D1A") : Color.WHITE);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setShadowLayer(light ? 0f : 1.2f, 0f, 1f, light ? 0 : 0x88000000);
    }

    public static int dp(Context ctx, int dp) {
        float density = ctx.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    public static boolean isSmallWidth(Context ctx) {
        android.util.DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        return (dm.widthPixels / dm.density) <= 340f;
    }

    public static boolean isTwoPane(Context ctx) {
        android.util.DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        float wDp = dm.widthPixels / dm.density;
        float minDp = Math.min(dm.widthPixels, dm.heightPixels) / dm.density;
        boolean land = ctx.getResources().getConfiguration().orientation
                == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        return wDp >= 460f && (land || minDp >= 580f);
    }
}
