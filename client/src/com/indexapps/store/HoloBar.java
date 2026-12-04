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
import java.io.File;
import java.io.InputStream;

/**
 * Isolated API 11+ ActionBar & SearchView helper with enlarged Settings icon
 * and Original (Tegra-style) ActionBar / icon support.
 */
public final class HoloBar {
    private static java.lang.ref.WeakReference<MenuItem> lastSearchItem;
    private HoloBar() {}

    public static void clearSearch() {
        MenuItem mi = lastSearchItem != null ? lastSearchItem.get() : null;
        if (mi == null) return;
        try {
            if (mi.getActionView() instanceof SearchView) {
                SearchView sv = (SearchView) mi.getActionView();
                sv.setQuery("", false);
                sv.setIconified(true);
            }
            if (Build.VERSION.SDK_INT >= 14) {
                mi.collapseActionView();
            }
        } catch (Throwable ignored) {}
    }

    public interface MenuCallback extends LegacyBar.MenuCallback {}

    public static void invalidateMenu(Activity act) {
        if (act != null && Build.VERSION.SDK_INT >= 11) {
            act.invalidateOptionsMenu();
        }
    }

    public static void setActionBarIcon(Activity act, int resId) {
        if (act != null && Build.VERSION.SDK_INT >= 14 && act.getActionBar() != null) {
            act.getActionBar().setIcon(resId);
        }
    }

    public static void setPrefIcon(android.preference.Preference pref, int resId) {
        if (pref != null && Build.VERSION.SDK_INT >= 11) {
            pref.setIcon(resId);
        }
    }

    private static boolean applyOriginalBarBg(Activity act, ActionBar ab) {
        boolean lightBar = ThemeHelper.isOriginalLight(act) && Build.VERSION.SDK_INT < 14;
        int top = lightBar ? Color.parseColor("#F4F5F4") : Color.parseColor("#25292E");
        int bot = lightBar ? Color.parseColor("#DFE2DF") : Color.parseColor("#181B1E");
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

    private static void applyAppIcon(Activity act, ActionBar ab, Bitmap customIcon) {
        if (ab == null || Build.VERSION.SDK_INT < 14) return;
        if (customIcon != null) {
            ab.setIcon(new BitmapDrawable(act.getResources(), customIcon));
            return;
        }
        try {
            File cf = Prefs.getCustomIconFile(act);
            if (cf != null && cf.exists()) {
                Bitmap bmp = BitmapFactory.decodeFile(cf.getAbsolutePath());
                if (bmp != null) {
                    ab.setIcon(new BitmapDrawable(act.getResources(), bmp));
                    return;
                }
            }
        } catch (Throwable ignored) {}
        ab.setIcon(Prefs.getLauncherIconRes(act));
    }

    public static void styleDialogActionBar(Activity act, android.app.Dialog dlg, CharSequence title) {
        if (dlg == null) return;
        ActionBar ab = dlg.getActionBar();
        if (ab == null) return;
        ab.setDisplayHomeAsUpEnabled(false);
        applyAppIcon(act, ab, null);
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
        applyAppIcon(act, ab, null);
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
        applyAppIcon(act, ab, customIcon);
        if (ThemeHelper.isOriginal(act)) {
            boolean darkBar = applyOriginalBarBg(act, ab);
            setStyledTitle(ab, title, darkBar);
        } else {
            ab.setTitle(title);
        }
    }

    private static Drawable loadAssetIcon(Activity act, String assetName, int fallbackRes) {
        return LegacyBar.loadAssetIcon(act, assetName, fallbackRes);
    }

    private static ImageButton buildBarIconButton(Activity act, String assetName, int fallbackRes,
                                                boolean lightBar, View.OnClickListener onClick) {
        return LegacyBar.buildBarIconButton(act, assetName, fallbackRes, lightBar, onClick);
    }

    public static void setupDetailMenu(Activity act, Menu menu) {
        MenuItem share = menu.add(0, 101, 0, Strings.t(act, "Поделиться", "Share"));
        share.setIcon(android.R.drawable.ic_menu_share);
        share.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        MenuItem flag = menu.add(0, 102, 1, Strings.t(act, "Пожаловаться", "Flag as inappropriate"));
        flag.setIcon(android.R.drawable.ic_menu_info_details);
        flag.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
    }

    public static void setupMainMenu(Activity act, Menu menu, final LegacyBar.MenuCallback cb) {
        menu.clear();
        boolean lightBar = ThemeHelper.isOriginalLight(act) && Build.VERSION.SDK_INT < 14;

        MenuItem searchItem = menu.add(0, 1, 0, Strings.t(act, "Поиск", "Search"));
        searchItem.setIcon(loadAssetIcon(act,
                lightBar ? "ic_clean_search_dark" : "ic_clean_search",
                lightBar ? R.drawable.ic_clean_search_dark : R.drawable.ic_clean_search));
        searchItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS | MenuItem.SHOW_AS_ACTION_COLLAPSE_ACTION_VIEW);
        final SearchView sv = new SearchView(act);
        sv.setQueryHint(Strings.searchHint(act));
        if (Build.VERSION.SDK_INT >= 16) {
            sv.setMaxWidth(Integer.MAX_VALUE);
        }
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
        lastSearchItem = new java.lang.ref.WeakReference<MenuItem>(searchItem);

        final MenuItem sortItem = menu.add(0, 3, 1, Strings.t(act, "Сортировка", "Sort"));
        sortItem.setActionView(buildBarIconButton(act,
                lightBar ? "ic_clean_sort_dark" : "ic_clean_sort",
                lightBar ? R.drawable.ic_clean_sort_dark : R.drawable.ic_clean_sort,
                lightBar, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        cb.onSort();
                    }
                }));
        sortItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);

        final MenuItem accountItem = menu.add(0, 8, 2, Strings.t(act, "Аккаунт", "Account"));
        ImageButton accountBtn = buildBarIconButton(act,
                lightBar ? "ic_clean_account_dark" : "ic_clean_account",
                lightBar ? R.drawable.ic_clean_account_dark : R.drawable.ic_clean_account,
                lightBar, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        cb.onAccount();
                    }
                });
        if (Prefs.isLoggedIn(act)) {
            Bitmap avBmp = AccountHelper.loadSquareGreenAvatarBitmap(act, ThemeHelper.dp(act, 28));
            if (avBmp != null) {
                BitmapDrawable avDrawable = new BitmapDrawable(act.getResources(), avBmp);
                avDrawable.setTargetDensity(act.getResources().getDisplayMetrics().densityDpi);
                accountBtn.setImageDrawable(avDrawable);
            }
        }
        accountItem.setActionView(accountBtn);
        accountItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);

        final MenuItem devItem = menu.add(0, 9, 3, "InDEX Dev");
        devItem.setActionView(buildBarIconButton(act,
                lightBar ? "ic_clean_dev_dark" : "ic_clean_dev",
                lightBar ? R.drawable.ic_clean_dev_dark : R.drawable.ic_clean_dev,
                lightBar, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        cb.onDev();
                    }
                }));
        devItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);

        final MenuItem settingsItem = menu.add(0, 4, 4, Strings.settingsTitle(act));
        settingsItem.setActionView(buildBarIconButton(act,
                lightBar ? "ic_clean_settings_dark" : "ic_clean_settings",
                lightBar ? R.drawable.ic_clean_settings_dark : R.drawable.ic_clean_settings,
                lightBar, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        cb.onSettings();
                    }
                }));
        settingsItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);

        if (Build.VERSION.SDK_INT >= 14) {
            searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
                @Override
                public boolean onMenuItemActionExpand(MenuItem item) {
                    sortItem.setVisible(false);
                    accountItem.setVisible(false);
                    devItem.setVisible(false);
                    settingsItem.setVisible(false);
                    return true;
                }

                @Override
                public boolean onMenuItemActionCollapse(MenuItem item) {
                    sortItem.setVisible(true);
                    accountItem.setVisible(true);
                    devItem.setVisible(true);
                    settingsItem.setVisible(true);
                    return true;
                }
            });
        }
    }

    public static boolean handleMenuItem(MenuItem item, LegacyBar.MenuCallback cb) {
        switch (item.getItemId()) {
            case 3: cb.onSort(); return true;
            case 4: cb.onSettings(); return true;
            case 5: cb.onAbout(); return true;
            case 6: cb.onMyApps(); return true;
            case 7: cb.onRefresh(); return true;
            case 8: cb.onAccount(); return true;
            case 9: cb.onDev(); return true;
            default: return false;
        }
    }
}
