package com.indexapps.store;

import com.indexapps.client.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Main Store UI for InDEX Apps v26.0.1 (Android 2.3 - 4.4):
 * - Native ActionBar with Search, Sort, Settings, Categories, My Apps, Refresh, Account, About
 * - Green-bordered clickable Swipeable Promo Banner Carousel (ON by default)
 * - Section Bar (All | Apps | Games) + Dynamic Server Tabs & Active Category Bar
 * - Real server-side categories, server sorting charts, infinite-scroll pagination,
 *   debounced remote search, TOS acceptance, and full Toast error handling
 */
public class MainActivity extends Activity {
    private static final int CAT_ALL = 0;
    private static final int CAT_APPS = 1;
    private static final int CAT_GAMES = 2;

    private static final int SORT_SERVER = 0;
    private static final int SORT_NAME_ASC = 1;
    private static final int SORT_NAME_DESC = 2;
    private static final int SORT_RATING_DESC = 3;
    private static final int SORT_SIZE_ASC = 4;
    private static final int SORT_SIZE_DESC = 5;
    private static final int SORT_NEWEST = 6;
    private static final int SORT_MIN_SDK = 7;

    private static final int REQ_SETTINGS = 101;
    private static final int REQ_SORT_CATEGORIES = 102;

    private final ArrayList<AppItem> allApps = new ArrayList<AppItem>();
    private final ArrayList<AppItem> searchApps = new ArrayList<AppItem>();
    private final ArrayList<AppItem> visibleApps = new ArrayList<AppItem>();

    private int currentCategory = CAT_ALL;
    private boolean onlyInstalled = false;
    private int currentSort = SORT_SERVER;
    private String searchQuery = "";
    private boolean showingRemoteSearch = false;
    private String searchNextPageUrl = null;
    private String suggestedSearchQuery = null;

    private String bannerUrl = "";
    private final ArrayList<String> bannerUrls = new ArrayList<String>();
    private final ArrayList<ApiClient.BannerItem> bannerItems = new ArrayList<ApiClient.BannerItem>();

    private final ArrayList<ApiClient.ServerCategory> serverCategories = new ArrayList<ApiClient.ServerCategory>();
    private final ArrayList<ApiClient.ServerTab> serverTabs = new ArrayList<ApiClient.ServerTab>();
    private String homeSectionUrl = null;
    private String appsSectionUrl = null;
    private String gamesSectionUrl = null;

    private String activeCategoryUrl = null;
    private String activeCategoryName = null;
    private String activeTabUrl = null;
    private String lastRequestedUrl = null;
    private String nextPageUrl = null;
    private boolean loadingNextPage = false;
    private boolean initialSectionApplied = false;

    private final AtomicInteger requestSeq = new AtomicInteger(0);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingSearchTask = null;

    private HorizontalScrollView bannerScroll;
    private LinearLayout bannerTrack;
    private LinearLayout bannerDots;
    private int bannerW = 0;
    private int bannerH = 0;
    private Button catAllBtn, catAppsBtn, catGamesBtn;
    private View catAllInd, catAppsInd, catGamesInd;
    private TextView statusBar;
    private LinearLayout loadingCard;
    private TextView loadingCardText;
    private TextView loadMoreFooter;
    private ListView listView;
    private StoreAdapter adapter;
    private DetailPanel detailPanel;
    private View detailContentView;
    private TextView detailEmptyView;
    private AppItem selectedApp;

    private final BroadcastReceiver dlReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (adapter != null) adapter.notifyDataSetChanged();
            if (detailPanel != null) detailPanel.onDownloadBroadcast(intent);
            int state = intent.getIntExtra(DownloadService.EXTRA_STATE, 0);
            if (state == -1) {
                String err = intent.getStringExtra(DownloadService.EXTRA_ERROR);
                Dialogs.showError(MainActivity.this,
                        Strings.statusDownloadFailed(MainActivity.this),
                        err != null && err.length() > 0 ? err : Strings.t(MainActivity.this,
                                "Не удалось загрузить APK-файл.", "Could not download APK file."));
            }
        }
    };

    private final LegacyBar.MenuCallback menuCallback = new LegacyBar.MenuCallback() {
        @Override
        public void onSearchQuery(String query) {
            final String clean = query == null ? "" : query.trim();
            final String low = clean.toLowerCase();
            if (pendingSearchTask != null) {
                mainHandler.removeCallbacks(pendingSearchTask);
                pendingSearchTask = null;
            }
            searchQuery = low;
            suggestedSearchQuery = null;
            if (low.length() == 0) {
                showingRemoteSearch = false;
                searchApps.clear();
                searchNextPageUrl = null;
                applyFilters();
                return;
            }
            showingRemoteSearch = false;
            applyFilters();
            if (clean.length() >= 2) {
                pendingSearchTask = new Runnable() {
                    @Override
                    public void run() {
                        searchRemote(clean);
                    }
                };
                mainHandler.postDelayed(pendingSearchTask, 350);
            }
        }

        @Override
        public void onCategories() {
            showCategoriesDialog();
        }

        @Override
        public void onMyApps() {
            onlyInstalled = !onlyInstalled;
            updateCategoryStyles();
        if (listView != null) ThemeHelper.animateFadeIn(listView, 200);
            applyFilters();
            if (onlyInstalled) {
                Toast.makeText(MainActivity.this,
                        Strings.t(MainActivity.this, "Показаны установленные приложения", "Showing installed apps"),
                        Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        public void onSort() {
            showSortDialog();
        }

        @Override
        public void onSettings() {
            startActivityForResult(new Intent(MainActivity.this, SettingsActivity.class), REQ_SETTINGS);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }

        @Override
        public void onAbout() {
            startActivity(new Intent(MainActivity.this, AboutActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }

        @Override
        public void onRefresh() {
            Toast.makeText(MainActivity.this, Strings.loadingCatalog(MainActivity.this), Toast.LENGTH_SHORT).show();
            refreshCurrentView();
        }

        @Override
        public void onAccount() {
            AccountHelper.showAccountDialog(MainActivity.this, new Runnable() {
                @Override
                public void run() {
                    HoloBar.invalidateMenu(MainActivity.this);
                }
            });
        }

        @Override
        public void onDev() {
            startActivity(new Intent(MainActivity.this, DevActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyActivityTheme(this, true);
        ThemeHelper.applyOrientation(this);
        super.onCreate(savedInstanceState);

        if (!Prefs.isInitialized(this)) {
            Intent initIntent = new Intent(this, InitActivity.class);
            if (getIntent() != null && getIntent().getData() != null) {
                initIntent.setAction(getIntent().getAction());
                initIntent.setData(getIntent().getData());
            }
            startActivity(initIntent);
            finish();
            return;
        }

        SyncReceiver.schedule(this);
        currentCategory = Prefs.getDefaultCategory(this);
        currentSort = Prefs.getDefaultSort(this);
        buildUi();
        loadCatalog();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        checkDeepLink();
    }

    private void refreshHeaderIconAndTitle() {
        if (isHoloActionBar()) {
            Bitmap customIcon = null;
            File cf = Prefs.getCustomIconFile(this);
            if (cf.exists()) {
                try {
                    customIcon = BitmapFactory.decodeFile(cf.getAbsolutePath());
                } catch (Throwable ignored) {}
            }
            HoloBar.setupMainHeader(this, Prefs.getCustomTitle(this), customIcon);
        } else {
            setTitle(Prefs.getCustomTitle(this));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        ThemeHelper.applyOrientation(this);
        refreshHeaderIconAndTitle();
        registerReceiver(dlReceiver, new IntentFilter(DownloadService.ACTION_PROGRESS));
        if (Prefs.isAutoRefreshResume(this)) {
            refreshCurrentView();
        } else if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        if (detailPanel != null) {
            detailPanel.refreshActionButtons();
        }
        HoloBar.invalidateMenu(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(dlReceiver);
        } catch (Exception ignored) {}
    }

    @Override
    protected void onDestroy() {
        if (pendingSearchTask != null) {
            mainHandler.removeCallbacks(pendingSearchTask);
            pendingSearchTask = null;
        }
        if (detailPanel != null) {
            detailPanel.cleanup();
        }
        super.onDestroy();
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        int pos = listView != null ? listView.getFirstVisiblePosition() : 0;
        buildUi();
        applyFilters();
        if (listView != null && pos > 0 && pos < visibleApps.size()) {
            listView.setSelection(pos);
        }
    }

    @Override
    public void onBackPressed() {
        if (onlyInstalled) {
            onlyInstalled = false;
            updateCategoryStyles();
        if (listView != null) ThemeHelper.animateFadeIn(listView, 200);
            applyFilters();
            return;
        }
        if (searchQuery.length() > 0) {
            if (Build.VERSION.SDK_INT >= 11) {
                HoloBar.clearSearch();
            }
            if (searchQuery.length() > 0) {
                menuCallback.onSearchQuery("");
            }
            return;
        }
        if (activeCategoryUrl != null) {
            activeCategoryUrl = null;
            activeCategoryName = null;
            switchSection(currentCategory);
            return;
        }
        if (Prefs.isConfirmExit(this)) {
            new AlertDialog.Builder(this)
                    .setTitle(Prefs.getCustomTitle(this))
                    .setMessage(Strings.t(this, "Выйти из приложения?", "Exit application?"))
                    .setPositiveButton(Strings.t(this, "Выйти", "Exit"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            MainActivity.super.onBackPressed();
                        }
                    })
                    .setNegativeButton(Strings.t(this, "Отмена", "Cancel"), null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SORT_CATEGORIES && resultCode == RESULT_OK && data != null) {
            String action = data.getStringExtra(SortCategoriesActivity.RESULT_ACTION);
            int idx = data.getIntExtra(SortCategoriesActivity.RESULT_INDEX, -1);
            if ("tab".equals(action) && idx >= 0 && idx < serverTabs.size()) {
                ApiClient.ServerTab st = serverTabs.get(idx);
                activeCategoryUrl = null;
                activeCategoryName = null;
                onlyInstalled = false;
                currentSort = SORT_SERVER;
                updateCategoryStyles();
                if (listView != null) ThemeHelper.animateFadeIn(listView, 200);
                loadServerTab(st.browseUrl, true);
            } else if ("installed".equals(action)) {
                onlyInstalled = (idx == 1);
                updateCategoryStyles();
                if (listView != null) ThemeHelper.animateFadeIn(listView, 200);
                applyFilters();
                if (onlyInstalled) {
                    Toast.makeText(this,
                            Strings.t(this, "Показаны установленные приложения", "Showing installed apps"),
                            Toast.LENGTH_SHORT).show();
                }
            } else if ("sort".equals(action) && idx >= 0) {
                currentSort = idx;
                applyFilters();
                if (listView != null) ThemeHelper.animateFadeIn(listView, 200);
            } else if ("category".equals(action)) {
                onlyInstalled = false;
                updateCategoryStyles();
                if (listView != null) ThemeHelper.animateFadeIn(listView, 200);
                if (idx < 0) {
                    activeCategoryUrl = null;
                    activeCategoryName = null;
                    switchSection(currentCategory);
                } else if (idx < serverCategories.size()) {
                    ApiClient.ServerCategory sc = serverCategories.get(idx);
                    currentSort = SORT_SERVER;
                    loadServerBrowse(sc.name, sc.dataUrl, false, false);
                }
            }
            return;
        }
        if (requestCode == REQ_SETTINGS) {
            Intent i = new Intent(this, MainActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            finish();
            startActivity(i);
        }
    }

    private boolean isHoloActionBar() {
        return Build.VERSION.SDK_INT >= 11;
    }

    private void showSearchInputDialog() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        int p = ThemeHelper.dp(this, 14);
        wrap.setPadding(p, ThemeHelper.dp(this, 6), p, ThemeHelper.dp(this, 4));
        final EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint(Strings.searchHint(this));
        input.setText(searchQuery);
        if (searchQuery != null && searchQuery.length() > 0) {
            input.setSelection(searchQuery.length());
        }
        wrap.addView(input);
        new AlertDialog.Builder(this)
                .setTitle(Strings.searchHint(this))
                .setView(wrap)
                .setPositiveButton(Strings.t(this, "Найти", "Search"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        menuCallback.onSearchQuery(input.getText().toString());
                    }
                })
                .setNegativeButton(Strings.t(this, "Сброс", "Clear"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        menuCallback.onSearchQuery("");
                    }
                })
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (isHoloActionBar()) {
            HoloBar.setupMainMenu(this, menu, menuCallback);
            return true;
        }
        menu.clear();
        return false;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (isHoloActionBar()) {
            if (HoloBar.handleMenuItem(item, menuCallback)) return true;
        } else {
            switch (item.getItemId()) {
                case 3: menuCallback.onSort(); return true;
                case 4: menuCallback.onSettings(); return true;
                case 5: menuCallback.onAbout(); return true;
                case 6: menuCallback.onMyApps(); return true;
                case 7: menuCallback.onRefresh(); return true;
                case 8: menuCallback.onAccount(); return true;
                case 9: menuCallback.onDev(); return true;
            }
        }
        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("deprecation")
    private void buildUi() {
        boolean twoPane = ThemeHelper.isTwoPane(this);
        boolean smallW = ThemeHelper.isSmallWidth(this);
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        if (ThemeHelper.isOriginal(this)) {
            root.setBackgroundColor(ThemeHelper.origBgColor(this));
        }

        refreshHeaderIconAndTitle();
        if (!isHoloActionBar()) {
            LegacyBar.attachLegacyMainBar(this, root, menuCallback, new Runnable() {
                @Override
                public void run() {
                    showSearchInputDialog();
                }
            });
        }

        if (detailPanel != null) {
            detailPanel.cleanup();
        }
        detailPanel = null;
        detailContentView = null;
        detailEmptyView = null;

        LinearLayout leftCol = new LinearLayout(this);
        leftCol.setOrientation(LinearLayout.VERTICAL);

        LinearLayout bannerHost = twoPane ? leftCol : root;
        int availW = twoPane ? Math.round(dm.widthPixels * 0.43f) : dm.widthPixels;

        // 1. Swipeable Promo Banner Carousel with Signature Green Sharp Border (ON by default)
        if (Prefs.isShowBanner(this)) {
            int pad = ThemeHelper.dp(this, 4);
            LinearLayout bannerWrap = new LinearLayout(this);
            bannerWrap.setOrientation(LinearLayout.VERTICAL);
            bannerWrap.setPadding(pad, pad, pad, ThemeHelper.dp(this, 2));

            LinearLayout borderFrame = new LinearLayout(this);
            borderFrame.setOrientation(LinearLayout.VERTICAL);
            int borderInset = 0;
            if (Prefs.isBannerBorder(this)) {
                borderInset = 1;
                borderFrame.setPadding(borderInset, borderInset, borderInset, borderInset);
                GradientDrawable border = new GradientDrawable();
                border.setColor(Color.TRANSPARENT);
                border.setCornerRadius(0f);
                border.setStroke(borderInset, ThemeHelper.bannerBorderColor(this));
                borderFrame.setBackgroundDrawable(border);
            }

            bannerW = Math.max(120, availW - pad * 2 - borderInset * 2);
            int maxH = Math.max(ThemeHelper.dp(this, 80), Math.round(dm.heightPixels * 0.30f));
            bannerH = Math.min(Math.round(bannerW * 0.58f), maxH);

            bannerScroll = new HorizontalScrollView(this);
            bannerScroll.setHorizontalScrollBarEnabled(false);
            bannerTrack = new LinearLayout(this);
            bannerTrack.setOrientation(LinearLayout.HORIZONTAL);
            bannerScroll.addView(bannerTrack, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, bannerH));

            bannerScroll.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                        bannerScroll.post(new Runnable() {
                            @Override
                            public void run() {
                                if (bannerW <= 0) return;
                                int count = bannerTrack != null ? bannerTrack.getChildCount() : 1;
                                int page = Math.round(bannerScroll.getScrollX() / (float) bannerW);
                                if (page < 0) page = 0;
                                if (page >= count) page = count - 1;
                                bannerScroll.smoothScrollTo(page * bannerW, 0);
                                updateBannerDots(page);
                            }
                        });
                    }
                    return false;
                }
            });

            borderFrame.addView(bannerScroll, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, bannerH));
            bannerWrap.addView(borderFrame);

            bannerDots = new LinearLayout(this);
            bannerDots.setOrientation(LinearLayout.HORIZONTAL);
            bannerDots.setGravity(Gravity.CENTER);
            bannerDots.setPadding(0, ThemeHelper.dp(this, 3), 0, 0);
            bannerDots.setVisibility(View.GONE);
            bannerWrap.addView(bannerDots, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            bannerHost.addView(bannerWrap);
        } else {
            bannerScroll = null;
            bannerTrack = null;
            bannerDots = null;
        }

        // 2. Primary Section Tabs (All | Apps | Games)
        LinearLayout catBar = new LinearLayout(this);
        catBar.setOrientation(LinearLayout.HORIZONTAL);
        if (ThemeHelper.isOriginal(this)) {
            int cTop = ThemeHelper.isOriginalLight(this) ? Color.parseColor("#F2F4F6") : Color.parseColor("#212529");
            int cBot = ThemeHelper.isOriginalLight(this) ? Color.parseColor("#DFE3E8") : Color.parseColor("#171A1D");
            catBar.setBackgroundDrawable(new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM, new int[]{cTop, cBot}));
        }
        catAllBtn = new Button(this);
        catAppsBtn = new Button(this);
        catGamesBtn = new Button(this);
        catAllInd = new View(this);
        catAppsInd = new View(this);
        catGamesInd = new View(this);

        catBar.addView(makeCategoryTab(catAllBtn, catAllInd, Strings.t(this, "Все", "All"), CAT_ALL, smallW),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        catBar.addView(makeCategoryTab(catAppsBtn, catAppsInd, Strings.t(this, "Приложения", "Apps"), CAT_APPS, smallW),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        catBar.addView(makeCategoryTab(catGamesBtn, catGamesInd, Strings.t(this, "Игры", "Games"), CAT_GAMES, smallW),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(catBar);

        View div = new View(this);
        div.setBackgroundColor(0x33888888);
        root.addView(div, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));

        // 3. Loading Spinner Card + Status Bar (clickable to retry on error or apply search suggestion)
        loadingCard = new LinearLayout(this);
        loadingCard.setOrientation(LinearLayout.HORIZONTAL);
        loadingCard.setGravity(Gravity.CENTER);
        int lPad = ThemeHelper.dp(this, 10);
        loadingCard.setPadding(lPad, lPad, lPad, lPad);
        if (ThemeHelper.isOriginal(this)) {
            ThemeHelper.styleOriginalRow(this, loadingCard);
        }
        android.widget.ProgressBar spinner = new android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleSmall);
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                ThemeHelper.dp(this, 22), ThemeHelper.dp(this, 22));
        spLp.rightMargin = ThemeHelper.dp(this, 10);
        loadingCard.addView(spinner, spLp);
        loadingCardText = new TextView(this);
        loadingCardText.setTextSize(13);
        loadingCardText.setText(Strings.loadingCatalog(this));
        loadingCard.addView(loadingCardText);
        loadingCard.setVisibility(View.GONE);
        LinearLayout.LayoutParams lcLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        int lm = ThemeHelper.dp(this, 6);
        lcLp.setMargins(lm, lm, lm, 0);
        (twoPane ? leftCol : root).addView(loadingCard, lcLp);

        statusBar = new TextView(this);
        statusBar.setGravity(Gravity.CENTER);
        int sPad = ThemeHelper.dp(this, 8);
        statusBar.setPadding(sPad, sPad, sPad, sPad);
        statusBar.setVisibility(View.GONE);
        statusBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (suggestedSearchQuery != null && suggestedSearchQuery.length() > 0) {
                    String sug = suggestedSearchQuery;
                    suggestedSearchQuery = null;
                    menuCallback.onSearchQuery(sug);
                    return;
                }
                refreshCurrentView();
            }
        });
        (twoPane ? leftCol : root).addView(statusBar);

        // 4. ListView with Pagination Footer
        listView = new ListView(this);
        listView.setCacheColorHint(0);
        if (ThemeHelper.isOriginal(this)) {
            listView.setDivider(null);
            listView.setDividerHeight(ThemeHelper.dp(this, smallW ? 4 : 6));
            int lp = ThemeHelper.dp(this, smallW ? 4 : 6);
            listView.setPadding(lp, lp, lp, lp);
        }
        ThemeHelper.applyListAnimation(listView);

        loadMoreFooter = new TextView(this);
        loadMoreFooter.setGravity(Gravity.CENTER);
        int fp = ThemeHelper.dp(this, 12);
        loadMoreFooter.setPadding(fp, fp, fp, fp);
        loadMoreFooter.setTextSize(13);
        loadMoreFooter.setTextColor(ThemeHelper.accentColor(this));
        loadMoreFooter.setVisibility(View.GONE);
        loadMoreFooter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!loadingNextPage) loadNextPage();
            }
        });
        listView.addFooterView(loadMoreFooter, null, false);

        adapter = new StoreAdapter();
        listView.setAdapter(adapter);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= visibleApps.size()) return;
                AppItem app = visibleApps.get(position);
                if (ThemeHelper.isTwoPane(MainActivity.this) && detailPanel != null) {
                    selectAppInPane(app);
                } else {
                    Intent i = new Intent(MainActivity.this, AppDetailActivity.class);
                    i.putExtra(AppDetailActivity.EXTRA_APP, app);
                    startActivity(i);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                }
            }
        });
        listView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {}

            @Override
            public void onScroll(AbsListView view, int firstVisible, int visibleCount, int totalCount) {
                String activeNext = showingRemoteSearch ? searchNextPageUrl : nextPageUrl;
                if (totalCount > 1 && firstVisible + visibleCount >= totalCount - 4
                        && activeNext != null && activeNext.length() > 0
                        && !loadingNextPage && !onlyInstalled) {
                    loadNextPage();
                }
            }
        });

        if (twoPane) {
            LinearLayout split = new LinearLayout(this);
            split.setOrientation(LinearLayout.HORIZONTAL);
            leftCol.addView(listView, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
            split.addView(leftCol, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 0.43f));

            View vDiv = new View(this);
            vDiv.setBackgroundColor(0x33888888);
            split.addView(vDiv, new LinearLayout.LayoutParams(1, LinearLayout.LayoutParams.MATCH_PARENT));

            LinearLayout rightPane = new LinearLayout(this);
            rightPane.setOrientation(LinearLayout.VERTICAL);

            detailEmptyView = new TextView(this);
            detailEmptyView.setGravity(Gravity.CENTER);
            detailEmptyView.setText(Strings.t(this, "Выберите приложение из списка", "Select an app from the list"));
            detailEmptyView.setTextSize(14);
            rightPane.addView(detailEmptyView, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

            detailContentView = LayoutInflater.from(this).inflate(R.layout.activity_detail, rightPane, false);
            detailContentView.setVisibility(View.GONE);
            rightPane.addView(detailContentView, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

            detailPanel = new DetailPanel(this, detailContentView, true);
            split.addView(rightPane, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 0.57f));

            root.addView(split, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        } else {
            root.addView(listView, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        }

        setContentView(root);
        updateCategoryStyles();
        if (listView != null) ThemeHelper.animateFadeIn(listView, 200);
        updateBanner();
        if (!Prefs.isWelcomeShown(this)) {
            showOnceWelcomeDialog();
        }
    }

    private void selectAppInPane(AppItem app) {
        if (detailPanel == null || detailContentView == null) return;
        selectedApp = app;
        if (app == null) {
            detailContentView.setVisibility(View.GONE);
            if (detailEmptyView != null) detailEmptyView.setVisibility(View.VISIBLE);
            return;
        }
        if (detailEmptyView != null) detailEmptyView.setVisibility(View.GONE);
        detailContentView.setVisibility(View.VISIBLE);
        detailPanel.bind(app);
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private LinearLayout makeCategoryTab(Button btn, View ind, String label, final int catIdx, boolean smallW) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        btn.setText(label);
        btn.setTextSize(smallW ? 11 : 13);
        btn.setPadding(ThemeHelper.dp(this, 2), 0, ThemeHelper.dp(this, 2), 0);
        btn.setSingleLine(true);
        btn.setMinHeight(0);
        btn.setMinimumHeight(0);
        btn.setBackgroundColor(Color.TRANSPARENT);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchSection(catIdx);
            }
        });
        col.addView(btn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, ThemeHelper.dp(this, smallW ? 36 : 40)));
        col.addView(ind, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, ThemeHelper.dp(this, 3)));
        return col;
    }

    private void switchSection(int catIdx) {
        onlyInstalled = false;
        currentCategory = catIdx;
        activeCategoryUrl = null;
        activeCategoryName = null;
        updateCategoryStyles();
        if (listView != null) ThemeHelper.animateFadeIn(listView, 200);

        if (catIdx == CAT_ALL) {
            loadCatalog();
            return;
        }
        if (catIdx == CAT_APPS) {
            String target = (appsSectionUrl != null && appsSectionUrl.length() > 0)
                    ? appsSectionUrl : findSectionCategoryUrl(CAT_APPS);
            if (target != null && target.length() > 0) {
                loadServerBrowse(null, target, true, false);
            } else {
                loadCatalog();
            }
            return;
        }
        if (catIdx == CAT_GAMES) {
            String target = (gamesSectionUrl != null && gamesSectionUrl.length() > 0)
                    ? gamesSectionUrl : findSectionCategoryUrl(CAT_GAMES);
            if (target == null || target.length() == 0) {
                target = "browse?cat=games";
            }
            loadServerBrowse(null, target, true, true);
        }
    }

    private String findSectionCategoryUrl(int catIdx) {
        for (ApiClient.ServerCategory c : serverCategories) {
            String nm = c.name != null ? c.name.toLowerCase() : "";
            String du = c.dataUrl != null ? c.dataUrl.toLowerCase() : "";
            boolean isGame = nm.contains("game") || nm.contains("игр") || du.contains("cat=games") || du.contains("sec=games");
            if (catIdx == CAT_GAMES && isGame) return c.dataUrl;
            if (catIdx == CAT_APPS && !isGame && (nm.contains("app") || nm.contains("прилож")
                    || du.contains("cat=apps") || du.contains("cat=application"))) {
                return c.dataUrl;
            }
        }
        return null;
    }

    private void refreshCurrentView() {
        forceRefresh = true;
        if (showingRemoteSearch && searchQuery.length() >= 2) {
            searchRemote(searchQuery);
        } else if (activeTabUrl != null && activeTabUrl.length() > 0 && activeCategoryUrl == null) {
            loadServerTab(activeTabUrl, false);
        } else if (activeCategoryUrl != null && activeCategoryUrl.length() > 0) {
            loadServerBrowse(activeCategoryName, activeCategoryUrl, false, false);
        } else if (lastRequestedUrl != null && lastRequestedUrl.length() > 0 && currentCategory != CAT_ALL) {
            loadServerBrowse(null, lastRequestedUrl, true, false);
        } else {
            loadCatalog();
        }
    }

    private void updateCategoryStyles() {
        int accent = ThemeHelper.accentColor(this);
        styleCat(catAllBtn, catAllInd, !onlyInstalled && currentCategory == CAT_ALL, accent);
        styleCat(catAppsBtn, catAppsInd, !onlyInstalled && currentCategory == CAT_APPS, accent);
        styleCat(catGamesBtn, catGamesInd, !onlyInstalled && currentCategory == CAT_GAMES, accent);
    }

    @SuppressWarnings("deprecation")
    private void styleCat(Button b, View ind, boolean active, int accent) {
        boolean isLight = ThemeHelper.isLightTheme(this);
        b.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
        b.setShadowLayer(0f, 0f, 0f, 0);
        if (active) {
            b.setBackgroundColor(accent);
            b.setTextColor(Color.WHITE);
            int dr = Math.max(0, (int) (Color.red(accent) * 0.62f));
            int dg = Math.max(0, (int) (Color.green(accent) * 0.62f));
            int db = Math.max(0, (int) (Color.blue(accent) * 0.62f));
            ind.setBackgroundColor(Color.rgb(dr, dg, db));
        } else {
            b.setBackgroundColor(Color.TRANSPARENT);
            b.setTextColor(isLight ? Color.parseColor("#52585E") : Color.parseColor("#9299A0"));
            ind.setBackgroundColor(Color.TRANSPARENT);
        }
    }

    private void showCategoriesDialog() {
        if (serverCategories.isEmpty()) {
            Dialogs.showErrorWithRetry(this,
                    Strings.tabCategories(this),
                    Strings.t(this, "Сервер не передал список категорий. Попробуйте обновить каталог.",
                            "The server did not provide any categories. Try refreshing the catalog."),
                    new Runnable() {
                        @Override
                        public void run() {
                            loadCatalog();
                        }
                    });
            return;
        }
        showSortAndCategoriesMenu(true);
    }

    private void showSortDialog() {
        showSortAndCategoriesMenu(false);
    }

    private void showSortAndCategoriesMenu(boolean categoriesOnly) {
        Intent i = new Intent(this, SortCategoriesActivity.class);
        i.putExtra(SortCategoriesActivity.EXTRA_CATEGORIES_ONLY, categoriesOnly);
        i.putExtra(SortCategoriesActivity.EXTRA_CURRENT_SORT, currentSort);
        i.putExtra(SortCategoriesActivity.EXTRA_ONLY_INSTALLED, onlyInstalled);
        i.putExtra(SortCategoriesActivity.EXTRA_ACTIVE_CAT_URL, activeCategoryUrl);
        i.putExtra(SortCategoriesActivity.EXTRA_ACTIVE_TAB_URL, activeTabUrl);
        i.putExtra(SortCategoriesActivity.EXTRA_SERVER_CATEGORIES, serverCategories);
        i.putExtra(SortCategoriesActivity.EXTRA_SERVER_TABS, serverTabs);
        startActivityForResult(i, REQ_SORT_CATEGORIES);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void updateBannerDots(int active) {
        if (bannerDots == null) return;
        int n = bannerDots.getChildCount();
        for (int i = 0; i < n; i++) {
            View dot = bannerDots.getChildAt(i);
            dot.setBackgroundColor(i == active ? ThemeHelper.bannerBorderColor(this) : 0x55888888);
        }
    }

    private void updateBanner() {
        if (bannerTrack == null || !Prefs.isShowBanner(this)) return;
        bannerTrack.removeAllViews();
        if (bannerDots != null) bannerDots.removeAllViews();

        int resId = getResources().getIdentifier("baner", "drawable", getPackageName());
        File customBanner = Prefs.getCustomBannerFile(this);
        if (customBanner.exists()) {
            Bitmap b = null;
            try {
                b = BitmapFactory.decodeFile(customBanner.getAbsolutePath());
            } catch (Throwable ignored) {}
            if (b != null) {
                ImageView iv = new ImageView(this);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setImageBitmap(b);
                bannerTrack.addView(iv, new LinearLayout.LayoutParams(bannerW, bannerH));
                if (bannerDots != null) bannerDots.setVisibility(View.GONE);
                return;
            }
        }

        ArrayList<ApiClient.BannerItem> rawItems = new ArrayList<ApiClient.BannerItem>(bannerItems);
        if (rawItems.isEmpty()) {
            for (String u : bannerUrls) {
                rawItems.add(new ApiClient.BannerItem(u, "", "", null));
            }
            if (rawItems.isEmpty() && bannerUrl != null && bannerUrl.length() > 0) {
                rawItems.add(new ApiClient.BannerItem(bannerUrl, "", "", null));
            }
        }

        ArrayList<ApiClient.BannerItem> items = new ArrayList<ApiClient.BannerItem>();
        // Always show our Bugdroid-with-ship banner first
        if (resId != 0) {
            items.add(new ApiClient.BannerItem("", Prefs.getCustomTitle(this), "", null));
        }
        for (ApiClient.BannerItem bi : rawItems) {
            String lowUrl = bi.imageUrl != null ? bi.imageUrl.toLowerCase(java.util.Locale.US) : "";
            String lowTitle = bi.title != null ? bi.title.toLowerCase(java.util.Locale.US) : "";
            String lowPkg = (bi.targetApp != null && bi.targetApp.packageName != null)
                    ? bi.targetApp.packageName.toLowerCase(java.util.Locale.US) : "";
            if (lowUrl.contains("notpipe") || lowTitle.contains("notpipe") || lowPkg.contains("notpipe")
                    || lowUrl.endsWith("/media/games.png")) {
                continue;
            }
            items.add(bi);
        }

        if (items.isEmpty()) {
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            final ApiClient.BannerItem bi = items.get(i);
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            if (bi.imageUrl != null && bi.imageUrl.length() > 0) {
                ImageLoader.get(this).load(bi.imageUrl, iv, resId);
                iv.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        handleBannerClick(bi);
                    }
                });
            } else if (resId != 0) {
                iv.setImageResource(resId);
                iv.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(new Intent(MainActivity.this, AboutActivity.class));
                    }
                });
            }
            bannerTrack.addView(iv, new LinearLayout.LayoutParams(bannerW, bannerH));
        }
        if (bannerDots != null) {
            if (items.size() > 1) {
                bannerDots.setVisibility(View.VISIBLE);
                int dotSz = ThemeHelper.dp(this, 6);
                int dotM = ThemeHelper.dp(this, 3);
                for (int i = 0; i < items.size(); i++) {
                    View dot = new View(this);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dotSz, dotSz);
                    lp.setMargins(dotM, 0, dotM, 0);
                    bannerDots.addView(dot, lp);
                }
                updateBannerDots(0);
            } else {
                bannerDots.setVisibility(View.GONE);
            }
        }
    }

    private void handleBannerClick(ApiClient.BannerItem bi) {
        if (bi == null) return;
        if (bi.targetApp != null) {
            if (ThemeHelper.isTwoPane(this) && detailPanel != null) {
                selectAppInPane(bi.targetApp);
            } else {
                Intent i = new Intent(this, AppDetailActivity.class);
                i.putExtra(AppDetailActivity.EXTRA_APP, bi.targetApp);
                startActivity(i);
            }
            return;
        }
        if (bi.targetUrl != null && bi.targetUrl.length() > 0) {
            String low = bi.targetUrl.toLowerCase();
            if (low.contains("cat=games") || low.contains("sec=games")) {
                gamesSectionUrl = bi.targetUrl;
                switchSection(CAT_GAMES);
            } else if (low.contains("cat=apps")) {
                appsSectionUrl = bi.targetUrl;
                switchSection(CAT_APPS);
            } else {
                String label = (bi.title != null && bi.title.length() > 0)
                        ? bi.title : Strings.t(this, "Подборка", "Featured");
                loadServerBrowse(label, bi.targetUrl, false, false);
            }
        }
    }

    private void setLoadingVisible(boolean visible, String msg) {
        if (loadingCard == null) return;
        if (visible) {
            if (loadingCardText != null && msg != null) loadingCardText.setText(msg);
            loadingCard.setVisibility(View.VISIBLE);
            if (statusBar != null) statusBar.setVisibility(View.GONE);
        } else {
            loadingCard.setVisibility(View.GONE);
        }
    }

    private void searchRemote(final String q) {
        final String url = Prefs.getServerUrl(this);
        final String queryLow = q.toLowerCase();
        final int seq = requestSeq.incrementAndGet();
        setLoadingVisible(true, Strings.t(this, "Поиск на сервере: ", "Searching server: ") + q + "...");

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final ApiClient.SearchResult res = FdfeClient.searchDetailed(MainActivity.this, url, q);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || seq != requestSeq.get() || !queryLow.equals(searchQuery)) return;
                            setLoadingVisible(false, null);
                            showingRemoteSearch = true;
                            searchApps.clear();
                            searchApps.addAll(res.apps);
                            searchNextPageUrl = res.nextPageUrl;
                            suggestedSearchQuery = (res.suggestedQuery != null && !res.suggestedQuery.equalsIgnoreCase(q))
                                    ? res.suggestedQuery : null;
                            applyFilters();
                            if (suggestedSearchQuery != null) {
                                statusBar.setVisibility(View.VISIBLE);
                                statusBar.setText(Strings.t(MainActivity.this,
                                        "Возможно, вы имели в виду: " + suggestedSearchQuery + " (нажмите)",
                                        "Did you mean: " + suggestedSearchQuery + " (tap)"));
                            }
                        }
                    });
                } catch (final Exception e) {
                    android.util.Log.e("InDEXApps", "Remote search failed", e);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || seq != requestSeq.get()) return;
                            setLoadingVisible(false, null);
                            Dialogs.showErrorWithRetry(MainActivity.this,
                                    Strings.t(MainActivity.this, "Ошибка поиска", "Search Error"),
                                    FdfeClient.describeError(MainActivity.this, e),
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            searchRemote(q);
                                        }
                                    });
                            applyFilters();
                        }
                    });
                }
            }
        }).start();
    }

    private boolean forceRefresh = false;

    private String cacheKey(String rel) {
        return Prefs.getServerUrl(this) + "|" + rel;
    }

    private void handleCatalogResult(ApiClient.CatalogResult res) {
        homeSectionUrl = res.homeSectionUrl;
        if (res.appsSectionUrl != null && res.appsSectionUrl.length() > 0) {
            appsSectionUrl = res.appsSectionUrl;
        }
        if (res.gamesSectionUrl != null && res.gamesSectionUrl.length() > 0) {
            gamesSectionUrl = res.gamesSectionUrl;
        }
        applyServerCatalogResult(res, null, null, true);
        checkDeepLink();

        // Open the user's default startup section (Apps or Games) once
        if (!initialSectionApplied) {
            initialSectionApplied = true;
            if (currentCategory == CAT_GAMES) {
                switchSection(CAT_GAMES);
                return;
            } else if (currentCategory == CAT_APPS && appsSectionUrl != null
                    && !appsSectionUrl.equals(homeSectionUrl)) {
                switchSection(CAT_APPS);
                return;
            }
        }
    }

    private void loadCatalog() {
        final int seq = requestSeq.incrementAndGet();
        lastRequestedUrl = null;
        final String url = Prefs.getServerUrl(this);
        final String key = cacheKey("catalog");
        final boolean force = forceRefresh;
        forceRefresh = false;

        CatalogCache.Entry cached = CatalogCache.get(this, key);
        if (cached != null) {
            setLoadingVisible(false, null);
            handleCatalogResult(cached.data);
            statusBar.setVisibility(View.GONE);
            if (cached.isFresh() && !force) return;
        } else if (allApps.isEmpty()) {
            setLoadingVisible(true, Strings.loadingCatalog(this));
        }
        final boolean hadCache = cached != null;

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final ApiClient.CatalogResult res = ApiClient.fetchCatalog(MainActivity.this, url);
                    CatalogCache.put(MainActivity.this, key, res);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || seq != requestSeq.get()) return;
                            setLoadingVisible(false, null);
                            if (hadCache) {
                                // refresh quietly: keep what the user sees, only swap the data
                                applyServerCatalogResult(res, null, null, true);
                            } else {
                                handleCatalogResult(res);
                            }
                        }
                    });
                } catch (final Exception e) {
                    android.util.Log.e("InDEXApps", "Catalog load failed", e);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || seq != requestSeq.get()) return;
                            setLoadingVisible(false, null);
                            if (hadCache) return; // stale data is on screen, stay silent
                            String err = FdfeClient.describeError(MainActivity.this, e);
                            statusBar.setVisibility(View.VISIBLE);
                            statusBar.setText(err + "\n" + Strings.t(MainActivity.this,
                                    "Нажмите, чтобы повторить.", "Tap to retry."));
                            Dialogs.showNetworkError(MainActivity.this,
                                    Strings.t(MainActivity.this, "Ошибка загрузки каталога", "Catalog Load Error"),
                                    err,
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            loadCatalog();
                                        }
                                    },
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            menuCallback.onSettings();
                                        }
                                    });
                        }
                    });
                }
            }
        }).start();
    }

    private void loadServerBrowse(final String catName, final String dataUrl,
                                  final boolean replaceCategories, final boolean fallbackLocalOnError) {
        final int seq = requestSeq.incrementAndGet();
        lastRequestedUrl = dataUrl;
        activeCategoryUrl = catName != null ? dataUrl : null;
        activeCategoryName = catName;
        nextPageUrl = null;
        loadingNextPage = false;
        final String key = cacheKey(dataUrl);
        final boolean force = forceRefresh;
        forceRefresh = false;

        CatalogCache.Entry cached = CatalogCache.get(this, key);
        if (cached != null) {
            setLoadingVisible(false, null);
            applyServerCatalogResult(cached.data, catName, catName != null ? dataUrl : null, replaceCategories);
            if (listView != null) listView.setSelection(0);
            statusBar.setVisibility(View.GONE);
            if (cached.isFresh() && !force) return;
        } else {
            setLoadingVisible(true, catName != null
                    ? (Strings.t(this, "Загрузка: ", "Loading: ") + catName + "...")
                    : Strings.loadingCatalog(this));
        }
        final boolean hadCache = cached != null;

        final String base = Prefs.getServerUrl(this);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final ApiClient.CatalogResult res = FdfeClient.fetchBrowseOrList(MainActivity.this, base, dataUrl);
                    CatalogCache.put(MainActivity.this, key, res);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || seq != requestSeq.get()) return;
                            setLoadingVisible(false, null);
                            applyServerCatalogResult(res, catName, catName != null ? dataUrl : null, replaceCategories);
                            if (!hadCache && listView != null) listView.setSelection(0);
                        }
                    });
                } catch (final Exception e) {
                    android.util.Log.e("InDEXApps", "Section load failed: " + dataUrl, e);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || seq != requestSeq.get()) return;
                            setLoadingVisible(false, null);
                            if (hadCache) return;
                            if (fallbackLocalOnError && !allApps.isEmpty()) {
                                statusBar.setVisibility(View.GONE);
                                applyFilters();
                                return;
                            }
                            String err = FdfeClient.describeError(MainActivity.this, e);
                            statusBar.setVisibility(View.VISIBLE);
                            statusBar.setText(err + "\n" + Strings.t(MainActivity.this,
                                    "Нажмите для повтора.", "Tap to retry."));
                            Dialogs.showErrorWithRetry(MainActivity.this,
                                    Strings.t(MainActivity.this, "Ошибка загрузки раздела", "Section Load Error"),
                                    err,
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            loadServerBrowse(catName, dataUrl, replaceCategories, fallbackLocalOnError);
                                        }
                                    });
                        }
                    });
                }
            }
        }).start();
    }

    private void applyTabResult(ApiClient.CatalogResult res, boolean scrollToTop) {
        nextPageUrl = res.nextPageUrl;
        allApps.clear();
        allApps.addAll(res.apps);
        if (res.bannerItems != null && !res.bannerItems.isEmpty()) {
            bannerItems.clear();
            bannerItems.addAll(res.bannerItems);
            bannerUrls.clear();
            bannerUrls.addAll(res.bannerUrls);
            bannerUrl = res.bannerUrl;
            updateBanner();
        }
        updateFooterVisibility();
        applyFilters();
        if (scrollToTop && listView != null) listView.setSelection(0);
    }

    private void loadServerTab(final String tabUrl, final boolean scrollToTop) {
        if (tabUrl == null || tabUrl.length() == 0) return;
        final int seq = requestSeq.incrementAndGet();
        activeTabUrl = tabUrl;
        nextPageUrl = null;
        loadingNextPage = false;
        final String key = cacheKey("tab|" + tabUrl);
        final boolean force = forceRefresh;
        forceRefresh = false;

        CatalogCache.Entry cached = CatalogCache.get(this, key);
        if (cached != null) {
            setLoadingVisible(false, null);
            applyTabResult(cached.data, scrollToTop);
            statusBar.setVisibility(View.GONE);
            if (cached.isFresh() && !force) return;
        } else {
            setLoadingVisible(true, Strings.loadingCatalog(this));
        }
        final boolean hadCache = cached != null;

        final String base = Prefs.getServerUrl(this);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final ApiClient.CatalogResult res = FdfeClient.fetchTabList(MainActivity.this, base, tabUrl);
                    CatalogCache.put(MainActivity.this, key, res);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || seq != requestSeq.get()) return;
                            setLoadingVisible(false, null);
                            applyTabResult(res, scrollToTop && !hadCache);
                        }
                    });
                } catch (final Exception e) {
                    android.util.Log.e("InDEXApps", "Tab load failed: " + tabUrl, e);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || seq != requestSeq.get()) return;
                            setLoadingVisible(false, null);
                            if (hadCache) return;
                            String err = FdfeClient.describeError(MainActivity.this, e);
                            statusBar.setVisibility(View.VISIBLE);
                            statusBar.setText(err + "\n" + Strings.t(MainActivity.this,
                                    "Нажмите для повтора.", "Tap to retry."));
                            Dialogs.showErrorWithRetry(MainActivity.this,
                                    Strings.t(MainActivity.this, "Ошибка загрузки вкладки", "Tab Load Error"),
                                    err,
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            loadServerTab(tabUrl, scrollToTop);
                                        }
                                    });
                        }
                    });
                }
            }
        }).start();
    }

    private void applyServerCatalogResult(ApiClient.CatalogResult res, String catName, String catUrl, boolean replaceCategories) {
        activeCategoryName = catName;
        activeCategoryUrl = catUrl;
        nextPageUrl = res.nextPageUrl;
        loadingNextPage = false;

        allApps.clear();
        allApps.addAll(res.apps);

        if (replaceCategories && res.categories != null && !res.categories.isEmpty()) {
            serverCategories.clear();
            serverCategories.addAll(res.categories);
        }

        if (res.tabs != null && !res.tabs.isEmpty()) {
            serverTabs.clear();
            serverTabs.addAll(res.tabs);
            activeTabUrl = (res.activeTabUrl != null && res.activeTabUrl.length() > 0)
                    ? res.activeTabUrl : serverTabs.get(0).browseUrl;
        } else if (replaceCategories || catUrl != null) {
            serverTabs.clear();
            activeTabUrl = null;
        }

        if (res.bannerItems != null && !res.bannerItems.isEmpty()) {
            bannerItems.clear();
            bannerItems.addAll(res.bannerItems);
            bannerUrls.clear();
            bannerUrls.addAll(res.bannerUrls);
            bannerUrl = res.bannerUrl;
            updateBanner();
        }

        updateFooterVisibility();
        applyFilters();
    }

    private void loadNextPage() {
        final boolean forSearch = showingRemoteSearch;
        final String pageUrl = forSearch ? searchNextPageUrl : nextPageUrl;
        if (pageUrl == null || pageUrl.length() == 0) return;

        final int seq = requestSeq.get();
        loadingNextPage = true;
        if (loadMoreFooter != null) {
            loadMoreFooter.setVisibility(View.VISIBLE);
            loadMoreFooter.setText(Strings.t(this, "Загрузка ещё...", "Loading more..."));
        }

        final String base = Prefs.getServerUrl(this);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final ApiClient.CatalogResult res = FdfeClient.fetchBrowseOrList(MainActivity.this, base, pageUrl);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            loadingNextPage = false;
                            if (isFinishing() || seq != requestSeq.get()) return;
                            String next = (res.nextPageUrl != null && !res.nextPageUrl.equals(pageUrl)) ? res.nextPageUrl : null;
                            ArrayList<AppItem> targetList = forSearch ? searchApps : allApps;
                            if (forSearch) searchNextPageUrl = next;
                            else nextPageUrl = next;

                            int added = 0;
                            for (AppItem item : res.apps) {
                                boolean exists = false;
                                for (AppItem a : targetList) {
                                    if (item.packageName != null && item.packageName.equals(a.packageName)) {
                                        exists = true;
                                        break;
                                    }
                                }
                                if (!exists) {
                                    targetList.add(item);
                                    added++;
                                }
                            }
                            if (added == 0) {
                                if (forSearch) searchNextPageUrl = null;
                                else nextPageUrl = null;
                            }
                            updateFooterVisibility();
                            applyFilters();
                        }
                    });
                } catch (final Exception e) {
                    android.util.Log.e("InDEXApps", "Next page load failed", e);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            loadingNextPage = false;
                            if (isFinishing()) return;
                            if (loadMoreFooter != null) {
                                loadMoreFooter.setVisibility(View.VISIBLE);
                                loadMoreFooter.setText(Strings.t(MainActivity.this,
                                        "Загрузить ещё (повтор)", "Load more (retry)"));
                            }
                            Dialogs.showErrorWithRetry(MainActivity.this,
                                    Strings.t(MainActivity.this, "Ошибка загрузки страницы", "Page Load Error"),
                                    FdfeClient.describeError(MainActivity.this, e),
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            loadNextPage();
                                        }
                                    });
                        }
                    });
                }
            }
        }).start();
    }

    private void updateFooterVisibility() {
        if (loadMoreFooter == null) return;
        String activeNext = showingRemoteSearch ? searchNextPageUrl : nextPageUrl;
        if (!onlyInstalled && activeNext != null && activeNext.length() > 0) {
            loadMoreFooter.setVisibility(View.VISIBLE);
            loadMoreFooter.setText(loadingNextPage
                    ? Strings.t(this, "Загрузка ещё...", "Loading more...")
                    : Strings.t(this, "Загрузить ещё", "Load more"));
        } else {
            loadMoreFooter.setVisibility(View.GONE);
        }
    }

    private void showOnceWelcomeDialog() {
        Prefs.setWelcomeShown(this, true);
        new AlertDialog.Builder(this)
                .setTitle(Strings.t(this, "Аккаунт InDEX Apps", "InDEX Apps Account"))
                .setMessage(Strings.t(this,
                        "Создайте аккаунт или войдите в существующий, чтобы оставлять отзывы, сохранять профиль и просматривать свои приложения в InDEX Dev.",
                        "Create an account or sign in to post reviews, sync your profile, and view your apps in InDEX Dev."))
                .setPositiveButton(Strings.t(this, "Создать / Войти", "Create / Sign In"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        AccountHelper.showAccountDialog(MainActivity.this, null);
                    }
                })
                .setNegativeButton(Strings.t(this, "Позже", "Later"), null)
                .show();
    }

    private void checkDeepLink() {
        Intent intent = getIntent();
        if (intent == null) return;
        String openId = intent.getStringExtra("open_app_id");
        if ((openId == null || openId.length() == 0) && intent.getData() != null) {
            try {
                openId = intent.getData().getQueryParameter("id");
            } catch (Exception ignored) {}
        }
        if (openId == null || openId.length() == 0) return;
        intent.removeExtra("open_app_id");
        intent.setData(null);

        for (AppItem a : allApps) {
            if (openId.equals(a.id) || openId.equals(a.packageName)) {
                Intent i = new Intent(this, AppDetailActivity.class);
                i.putExtra(AppDetailActivity.EXTRA_APP, a);
                startActivity(i);
                return;
            }
        }
        final String pkg = openId;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final AppItem item = FdfeClient.fetchDetails(MainActivity.this, Prefs.getServerUrl(MainActivity.this), pkg);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing()) return;
                            if (item != null) {
                                Intent i = new Intent(MainActivity.this, AppDetailActivity.class);
                                i.putExtra(AppDetailActivity.EXTRA_APP, item);
                                startActivity(i);
                            } else {
                                Dialogs.showError(MainActivity.this,
                                        Strings.t(MainActivity.this, "Не найдено", "Not Found"),
                                        Strings.t(MainActivity.this, "Приложение не найдено: ", "App not found: ") + pkg);
                            }
                        }
                    });
                } catch (final Exception e) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing()) return;
                            Dialogs.showError(MainActivity.this,
                                    Strings.t(MainActivity.this, "Ошибка открытия ссылки", "Link Error"),
                                    FdfeClient.describeError(MainActivity.this, e));
                        }
                    });
                }
            }
        }).start();
    }

    private void applyFilters() {
        visibleApps.clear();
        boolean hideIncompat = Prefs.isHideIncompatible(this);
        ArrayList<AppItem> source = showingRemoteSearch ? searchApps : allApps;

        for (AppItem a : source) {
            if (a == null || a.packageName == null || a.packageName.trim().length() == 0) continue;
            if ("notworked".equalsIgnoreCase(a.rawCategory) || "not_worked".equalsIgnoreCase(a.rawCategory)) {
                continue;
            }
            if (hideIncompat && !PackageHelper.isCompatible(a)) continue;
            if (onlyInstalled && PackageHelper.getInstallStatus(this, a) == PackageHelper.STATUS_NOT_INSTALLED) {
                continue;
            }
            if (!showingRemoteSearch && searchQuery.length() > 0) {
                String hay = ((a.name != null ? a.name : "") + " "
                        + (a.developer != null ? a.developer : "") + " "
                        + (a.packageName != null ? a.packageName : "") + " "
                        + (a.category != null ? a.category : "") + " "
                        + a.getSummary(this)).toLowerCase();
                if (!hay.contains(searchQuery)) continue;
            }
            visibleApps.add(a);
        }

        if (currentSort != SORT_SERVER) {
            Collections.sort(visibleApps, new Comparator<AppItem>() {
                private String s(String v) { return v != null ? v : ""; }

                @Override
                public int compare(AppItem a, AppItem b) {
                    switch (currentSort) {
                        case SORT_NAME_ASC:
                            return s(a.name).compareToIgnoreCase(s(b.name));
                        case SORT_NAME_DESC:
                            return s(b.name).compareToIgnoreCase(s(a.name));
                        case SORT_RATING_DESC:
                            return Float.compare(b.starRating, a.starRating);
                        case SORT_SIZE_ASC:
                            return Long.valueOf(a.sizeBytes).compareTo(b.sizeBytes);
                        case SORT_SIZE_DESC:
                            return Long.valueOf(b.sizeBytes).compareTo(a.sizeBytes);
                        case SORT_NEWEST:
                            return s(b.updatedAt).compareTo(s(a.updatedAt));
                        case SORT_MIN_SDK:
                            return Integer.valueOf(a.minSdk).compareTo(b.minSdk);
                        default:
                            return 0;
                    }
                }
            });
        }

        if (statusBar != null) {
            if (visibleApps.isEmpty()) {
                statusBar.setVisibility(View.VISIBLE);
                statusBar.setText(Strings.emptyList(this));
            } else if (suggestedSearchQuery == null) {
                statusBar.setVisibility(View.GONE);
            }
        }
        updateFooterVisibility();
        if (detailPanel != null) {
            if (visibleApps.isEmpty()) {
                selectAppInPane(null);
            } else if (selectedApp != null && visibleApps.contains(selectedApp)) {
                if (detailPanel.getApp() != selectedApp) {
                    selectAppInPane(selectedApp);
                }
            } else {
                selectAppInPane(visibleApps.get(0));
            }
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private static class RowHolder {
        ImageView icon;
        TextView name;
        TextView sub;
        TextView warn;
        Button actionBtn;
        int btnStyleTag; // 0=unset, 1=neutral, 2=accent
    }

    private class StoreAdapter extends BaseAdapter {
        private final LayoutInflater inflater = LayoutInflater.from(MainActivity.this);

        @Override
        public int getCount() {
            return visibleApps.size();
        }

        @Override
        public Object getItem(int position) {
            return visibleApps.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final AppItem app = visibleApps.get(position);
            RowHolder h;
            View v = convertView;
            boolean isOrig = ThemeHelper.isOriginal(MainActivity.this);
            boolean compactScreen = ThemeHelper.isSmallWidth(MainActivity.this) || ThemeHelper.isTwoPane(MainActivity.this);
            int vPad = ThemeHelper.dp(MainActivity.this, Prefs.isCompactRows(MainActivity.this) ? 5 : (compactScreen ? 8 : 10));
            int hPad = ThemeHelper.dp(MainActivity.this, compactScreen ? 8 : 12);

            if (v == null) {
                v = inflater.inflate(R.layout.row_app, parent, false);
                h = new RowHolder();
                h.icon = (ImageView) v.findViewById(R.id.app_icon);
                h.name = (TextView) v.findViewById(R.id.app_name);
                h.sub = (TextView) v.findViewById(R.id.app_sub);
                h.warn = (TextView) v.findViewById(R.id.app_warn);
                h.actionBtn = (Button) v.findViewById(R.id.app_action_btn);
                if (compactScreen) {
                    h.actionBtn.setMinWidth(ThemeHelper.dp(MainActivity.this, 74));
                    int bp = ThemeHelper.dp(MainActivity.this, 10);
                    h.actionBtn.setPadding(bp, 0, bp, 0);
                }
                if (isOrig) {
                    ThemeHelper.styleOriginalRow(MainActivity.this, v);
                }
                v.setPadding(hPad, vPad, hPad, vPad);
                v.setTag(h);
            } else {
                h = (RowHolder) v.getTag();
            }

            boolean rowSelected = (detailPanel != null && selectedApp == app);
            if (detailPanel != null) {
                if (rowSelected) {
                    ThemeHelper.styleTileCard(MainActivity.this, v, true);
                    h.actionBtn.setVisibility(View.GONE);
                } else {
                    if (isOrig) {
                        ThemeHelper.styleOriginalRow(MainActivity.this, v);
                    } else {
                        v.setBackgroundColor(Color.TRANSPARENT);
                    }
                    h.actionBtn.setVisibility(View.VISIBLE);
                }
                v.setPadding(hPad, vPad, hPad, vPad);
            } else {
                h.actionBtn.setVisibility(View.VISIBLE);
            }

            boolean isLight = ThemeHelper.isLightTheme(MainActivity.this);
            h.name.setTextColor(rowSelected
                    ? Color.parseColor("#F4F6F4")
                    : (isLight ? Color.parseColor("#1A1E22") : Color.parseColor("#EAECEF")));
            h.sub.setTextColor(rowSelected
                    ? Color.parseColor("#DCE3DC")
                    : (isLight ? Color.parseColor("#5C636A") : Color.parseColor("#9AA0A6")));

            int iconDp = Prefs.getListIconSizeDp(MainActivity.this);
            if (compactScreen && iconDp > 36) {
                iconDp = 36;
            }
            int iconPx = ThemeHelper.dp(MainActivity.this, iconDp);
            ViewGroup.LayoutParams ilp = h.icon.getLayoutParams();
            if (ilp.width != iconPx || ilp.height != iconPx) {
                ilp.width = iconPx;
                ilp.height = iconPx;
                h.icon.setLayoutParams(ilp);
            }
            ImageLoader.get(MainActivity.this).load(app.iconUrl, h.icon, R.drawable.ic_launcher);

            h.name.setText(app.name);
            boolean showDev = Prefs.isShowDevInList(MainActivity.this);
            boolean showMeta = Prefs.isShowMetaInList(MainActivity.this);
            if (showDev || showMeta) {
                h.sub.setVisibility(View.VISIBLE);
                StringBuilder sb = new StringBuilder();
                if (showDev) {
                    String devText = (app.developer != null && app.developer.length() > 0) ? app.developer : app.category;
                    if (devText != null && devText.length() > 0) sb.append(devText);
                }
                if (showMeta) {
                    if (app.starRating > 0f) {
                        if (sb.length() > 0) sb.append("  •  ");
                        sb.append("★ ").append(String.format(java.util.Locale.US, "%.1f", app.starRating));
                    }
                    if (app.versionName != null && app.versionName.length() > 0) {
                        if (sb.length() > 0) sb.append("  •  ");
                        sb.append("v").append(app.versionName);
                    }
                    if (app.sizeBytes > 0) {
                        if (sb.length() > 0) sb.append("  •  ");
                        sb.append(app.formatSize());
                    }
                }
                h.sub.setText(sb.toString());
            } else {
                h.sub.setVisibility(View.GONE);
            }

            if (!PackageHelper.isCompatible(app)) {
                h.warn.setVisibility(View.VISIBLE);
                h.warn.setText("Android " + AppItem.sdkToAndroidVersion(app.minSdk) + "+");
            } else {
                h.warn.setVisibility(View.GONE);
            }

            String dlKey = (app.id != null && app.id.length() > 0) ? app.id : app.packageName;
            Integer pct = DownloadService.getProgress(dlKey);
            int st = PackageHelper.getInstallStatus(MainActivity.this, app);

            if (pct != null) {
                if (h.btnStyleTag != 1) {
                    ThemeHelper.styleOriginalNeutralButton(MainActivity.this, h.actionBtn);
                    h.btnStyleTag = 1;
                }
                h.actionBtn.setText(pct + "%");
                h.actionBtn.setEnabled(false);
            } else if (st == PackageHelper.STATUS_INSTALLED) {
                if (h.btnStyleTag != 1) {
                    ThemeHelper.styleOriginalNeutralButton(MainActivity.this, h.actionBtn);
                    h.btnStyleTag = 1;
                }
                h.actionBtn.setEnabled(true);
                h.actionBtn.setText(Strings.btnOpen(MainActivity.this));
                h.actionBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View btn) {
                        PackageHelper.openApp(MainActivity.this, app.packageName);
                    }
                });
            } else if (st == PackageHelper.STATUS_UPDATE_AVAILABLE) {
                if (h.btnStyleTag != 2) {
                    ThemeHelper.styleOriginalAccentButton(MainActivity.this, h.actionBtn);
                    h.btnStyleTag = 2;
                }
                h.actionBtn.setEnabled(true);
                h.actionBtn.setText(Strings.btnUpdate(MainActivity.this));
                h.actionBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View btn) {
                        startDownloadChecked(app);
                    }
                });
            } else {
                final File cachedApk = DownloadService.getTargetFile(app);
                if (h.btnStyleTag != 2) {
                    ThemeHelper.styleOriginalAccentButton(MainActivity.this, h.actionBtn);
                    h.btnStyleTag = 2;
                }
                h.actionBtn.setEnabled(true);
                if (cachedApk.exists() && cachedApk.length() > 0) {
                    h.actionBtn.setText(Strings.btnInstall(MainActivity.this));
                    h.actionBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View btn) {
                            PackageHelper.installApk(MainActivity.this, cachedApk);
                        }
                    });
                } else {
                    h.actionBtn.setText(Strings.btnDownload(MainActivity.this));
                    h.actionBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View btn) {
                            startDownloadChecked(app);
                        }
                    });
                }
            }
            return v;
        }
    }

    private void startDownloadChecked(AppItem app) {
        if (Prefs.isWifiOnly(this)) {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            NetworkInfo ni = cm != null ? cm.getActiveNetworkInfo() : null;
            if (ni == null || ni.getType() != ConnectivityManager.TYPE_WIFI) {
                Dialogs.showInfo(this,
                        Strings.t(this, "Ограничение загрузки", "Download Restriction"),
                        Strings.t(this, "Загрузка разрешена только по Wi-Fi.\nВы можете изменить это в настройках.",
                                "Downloads are restricted to Wi-Fi only.\nYou can change this in Settings."));
                return;
            }
        }
        DownloadService.startDownload(this, app);
    }
}
