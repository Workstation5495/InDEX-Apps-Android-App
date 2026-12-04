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
    public static final int TEGRA_GREEN = Color.parseColor("#5C8A00");
    public static final int TEGRA_GREEN_TOP = Color.parseColor("#639400");
    public static final int TEGRA_GREEN_BOT = Color.parseColor("#476B00");
    public static final int TEGRA_GREEN_BORDER = Color.parseColor("#354F00");

    private ThemeHelper() {}

    public static boolean isOriginal(Context ctx) {
        String mode = Prefs.getDesignMode(ctx);
        return Prefs.DESIGN_ORIG_DARK.equals(mode) || Prefs.DESIGN_ORIG_LIGHT.equals(mode);
    }

    public static boolean isOriginalLight(Context ctx) {
        return Prefs.DESIGN_ORIG_LIGHT.equals(Prefs.getDesignMode(ctx));
    }

    public static void applyActivityTheme(Activity act, boolean withActionBar) {
        String mode = Prefs.getDesignMode(act);
        if (Build.VERSION.SDK_INT >= 11) {
            if (Prefs.DESIGN_ORIG_LIGHT.equals(mode)) {
                if (withActionBar && Build.VERSION.SDK_INT >= 14) {
                    act.setTheme(android.R.style.Theme_Holo_Light_DarkActionBar);
                } else {
                    act.setTheme(withActionBar
                            ? android.R.style.Theme_Holo_Light
                            : android.R.style.Theme_Holo_Light_NoActionBar);
                }
            } else {
                act.setTheme(withActionBar
                        ? android.R.style.Theme_Holo
                        : android.R.style.Theme_Holo_NoActionBar);
            }
        } else {
            boolean light = Prefs.DESIGN_ORIG_LIGHT.equals(mode);
            boolean customLegacyBar = (act instanceof MainActivity
                    || act instanceof DevActivity
                    || act instanceof SortCategoriesActivity
                    || act instanceof AppDetailActivity
                    || act instanceof AboutActivity);
            if (withActionBar && !customLegacyBar) {
                act.setTheme(light ? android.R.style.Theme_Light : android.R.style.Theme_Black);
            } else {
                act.setTheme(light ? android.R.style.Theme_Light_NoTitleBar : android.R.style.Theme_Black_NoTitleBar);
            }
        }
    }

    public static void applyOrientation(Activity act) {
        applyOrientation(act, Prefs.getOrientation(act));
    }

    public static void applyOrientation(Activity act, String ori) {
        if ("landscape".equals(ori)) {
            act.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        } else if ("sensor".equals(ori)) {
            act.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR);
        } else {
            act.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }
    }

    public static int accentColor(Context ctx) {
        return isLightTheme(ctx) ? Color.parseColor("#4D7500") : TEGRA_GREEN;
    }

    public static int origBgColor(Context ctx) {
        return isOriginalLight(ctx) ? Color.parseColor("#ECEEF0") : Color.parseColor("#141618");
    }

    @SuppressWarnings("deprecation")
    public static void styleOriginalActionBar(Context ctx, View bar) {
        int top = isOriginalLight(ctx) ? Color.parseColor("#F8F9FA") : Color.parseColor("#25292E");
        int bot = isOriginalLight(ctx) ? Color.parseColor("#E2E5E9") : Color.parseColor("#181B1E");
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{top, bot});
        bar.setBackgroundDrawable(gd);
    }

    @SuppressWarnings("deprecation")
    public static void styleOriginalRow(Context ctx, View row) {
        int top = isOriginalLight(ctx) ? Color.parseColor("#FFFFFF") : Color.parseColor("#1E2226");
        int bot = isOriginalLight(ctx) ? Color.parseColor("#F3F5F7") : Color.parseColor("#171A1D");
        int stroke = isOriginalLight(ctx) ? Color.parseColor("#CFD4DA") : Color.parseColor("#2B3036");
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bot});
        gd.setCornerRadius(0f);
        gd.setStroke(1, stroke);
        row.setBackgroundDrawable(gd);
    }

    public static int bannerBorderColor(Context ctx) {
        return isLightTheme(ctx) ? Color.parseColor("#4D7300") : Color.parseColor("#558000");
    }

    public static boolean isLightTheme(Context ctx) {
        return Prefs.DESIGN_ORIG_LIGHT.equals(Prefs.getDesignMode(ctx));
    }

    @SuppressWarnings("deprecation")
    public static void styleOriginalAccentButton(Context ctx, Button btn) {
        int borderColor = isLightTheme(ctx) ? Color.parseColor("#3E5C00") : TEGRA_GREEN_BORDER;
        int strokePx = 1;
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
        btn.setMinHeight(0);
        btn.setMinimumHeight(0);
        if (Build.VERSION.SDK_INT < 11) {
            btn.setPadding(dp(ctx, 8), dp(ctx, 4), dp(ctx, 8), dp(ctx, 4));
        }
        btn.setTextColor(Color.parseColor("#F4F6F4"));
        btn.setTypeface(null, Typeface.BOLD);
        btn.setShadowLayer(1.0f, 0f, 1f, 0x66000000);
    }

    @SuppressWarnings("deprecation")
    public static void styleOriginalNeutralButton(Context ctx, Button btn) {
        boolean light = isLightTheme(ctx);
        int top = light ? Color.parseColor("#F2F4F6") : Color.parseColor("#33383E");
        int bot = light ? Color.parseColor("#DCE0E5") : Color.parseColor("#22262A");
        int topP = light ? Color.parseColor("#D4D9DF") : Color.parseColor("#22262A");
        int botP = light ? Color.parseColor("#C2C8D0") : Color.parseColor("#181B1E");
        int border = light ? Color.parseColor("#B2B8C0") : Color.parseColor("#3E444B");
        int strokePx = 1;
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
        btn.setMinHeight(0);
        btn.setMinimumHeight(0);
        if (Build.VERSION.SDK_INT < 11) {
            btn.setPadding(dp(ctx, 8), dp(ctx, 4), dp(ctx, 8), dp(ctx, 4));
        }
        btn.setTextColor(light ? Color.parseColor("#1C2024") : Color.parseColor("#E4E7EA"));
        btn.setTypeface(null, Typeface.BOLD);
        btn.setShadowLayer(light ? 0f : 1.0f, 0f, 1f, light ? 0 : 0x66000000);
    }

    @SuppressWarnings("deprecation")
    public static void styleTileCard(Context ctx, View card, boolean selected) {
        if (selected) {
            GradientDrawable sel = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{TEGRA_GREEN_TOP, TEGRA_GREEN_BOT});
            sel.setCornerRadius(0f);
            sel.setStroke(1, TEGRA_GREEN_BORDER);
            card.setBackgroundDrawable(sel);
        } else {
            styleOriginalRow(ctx, card);
        }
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
        return wDp >= 560f && (land || minDp >= 580f);
    }

    public static void animateFadeIn(View v, int durationMs) {
        if (v == null) return;
        android.view.animation.AlphaAnimation anim = new android.view.animation.AlphaAnimation(0f, 1f);
        anim.setDuration(durationMs);
        anim.setInterpolator(new android.view.animation.DecelerateInterpolator());
        v.startAnimation(anim);
    }

    public static void animateSlideUpFade(View v, int durationMs) {
        if (v == null) return;
        android.view.animation.AnimationSet set = new android.view.animation.AnimationSet(true);
        set.setDuration(durationMs);
        set.setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f));
        set.addAnimation(new android.view.animation.TranslateAnimation(
                android.view.animation.Animation.RELATIVE_TO_SELF, 0f,
                android.view.animation.Animation.RELATIVE_TO_SELF, 0f,
                android.view.animation.Animation.RELATIVE_TO_SELF, 0.08f,
                android.view.animation.Animation.RELATIVE_TO_SELF, 0f));
        set.addAnimation(new android.view.animation.AlphaAnimation(0f, 1f));
        v.startAnimation(set);
    }

    public static void applyListAnimation(android.widget.AbsListView lv) {
        if (lv == null) return;
        android.view.animation.AnimationSet set = new android.view.animation.AnimationSet(true);
        set.setDuration(220);
        set.setInterpolator(new android.view.animation.DecelerateInterpolator(1.5f));
        set.addAnimation(new android.view.animation.TranslateAnimation(
                android.view.animation.Animation.RELATIVE_TO_SELF, 0f,
                android.view.animation.Animation.RELATIVE_TO_SELF, 0f,
                android.view.animation.Animation.RELATIVE_TO_SELF, 0.12f,
                android.view.animation.Animation.RELATIVE_TO_SELF, 0f));
        set.addAnimation(new android.view.animation.AlphaAnimation(0f, 1f));
        android.view.animation.LayoutAnimationController lac =
                new android.view.animation.LayoutAnimationController(set, 0.18f);
        lv.setLayoutAnimation(lac);
    }

    public static void animateStaggeredChildren(android.view.ViewGroup vg, int startOffsetMs, int stepMs) {
        if (vg == null) return;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            android.view.animation.AnimationSet set = new android.view.animation.AnimationSet(true);
            set.setStartOffset(startOffsetMs + i * stepMs);
            set.setDuration(280);
            set.setInterpolator(new android.view.animation.DecelerateInterpolator(1.7f));
            set.setFillBefore(true);
            set.addAnimation(new android.view.animation.TranslateAnimation(
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0.24f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0f));
            set.addAnimation(new android.view.animation.AlphaAnimation(0f, 1f));
            child.startAnimation(set);
        }
    }

    public static void animateSlideFromLeft(android.view.ViewGroup vg, int stepMs) {
        if (vg == null) return;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            android.view.animation.AnimationSet set = new android.view.animation.AnimationSet(true);
            set.setStartOffset(i * stepMs);
            set.setDuration(260);
            set.setInterpolator(new android.view.animation.DecelerateInterpolator(1.7f));
            set.setFillBefore(true);
            set.addAnimation(new android.view.animation.TranslateAnimation(
                    android.view.animation.Animation.RELATIVE_TO_SELF, -0.14f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0f));
            set.addAnimation(new android.view.animation.AlphaAnimation(0f, 1f));
            child.startAnimation(set);
        }
    }
}
