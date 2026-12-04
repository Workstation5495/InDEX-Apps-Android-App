package com.indexapps.store;

import com.indexapps.client.R;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.io.InputStream;

/**
 * Pure API 9+ legacy ActionBar & icon-button helpers with ZERO API 11+ references
 * so Dalvik on Android 2.3 never throws VerifyError.
 */
public final class LegacyBar {
    private LegacyBar() {}

    public interface MenuCallback {
        void onSearchQuery(String query);
        void onCategories();
        void onMyApps();
        void onSort();
        void onSettings();
        void onAbout();
        void onRefresh();
        void onAccount();
        void onDev();
    }

    public static Drawable loadAssetIcon(Activity act, String assetName, int fallbackRes) {
        InputStream is = null;
        try {
            is = act.getAssets().open("icons/" + assetName + ".png");
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inDensity = 320;
            opts.inTargetDensity = act.getResources().getDisplayMetrics().densityDpi;
            opts.inScaled = true;
            Bitmap bmp = BitmapFactory.decodeStream(is, null, opts);
            if (bmp != null) {
                BitmapDrawable bd = new BitmapDrawable(act.getResources(), bmp);
                bd.setTargetDensity(act.getResources().getDisplayMetrics().densityDpi);
                return bd;
            }
        } catch (Throwable ignored) {
        } finally {
            if (is != null) {
                try { is.close(); } catch (Throwable ignored2) {}
            }
        }
        return act.getResources().getDrawable(fallbackRes);
    }

    @SuppressWarnings("deprecation")
    public static ImageButton buildBarIconButton(Activity act, String assetName, int fallbackRes,
                                                   boolean lightBar, View.OnClickListener onClick) {
        ImageButton btn = new ImageButton(act);
        btn.setImageDrawable(loadAssetIcon(act, assetName, fallbackRes));
        StateListDrawable sld = new StateListDrawable();
        sld.addState(new int[]{android.R.attr.state_pressed},
                new ColorDrawable(lightBar ? 0x33000000 : 0x33FFFFFF));
        sld.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        btn.setBackgroundDrawable(sld);
        btn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        boolean smallW = ThemeHelper.isSmallWidth(act);
        int p = ThemeHelper.dp(act, smallW ? 3 : 5);
        btn.setPadding(p, p, p, p);
        int w = ThemeHelper.dp(act, smallW ? 28 : 34);
        int h = ThemeHelper.dp(act, 40);
        btn.setMinimumWidth(w);
        btn.setMinimumHeight(h);
        btn.setOnClickListener(onClick);
        return btn;
    }

    @SuppressWarnings("deprecation")
    public static void attachLegacyMainBar(final Activity act, LinearLayout root,
                                           final MenuCallback cb, final Runnable onSearchClick) {
        if (act == null || root == null) return;
        boolean smallW = ThemeHelper.isSmallWidth(act);
        boolean lightBar = ThemeHelper.isOriginalLight(act);

        LinearLayout bar = new LinearLayout(act);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = ThemeHelper.dp(act, smallW ? 4 : 8);
        bar.setPadding(hPad, 0, hPad, 0);
        StateListDrawable barSld = new StateListDrawable();
        int topN = lightBar ? Color.parseColor("#F8F9FA") : Color.parseColor("#25292E");
        int botN = lightBar ? Color.parseColor("#E2E5E9") : Color.parseColor("#181B1E");
        int topP = lightBar ? Color.parseColor("#E2E5E9") : Color.parseColor("#1A1D21");
        int botP = lightBar ? Color.parseColor("#CED3D9") : Color.parseColor("#121417");
        barSld.addState(new int[]{android.R.attr.state_pressed},
                new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topP, botP}));
        barSld.addState(new int[]{},
                new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topN, botN}));
        bar.setBackgroundDrawable(barSld);

        ImageView icon = new ImageView(act);
        Bitmap customBmp = null;
        try {
            File cf = Prefs.getCustomIconFile(act);
            if (cf != null && cf.exists()) {
                customBmp = BitmapFactory.decodeFile(cf.getAbsolutePath());
            }
        } catch (Throwable ignored) {}
        if (customBmp != null) {
            icon.setImageBitmap(customBmp);
        } else {
            icon.setImageResource(Prefs.getLauncherIconRes(act));
        }
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int iconSz = ThemeHelper.dp(act, smallW ? 24 : 28);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(iconSz, iconSz);
        ilp.rightMargin = ThemeHelper.dp(act, smallW ? 4 : 8);
        bar.addView(icon, ilp);

        TextView titleTv = new TextView(act);
        titleTv.setText(Prefs.getCustomTitle(act));
        titleTv.setTextSize(smallW ? 13 : 16);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        titleTv.setTextColor(lightBar ? Color.parseColor("#1C2024") : Color.WHITE);
        bar.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        int btnW = ThemeHelper.dp(act, smallW ? 28 : 32);
        int btnH = ThemeHelper.dp(act, smallW ? 36 : 40);

        ImageButton searchBtn = buildBarIconButton(act,
                lightBar ? "ic_clean_search_dark" : "ic_clean_search",
                lightBar ? R.drawable.ic_clean_search_dark : R.drawable.ic_clean_search,
                lightBar, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (onSearchClick != null) onSearchClick.run();
                    }
                });
        bar.addView(searchBtn, new LinearLayout.LayoutParams(btnW, btnH));

        ImageButton sortBtn = buildBarIconButton(act,
                lightBar ? "ic_clean_sort_dark" : "ic_clean_sort",
                lightBar ? R.drawable.ic_clean_sort_dark : R.drawable.ic_clean_sort,
                lightBar, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        cb.onSort();
                    }
                });
        bar.addView(sortBtn, new LinearLayout.LayoutParams(btnW, btnH));

        ImageButton accBtn = buildBarIconButton(act,
                lightBar ? "ic_clean_account_dark" : "ic_clean_account",
                lightBar ? R.drawable.ic_clean_account_dark : R.drawable.ic_clean_account,
                lightBar, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        cb.onAccount();
                    }
                });
        if (Prefs.isLoggedIn(act)) {
            Bitmap avBmp = AccountHelper.loadSquareGreenAvatarBitmap(act, ThemeHelper.dp(act, 24));
            if (avBmp != null) {
                BitmapDrawable avDrawable = new BitmapDrawable(act.getResources(), avBmp);
                avDrawable.setTargetDensity(act.getResources().getDisplayMetrics().densityDpi);
                accBtn.setImageDrawable(avDrawable);
            }
        }
        bar.addView(accBtn, new LinearLayout.LayoutParams(btnW, btnH));

        ImageButton devBtn = buildBarIconButton(act,
                lightBar ? "ic_clean_dev_dark" : "ic_clean_dev",
                lightBar ? R.drawable.ic_clean_dev_dark : R.drawable.ic_clean_dev,
                lightBar, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        cb.onDev();
                    }
                });
        bar.addView(devBtn, new LinearLayout.LayoutParams(btnW, btnH));

        ImageButton setBtn = buildBarIconButton(act,
                lightBar ? "ic_clean_settings_dark" : "ic_clean_settings",
                lightBar ? R.drawable.ic_clean_settings_dark : R.drawable.ic_clean_settings,
                lightBar, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        cb.onSettings();
                    }
                });
        bar.addView(setBtn, new LinearLayout.LayoutParams(btnW, btnH));

        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ThemeHelper.dp(act, smallW ? 42 : 46)));
        View div = new View(act);
        div.setBackgroundColor(ThemeHelper.accentColor(act));
        root.addView(div, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ThemeHelper.dp(act, 2)));
    }

    public static void attachLegacySubBar(final Activity act, LinearLayout root, String title) {
        if (act == null || root == null) return;
        boolean lightBar = ThemeHelper.isOriginalLight(act);

        LinearLayout bar = new LinearLayout(act);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = ThemeHelper.dp(act, 8);
        bar.setPadding(hPad, 0, hPad, 0);
        StateListDrawable barSld = new StateListDrawable();
        int topN = lightBar ? Color.parseColor("#F8F9FA") : Color.parseColor("#25292E");
        int botN = lightBar ? Color.parseColor("#E2E5E9") : Color.parseColor("#181B1E");
        int topP = lightBar ? Color.parseColor("#E2E5E9") : Color.parseColor("#1A1D21");
        int botP = lightBar ? Color.parseColor("#CED3D9") : Color.parseColor("#121417");
        barSld.addState(new int[]{android.R.attr.state_pressed},
                new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topP, botP}));
        barSld.addState(new int[]{},
                new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topN, botN}));
        bar.setBackgroundDrawable(barSld);

        bar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.finish();
            }
        });

        TextView backTv = new TextView(act);
        backTv.setText("‹");
        backTv.setTextSize(22);
        backTv.setTypeface(Typeface.DEFAULT_BOLD);
        backTv.setTextColor(lightBar ? Color.parseColor("#1C2024") : Color.WHITE);
        backTv.setPadding(0, 0, ThemeHelper.dp(act, 6), 0);
        bar.addView(backTv);

        ImageView icon = new ImageView(act);
        Bitmap customBmp = null;
        try {
            File cf = Prefs.getCustomIconFile(act);
            if (cf != null && cf.exists()) {
                customBmp = BitmapFactory.decodeFile(cf.getAbsolutePath());
            }
        } catch (Throwable ignored) {}
        if (customBmp != null) {
            icon.setImageBitmap(customBmp);
        } else {
            icon.setImageResource(Prefs.getLauncherIconRes(act));
        }
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int iconSz = ThemeHelper.dp(act, 26);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(iconSz, iconSz);
        ilp.rightMargin = ThemeHelper.dp(act, 8);
        bar.addView(icon, ilp);

        TextView titleTv = new TextView(act);
        titleTv.setText(title);
        titleTv.setTextSize(16);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        titleTv.setTextColor(lightBar ? Color.parseColor("#1C2024") : Color.WHITE);
        bar.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ThemeHelper.dp(act, 44)));
        View div = new View(act);
        div.setBackgroundColor(ThemeHelper.accentColor(act));
        root.addView(div, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ThemeHelper.dp(act, 2)));
    }
}
