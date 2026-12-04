package com.indexapps.store;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;

/**
 * Dedicated 2012-styled Activity for Sort Order, Server Charts, and Categories
 * displayed as unified 2-column tile cards matching the rest of the app.
 */
public class SortCategoriesActivity extends Activity {
    public static final String EXTRA_CATEGORIES_ONLY = "extra_categories_only";
    public static final String EXTRA_CURRENT_SORT = "extra_current_sort";
    public static final String EXTRA_ONLY_INSTALLED = "extra_only_installed";
    public static final String EXTRA_ACTIVE_CAT_URL = "extra_active_cat_url";
    public static final String EXTRA_ACTIVE_TAB_URL = "extra_active_tab_url";
    public static final String EXTRA_SERVER_CATEGORIES = "extra_server_categories";
    public static final String EXTRA_SERVER_TABS = "extra_server_tabs";

    public static final String RESULT_ACTION = "result_action"; // "sort", "tab", "category", "installed"
    public static final String RESULT_INDEX = "result_index";

    private interface TileClickListener {
        void onTileClick(int idx);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyActivityTheme(this, true);
        ThemeHelper.applyOrientation(this);
        super.onCreate(savedInstanceState);

        Intent in = getIntent();
        boolean categoriesOnly = in.getBooleanExtra(EXTRA_CATEGORIES_ONLY, false);
        int currentSort = in.getIntExtra(EXTRA_CURRENT_SORT, 0);
        boolean onlyInstalled = in.getBooleanExtra(EXTRA_ONLY_INSTALLED, false);
        String activeCatUrl = in.getStringExtra(EXTRA_ACTIVE_CAT_URL);
        String activeTabUrl = in.getStringExtra(EXTRA_ACTIVE_TAB_URL);
        ArrayList<ApiClient.ServerCategory> serverCategories =
                (ArrayList<ApiClient.ServerCategory>) in.getSerializableExtra(EXTRA_SERVER_CATEGORIES);
        ArrayList<ApiClient.ServerTab> serverTabs =
                (ArrayList<ApiClient.ServerTab>) in.getSerializableExtra(EXTRA_SERVER_TABS);
        if (serverCategories == null) serverCategories = new ArrayList<ApiClient.ServerCategory>();
        if (serverTabs == null) serverTabs = new ArrayList<ApiClient.ServerTab>();

        String title = categoriesOnly
                ? Strings.tabCategories(this)
                : Strings.t(this, "Категории и сортировка", "Categories & Sort");
        if (Build.VERSION.SDK_INT >= 11) {
            HoloBar.enableHomeUp(this, title);
        } else {
            setTitle(title);
        }

        ScrollView sv = new ScrollView(this);
        if (ThemeHelper.isOriginal(this)) {
            sv.setBackgroundColor(ThemeHelper.origBgColor(this));
            getWindow().getDecorView().setBackgroundColor(ThemeHelper.origBgColor(this));
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = ThemeHelper.dp(this, 12);
        root.setPadding(pad, pad, pad, pad);
        int gap = ThemeHelper.dp(this, 8);

        if (!categoriesOnly) {
            addSectionHeader(root, Strings.t(this, "Фильтр", "Filter"));
            ArrayList<String> filterTitles = new ArrayList<String>();
            filterTitles.add(Strings.t(this, "Все приложения", "All Apps"));
            filterTitles.add(Strings.tabMyApps(this));
            addTileGrid(root, filterTitles, onlyInstalled ? 1 : 0, gap, new TileClickListener() {
                @Override
                public void onTileClick(int idx) {
                    finishWithResult("installed", idx);
                }
            });

            if (!serverTabs.isEmpty()) {
                addSectionHeader(root, Strings.t(this, "Подборки сервера", "Server Charts"));
                ArrayList<String> tabTitles = new ArrayList<String>();
                int activeIdx = -1;
                for (int i = 0; i < serverTabs.size(); i++) {
                    ApiClient.ServerTab st = serverTabs.get(i);
                    tabTitles.add(st.title);
                    boolean sel = (activeCatUrl == null && currentSort == 0
                            && st.browseUrl != null && st.browseUrl.equals(activeTabUrl));
                    if (sel) activeIdx = i;
                }
                addTileGrid(root, tabTitles, activeIdx, gap, new TileClickListener() {
                    @Override
                    public void onTileClick(int idx) {
                        finishWithResult("tab", idx);
                    }
                });
            }

            addSectionHeader(root, Strings.t(this, "Сортировка", "Sort Order"));
            String[] sortTitles = new String[]{
                    Strings.t(this, "По умолчанию", "Default"),
                    Strings.t(this, "Имя (А → Я)", "Name (A → Z)"),
                    Strings.t(this, "Имя (Я → А)", "Name (Z → A)"),
                    Strings.t(this, "Рейтинг", "Top Rated"),
                    Strings.t(this, "Меньше размер", "Smallest"),
                    Strings.t(this, "Больше размер", "Largest"),
                    Strings.t(this, "Сначала новые", "Newest"),
                    Strings.t(this, "Мин. Android", "Min Android")
            };
            ArrayList<String> sList = new ArrayList<String>();
            for (int i = 0; i < sortTitles.length; i++) {
                sList.add(sortTitles[i]);
            }
            addTileGrid(root, sList, currentSort, gap, new TileClickListener() {
                @Override
                public void onTileClick(int idx) {
                    finishWithResult("sort", idx);
                }
            });
        }

        if (!serverCategories.isEmpty()) {
            addSectionHeader(root, Strings.tabCategories(this) + " (" + serverCategories.size() + ")");
            ArrayList<String> catTitles = new ArrayList<String>();
            catTitles.add(Strings.t(this, "Все в разделе", "All in Section"));
            int checkedCat = activeCatUrl == null ? 0 : -1;
            for (int i = 0; i < serverCategories.size(); i++) {
                ApiClient.ServerCategory sc = serverCategories.get(i);
                catTitles.add(sc.name);
                boolean sel = sc.dataUrl != null && sc.dataUrl.equals(activeCatUrl);
                if (sel) checkedCat = i + 1;
            }
            addTileGrid(root, catTitles, checkedCat, gap, new TileClickListener() {
                @Override
                public void onTileClick(int idx) {
                    finishWithResult("category", idx - 1);
                }
            });
        }

        sv.addView(root);
        if (Build.VERSION.SDK_INT < 11) {
            LinearLayout wrap = new LinearLayout(this);
            wrap.setOrientation(LinearLayout.VERTICAL);
            LegacyBar.attachLegacySubBar(this, wrap, title);
            wrap.addView(sv, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
            setContentView(wrap);
        } else {
            setContentView(sv);
        }
        ThemeHelper.animateStaggeredChildren(root, 0, 45);
    }

    private void finishWithResult(String action, int index) {
        Intent data = new Intent();
        data.putExtra(RESULT_ACTION, action);
        data.putExtra(RESULT_INDEX, index);
        setResult(RESULT_OK, data);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void addSectionHeader(LinearLayout parent, String title) {
        TextView hdr = new TextView(this);
        hdr.setText(title);
        hdr.setTextSize(13);
        hdr.setTypeface(null, Typeface.BOLD);
        hdr.setTextColor(ThemeHelper.accentColor(this));
        hdr.setPadding(ThemeHelper.dp(this, 2), ThemeHelper.dp(this, 6), 0, ThemeHelper.dp(this, 6));
        parent.addView(hdr);
    }

    private void addTileGrid(LinearLayout parent, ArrayList<String> titles,
                             int selectedIdx, int gap, final TileClickListener listener) {
        boolean isLight = ThemeHelper.isLightTheme(this);
        int tp = ThemeHelper.dp(this, 13);
        LinearLayout row = null;
        for (int i = 0; i < titles.size(); i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = gap;
                parent.addView(row, rlp);
            }
            final int pos = i;
            boolean sel = (i == selectedIdx);
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(android.view.Gravity.CENTER);
            tile.setPadding(tp, tp, tp, tp);
            ThemeHelper.styleTileCard(this, tile, sel);

            TextView tv = new TextView(this);
            tv.setText(titles.get(i));
            tv.setTextSize(14);
            tv.setTypeface(null, sel ? Typeface.BOLD : Typeface.NORMAL);
            tv.setGravity(android.view.Gravity.CENTER);
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setTextColor(sel
                    ? Color.parseColor("#F4F6F4")
                    : (isLight ? Color.parseColor("#1A1E22") : Color.parseColor("#D4D8DC")));
            if (sel) {
                tv.setShadowLayer(1.0f, 0f, 1f, 0x66000000);
            }
            tile.addView(tv);

            tile.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onTileClick(pos);
                }
            });

            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            if (i % 2 == 0) tlp.rightMargin = gap;
            row.addView(tile, tlp);
        }
        if (titles.size() % 2 == 1 && row != null) {
            View spacer = new View(this);
            row.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        }
    }
}
