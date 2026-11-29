package com.indexapps.store;

import com.indexapps.client.R;
import android.app.ActionBar;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SearchView;
import java.io.InputStream;

/**
 * Isolated API 11+ ActionBar & SearchView helper with enlarged Settings icon
 * and Original (Tegra-style) ActionBar / icon support.
 */
public final class HoloBar {
    private HoloBar() {}

    public interface MenuCallback {
        void onSearchQuery(String query);
        void onCategories();
        void onMyApps();
        void onSort();
        void onSettings();
        void onAbout();
        void onRefresh();
    }

    private static boolean applyOriginalBarBg(Activity act, ActionBar ab) {
        boolean lightBar = ThemeHelper.isOriginalLight(act) && Build.VERSION.SDK_INT < 14;
        int top = lightBar ? Color.parseColor("#FFFFFF") : Color.parseColor("#2A2E33");
        int bot = lightBar ? Color.parseColor("#E8ECE7") : Color.parseColor("#1A1D20");
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{top, bot});
        ab.setBackgroundDrawable(gd);
        return !lightBar;
    }

    private static void setStyledTitle(ActionBar ab, CharSequence title, boolean darkBar) {
        if (title == null) return;
        android.text.SpannableString ss = new android.text.SpannableString(title);
        ss.setSpan(new android.text.style.ForegroundColorSpan(
                darkBar ? Color.WHITE : Color.parseColor("#1A1D1A")),
                0, ss.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ab.setTitle(ss);
    }

    public static void styleDialogActionBar(Activity act, android.app.Dialog dlg, CharSequence title) {
        if (dlg == null) return;
        ActionBar ab = dlg.getActionBar();
        if (ab == null) return;
        ab.setDisplayHomeAsUpEnabled(false);
        if (ThemeHelper.isOriginal(act)) {
            boolean darkBar = applyOriginalBarBg(act, ab);
            setStyledTitle(ab, title, darkBar);
        } else if (title != null) {
            ab.setTitle(title);
        }
    }

    public static void enableHomeUp(Activity act, String title) {
        ActionBar ab = act.getActionBar();
        if (ab == null) return;
        ab.setDisplayHomeAsUpEnabled(true);
        if (ThemeHelper.isOriginal(act)) {
            boolean darkBar = applyOriginalBarBg(act, ab);
            setStyledTitle(ab, title, darkBar);
        } else if (title != null) {
            ab.setTitle(title);
        }
    }

    public static void setupMainHeader(Activity act, String title, Bitmap customIcon) {
        ActionBar ab = act.getActionBar();
        if (ab == null) return;
        if (customIcon != null && Build.VERSION.SDK_INT >= 14) {
            ab.setIcon(new BitmapDrawable(act.getResources(), customIcon));
        }
        if (ThemeHelper.isOriginal(act)) {
            boolean darkBar = applyOriginalBarBg(act, ab);
            setStyledTitle(ab, title, darkBar);
        } else {
            ab.setTitle(title);
        }
    }

    private static Drawable loadAssetIcon(Activity act, String assetName, int fallbackRes) {
        InputStream is = null;
        try {
            is = act.getAssets().open("icons/" + assetName + ".png");
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inDensity = 320; // 64x64 xhdpi baseline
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

    public static void setupMainMenu(Activity act, Menu menu, final MenuCallback cb) {
        menu.clear();
        boolean lightBar = Prefs.DESIGN_HOLO_LIGHT.equals(Prefs.getDesignMode(act))
                || (ThemeHelper.isOriginalLight(act) && Build.VERSION.SDK_INT < 14);

        MenuItem searchItem = menu.add(0, 1, 0, Strings.t(act, "Поиск", "Search"));
        searchItem.setIcon(loadAssetIcon(act,
                lightBar ? "ic_clean_search_dark" : "ic_clean_search",
                lightBar ? R.drawable.ic_clean_search_dark : R.drawable.ic_clean_search));
        searchItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM | MenuItem.SHOW_AS_ACTION_COLLAPSE_ACTION_VIEW);
        SearchView sv = new SearchView(act);
        sv.setQueryHint(Strings.searchHint(act));
        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                cb.onSearchQuery(query);
                return true;
            }
            @Override
            public boolean onQueryTextChange(String newText) {
                cb.onSearchQuery(newText);
                return true;
            }
        });
        searchItem.setActionView(sv);

        MenuItem sortItem = menu.add(0, 3, 1, Strings.t(act, "Сортировка", "Sort"));
        sortItem.setIcon(loadAssetIcon(act,
                lightBar ? "ic_clean_sort_dark" : "ic_clean_sort",
                lightBar ? R.drawable.ic_clean_sort_dark : R.drawable.ic_clean_sort));
        sortItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);

        // Enlarged Settings ActionView button so the gear icon is bigger & crisper
        MenuItem settingsItem = menu.add(0, 4, 2, Strings.settingsTitle(act));
        ImageButton gearBtn = new ImageButton(act);
        gearBtn.setImageDrawable(loadAssetIcon(act,
                lightBar ? "ic_clean_settings_dark" : "ic_clean_settings",
                lightBar ? R.drawable.ic_clean_settings_dark : R.drawable.ic_clean_settings));
        StateListDrawable sld = new StateListDrawable();
        sld.addState(new int[]{android.R.attr.state_pressed},
                new ColorDrawable(lightBar ? 0x33000000 : 0x33FFFFFF));
        sld.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        gearBtn.setBackgroundDrawable(sld);
        gearBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int p = ThemeHelper.dp(act, 6);
        gearBtn.setPadding(p, p, p, p);
        int sz = ThemeHelper.dp(act, 46);
        gearBtn.setMinimumWidth(sz);
        gearBtn.setMinimumHeight(sz);
        gearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cb.onSettings();
            }
        });
        settingsItem.setActionView(gearBtn);
        settingsItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);

        MenuItem myAppsItem = menu.add(0, 6, 4, Strings.tabMyApps(act));
        myAppsItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);

        MenuItem refreshItem = menu.add(0, 7, 5, Strings.t(act, "Обновить", "Refresh"));
        refreshItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);

        MenuItem aboutItem = menu.add(0, 5, 6, Strings.aboutTitle(act));
        aboutItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
    }

    public static boolean handleMenuItem(MenuItem item, MenuCallback cb) {
        switch (item.getItemId()) {
            case 2: cb.onCategories(); return true;
            case 3: cb.onSort(); return true;
            case 4: cb.onSettings(); return true;
            case 5: cb.onAbout(); return true;
            case 6: cb.onMyApps(); return true;
            case 7: cb.onRefresh(); return true;
            default: return false;
        }
    }
}
