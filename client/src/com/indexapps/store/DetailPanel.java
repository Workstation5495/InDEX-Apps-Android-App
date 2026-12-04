package com.indexapps.store;

import com.indexapps.client.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;

/**
 * Reusable controller for R.layout.activity_detail, shared by AppDetailActivity
 * and MainActivity's Tablet / Landscape two-pane mode.
 */
public class DetailPanel {
    private final Activity act;
    private final View root;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final boolean inlineMode;

    private AppItem app;
    private Button mainBtn;
    private Button uninstallBtn;
    private ProgressBar progressBar;
    private TextView statusText;
    private boolean relatedLoaded = false;
    private boolean moreByLoaded = false;
    private android.app.Dialog fullscreenDialog;
    private ApiClient.AppVersion selectedVersion;
    private final ArrayList<ApiClient.AppVersion> availableVersions = new ArrayList<ApiClient.AppVersion>();

    public void cleanup() {
        mainHandler.removeCallbacksAndMessages(null);
        try {
            if (fullscreenDialog != null && fullscreenDialog.isShowing()) {
                fullscreenDialog.dismiss();
            }
        } catch (Exception ignored) {}
        fullscreenDialog = null;
    }

    public DetailPanel(Activity act, View root, boolean inlineMode) {
        this.act = act;
        this.root = root;
        this.inlineMode = inlineMode;
        this.statusText = (TextView) root.findViewById(R.id.detail_status);
        this.progressBar = (ProgressBar) root.findViewById(R.id.detail_progress);
        this.mainBtn = (Button) root.findViewById(R.id.detail_main_btn);
        this.uninstallBtn = (Button) root.findViewById(R.id.detail_uninstall_btn);
        ThemeHelper.styleOriginalNeutralButton(act, uninstallBtn);
        ThemeHelper.styleOriginalAccentButton(act, mainBtn);
    }

    public AppItem getApp() {
        return app;
    }

    public void bind(final AppItem item) {
        if (item == null) return;
        this.app = item;
        this.relatedLoaded = false;
        this.moreByLoaded = false;

        if (root instanceof ScrollView) {
            ((ScrollView) root).scrollTo(0, 0);
        }

        ImageView icon = (ImageView) root.findViewById(R.id.detail_icon);
        ImageLoader.get(act).load(app.iconUrl, icon, R.drawable.ic_launcher);

        updateHeaderText();

        HorizontalScrollView hsv = (HorizontalScrollView) root.findViewById(R.id.detail_shots_scroll);
        LinearLayout shotsRow = (LinearLayout) root.findViewById(R.id.detail_shots_row);
        shotsRow.removeAllViews();
        hsv.setVisibility(View.GONE);
        renderScreenshots();

        TextView descHdr = (TextView) root.findViewById(R.id.detail_desc_header);
        descHdr.setText(Strings.t(act, "Описание", "Description"));
        if (ThemeHelper.isOriginal(act)) descHdr.setTextColor(ThemeHelper.accentColor(act));
        ((TextView) root.findViewById(R.id.detail_desc)).setText(app.getDescription(act));
        updateInfoBlock();
        renderExtraActions();

        root.findViewById(R.id.detail_changes_header).setVisibility(View.GONE);
        root.findViewById(R.id.detail_changes).setVisibility(View.GONE);
        root.findViewById(R.id.detail_related_header).setVisibility(View.GONE);
        root.findViewById(R.id.detail_related_scroll).setVisibility(View.GONE);
        root.findViewById(R.id.detail_moreby_header).setVisibility(View.GONE);
        root.findViewById(R.id.detail_moreby_scroll).setVisibility(View.GONE);

        TextView revHdr = (TextView) root.findViewById(R.id.detail_reviews_header);
        revHdr.setText(Strings.t(act, "Отзывы", "Reviews"));
        if (ThemeHelper.isOriginal(act)) revHdr.setTextColor(ThemeHelper.accentColor(act));
        Button writeRevBtn = (Button) root.findViewById(R.id.detail_write_review_btn);
        writeRevBtn.setText(Strings.t(act, "Написать отзыв", "Write Review"));
        ThemeHelper.styleOriginalNeutralButton(act, writeRevBtn);
        int hp = ThemeHelper.dp(act, 12);
        writeRevBtn.setPadding(hp, 0, hp, 0);
        writeRevBtn.setMinHeight(ThemeHelper.dp(act, 32));
        writeRevBtn.setMinimumHeight(ThemeHelper.dp(act, 32));
        writeRevBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showWriteReviewDialog();
            }
        });

        refreshActionButtons();
        ThemeHelper.animateSlideUpFade(root, 220);
        selectedVersion = null;
        availableVersions.clear();
        ApiClient.AppVersion curVer = new ApiClient.AppVersion();
        curVer.versionName = (item.versionName != null && item.versionName.length() > 0)
                ? item.versionName : String.valueOf(item.versionCode);
        curVer.versionCode = item.versionCode;
        curVer.minSdk = item.minSdk;
        curVer.isCurrent = true;
        curVer.apkUrl = item.apkUrl;
        ArrayList<ApiClient.AppVersion> initial = new ArrayList<ApiClient.AppVersion>();
        initial.add(curVer);
        bindVersionSpinner(initial);
        fetchFullDetails(item);
        fetchVersions(item);
        fetchReviews(item);
    }

    private static String appKey(AppItem a) {
        if (a == null) return "";
        return (a.id != null && a.id.length() > 0) ? a.id : (a.packageName != null ? a.packageName : "");
    }

    public void onDownloadBroadcast(Intent intent) {
        if (app == null || intent == null) return;
        String id = intent.getStringExtra(DownloadService.EXTRA_APP_ID);
        if (!idEquals(appKey(app), id)) return;
        int pct = intent.getIntExtra(DownloadService.EXTRA_PERCENT, 0);
        int state = intent.getIntExtra(DownloadService.EXTRA_STATE, 0);
        if (state == 0) {
            progressBar.setVisibility(View.VISIBLE);
            progressBar.setProgress(pct);
            mainBtn.setEnabled(false);
            mainBtn.setText(Strings.statusDownloading(act) + " " + pct + "%");
            uninstallBtn.setVisibility(View.VISIBLE);
            uninstallBtn.setEnabled(true);
            uninstallBtn.setText(Strings.t(act, "Отмена", "Cancel"));
            uninstallBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DownloadService.cancelDownload(act, appKey(app));
                    refreshActionButtons();
                }
            });
        } else if (state == 1) {
            progressBar.setVisibility(View.GONE);
            mainBtn.setEnabled(true);
            refreshActionButtons();
        } else if (state == -2) {
            progressBar.setVisibility(View.GONE);
            mainBtn.setEnabled(true);
            refreshActionButtons();
            if (!inlineMode) {
                Toast.makeText(act,
                        Strings.t(act, "Загрузка отменена", "Download cancelled"),
                        Toast.LENGTH_SHORT).show();
            }
        } else {
            progressBar.setVisibility(View.GONE);
            mainBtn.setEnabled(true);
            refreshActionButtons();
            if (!inlineMode) {
                String err = intent.getStringExtra(DownloadService.EXTRA_ERROR);
                Dialogs.showErrorWithRetry(act,
                        Strings.statusDownloadFailed(act),
                        err != null && err.length() > 0 ? err : Strings.t(act,
                                "Не удалось загрузить APK-файл.", "Could not download APK file."),
                        new Runnable() {
                            @Override
                            public void run() {
                                startDownloadChecked();
                            }
                        });
            }
        }
    }

    private static boolean idEquals(String a, String b) {
        return a != null && a.equals(b);
    }

    private void updateHeaderText() {
        ((TextView) root.findViewById(R.id.detail_name)).setText(app.name);
        String catLabel = (app.rawCategory != null && app.rawCategory.length() > 0)
                ? app.rawCategory : app.category;
        ((TextView) root.findViewById(R.id.detail_dev)).setText(
                (app.developer != null && app.developer.length() > 0 ? app.developer + "  •  " : "")
                        + (catLabel != null ? catLabel : ""));
        StringBuilder meta = new StringBuilder();
        if (app.versionName != null && app.versionName.length() > 0) {
            meta.append("v").append(app.versionName);
        }
        if (app.sizeBytes > 0) {
            if (meta.length() > 0) meta.append("  •  ");
            meta.append(app.formatSize());
        }
        if (meta.length() > 0) meta.append("  •  ");
        meta.append("Android ").append(AppItem.sdkToAndroidVersion(app.minSdk)).append("+");
        ((TextView) root.findViewById(R.id.detail_meta)).setText(meta.toString());
    }

    private void updateInfoBlock() {
        StringBuilder sb = new StringBuilder();
        if (app.starRating > 0f) {
            sb.append("★ ").append(String.format(java.util.Locale.US, "%.1f", app.starRating));
            if (app.ratingsCount > 0) sb.append(" (").append(app.ratingsCount).append(")");
            if (app.priceLabel != null && app.priceLabel.length() > 0) sb.append("  •  ").append(app.priceLabel);
            sb.append("\n");
        } else if (app.priceLabel != null && app.priceLabel.length() > 0) {
            sb.append(app.priceLabel).append("\n");
        }
        sb.append(Strings.t(act, "Версия: ", "Version: ")).append(app.versionName);
        if (app.sizeBytes > 0) {
            sb.append("  •  ").append(app.formatSize());
        }
        if (app.numDownloads != null && app.numDownloads.length() > 0) {
            sb.append("\n").append(Strings.t(act, "Установок: ", "Downloads: ")).append(app.numDownloads);
        }
        if (app.updatedAt != null && app.updatedAt.length() > 0) {
            sb.append("\n").append(Strings.t(act, "Обновлено: ", "Updated: ")).append(app.updatedAt);
        }
        ((TextView) root.findViewById(R.id.detail_tech)).setText(sb.toString());
    }

    private void renderExtraActions() {
        LinearLayout row = (LinearLayout) root.findViewById(R.id.detail_extra_actions);
        if (row == null) return;
        row.removeAllViews();

        boolean hasPerms = app.permissions != null && !app.permissions.isEmpty();
        boolean hasWeb = app.developerWebsite != null && app.developerWebsite.trim().length() > 0;
        boolean hasMail = app.developerEmail != null && app.developerEmail.trim().length() > 0;
        if (!hasPerms && !hasWeb && !hasMail) {
            row.setVisibility(View.GONE);
            return;
        }

        row.setVisibility(View.VISIBLE);
        int gap = ThemeHelper.dp(act, 6);
        int hp = ThemeHelper.dp(act, 10);
        int h = ThemeHelper.dp(act, 32);

        if (hasPerms) {
            Button b = new Button(act);
            b.setText(Strings.t(act, "Разрешения (" + app.permissions.size() + ")", "Permissions (" + app.permissions.size() + ")"));
            b.setTextSize(12);
            ThemeHelper.styleOriginalNeutralButton(act, b);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(hp, 0, hp, 0);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showPermissionsDialog();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, h);
            lp.rightMargin = gap;
            row.addView(b, lp);
        }
        if (hasWeb) {
            Button b = new Button(act);
            b.setText(Strings.t(act, "Сайт", "Website"));
            b.setTextSize(12);
            ThemeHelper.styleOriginalNeutralButton(act, b);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(hp, 0, hp, 0);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openExternalUrl(app.developerWebsite);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, h);
            lp.rightMargin = gap;
            row.addView(b, lp);
        }
        if (hasMail) {
            Button b = new Button(act);
            b.setText("Email");
            b.setTextSize(12);
            ThemeHelper.styleOriginalNeutralButton(act, b);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(hp, 0, hp, 0);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openExternalUrl("mailto:" + app.developerEmail.trim());
                }
            });
            row.addView(b, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, h));
        }
    }

    private void showPermissionsDialog() {
        StringBuilder sb = new StringBuilder();
        for (String perm : app.permissions) {
            if (sb.length() > 0) sb.append("\n");
            sb.append("• ").append(perm);
        }
        new AlertDialog.Builder(act)
                .setTitle(Strings.t(act, "Разрешения приложения", "App Permissions"))
                .setMessage(sb.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    private void openExternalUrl(String url) {
        try {
            String u = url.trim();
            if (!u.startsWith("http://") && !u.startsWith("https://") && !u.startsWith("mailto:")) {
                u = "http://" + u;
            }
            act.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
        } catch (Exception e) {
            Dialogs.showError(act,
                    Strings.t(act, "Ошибка ссылки", "Link Error"),
                    Strings.t(act, "Не удалось открыть ссылку:\n", "Could not open link:\n") + url);
        }
    }

    private void renderScreenshots() {
        if (app.screenshots == null || app.screenshots.isEmpty()) return;
        HorizontalScrollView hsv = (HorizontalScrollView) root.findViewById(R.id.detail_shots_scroll);
        LinearLayout row = (LinearLayout) root.findViewById(R.id.detail_shots_row);
        row.removeAllViews();
        hsv.setVisibility(View.VISIBLE);
        int w = ThemeHelper.dp(act, 140);
        int h = ThemeHelper.dp(act, 220);
        for (final String url : app.screenshots) {
            ImageView iv = new ImageView(act);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(w, h);
            ilp.rightMargin = ThemeHelper.dp(act, 8);
            ImageLoader.get(act).load(url, iv, 0);
            iv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showFullscreenScreenshot(url);
                }
            });
            row.addView(iv, ilp);
        }
    }

    private void fetchRelatedSections(final AppItem target) {
        final String base = Prefs.getServerUrl(act);
        if (!relatedLoaded && target.relatedListUrl != null && target.relatedListUrl.length() > 0) {
            relatedLoaded = true;
            final String url = target.relatedListUrl;
            final String title = (target.relatedTitle != null && target.relatedTitle.length() > 0)
                    ? target.relatedTitle : Strings.t(act, "Похожие приложения", "Related Apps");
            loadMiniShelf(target, base, url, title, R.id.detail_related_header, R.id.detail_related_scroll, R.id.detail_related_row);
        }
        if (!moreByLoaded && target.moreByListUrl != null && target.moreByListUrl.length() > 0) {
            moreByLoaded = true;
            final String url = target.moreByListUrl;
            final String title = (target.moreByTitle != null && target.moreByTitle.length() > 0)
                    ? target.moreByTitle : Strings.t(act, "Ещё от разработчика", "More by Developer");
            loadMiniShelf(target, base, url, title, R.id.detail_moreby_header, R.id.detail_moreby_scroll, R.id.detail_moreby_row);
        }
    }

    private void loadMiniShelf(final AppItem target, final String base, final String relUrl, final String title,
                               final int headerId, final int scrollId, final int rowId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final ApiClient.CatalogResult res = FdfeClient.fetchBrowseOrList(act, base, relUrl);
                    if (res == null || res.apps.isEmpty()) return;
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (act.isFinishing() || app != target) return;
                            renderMiniShelf(title, res.apps, headerId, scrollId, rowId);
                        }
                    });
                } catch (Exception ignored) {}
            }
        }).start();
    }

    private void renderMiniShelf(String title, ArrayList<AppItem> items, int headerId, int scrollId, int rowId) {
        TextView hdr = (TextView) root.findViewById(headerId);
        HorizontalScrollView scroll = (HorizontalScrollView) root.findViewById(scrollId);
        LinearLayout row = (LinearLayout) root.findViewById(rowId);
        if (hdr == null || scroll == null || row == null) return;

        row.removeAllViews();
        int cardW = ThemeHelper.dp(act, 86);
        int iconSz = ThemeHelper.dp(act, 48);
        int pad = ThemeHelper.dp(act, 6);
        int gap = ThemeHelper.dp(act, 6);
        boolean isOrig = ThemeHelper.isOriginal(act);
        int added = 0;

        for (final AppItem item : items) {
            if (item == null || (item.packageName != null && item.packageName.equals(app.packageName))) continue;
            if (added >= 12) break;
            LinearLayout card = new LinearLayout(act);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(pad, pad, pad, pad);
            if (isOrig) ThemeHelper.styleOriginalRow(act, card);

            ImageView iv = new ImageView(act);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            ImageLoader.get(act).load(item.iconUrl, iv, R.drawable.ic_launcher);
            card.addView(iv, new LinearLayout.LayoutParams(iconSz, iconSz));

            TextView tv = new TextView(act);
            tv.setText(item.name);
            tv.setTextSize(11);
            tv.setMaxLines(2);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setGravity(Gravity.CENTER_HORIZONTAL);
            tv.setPadding(0, ThemeHelper.dp(act, 4), 0, 0);
            card.addView(tv, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (inlineMode) {
                        bind(item);
                    } else {
                        Intent i = new Intent(act, AppDetailActivity.class);
                        i.putExtra(AppDetailActivity.EXTRA_APP, item);
                        act.startActivity(i);
                    }
                }
            });

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(cardW, LinearLayout.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = gap;
            row.addView(card, clp);
            added++;
        }

        if (added > 0) {
            hdr.setText(title);
            if (isOrig) hdr.setTextColor(ThemeHelper.accentColor(act));
            hdr.setVisibility(View.VISIBLE);
            scroll.setVisibility(View.VISIBLE);
        }
    }

    private void fetchReviews(final AppItem target) {
        final String baseUrl = Prefs.getServerUrl(act);
        final String revUrl = target.reviewsUrl;
        final String pkg = target.packageName;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final ArrayList<FdfeClient.ReviewItem> revs = FdfeClient.fetchReviewsByUrl(
                            act, baseUrl, revUrl, pkg);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (act.isFinishing() || app != target) return;
                            renderReviews(revs);
                        }
                    });
                } catch (Exception e) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (act.isFinishing() || app != target) return;
                            renderReviews(null);
                        }
                    });
                }
            }
        }).start();
    }

    private void renderReviews(ArrayList<FdfeClient.ReviewItem> revs) {
        LinearLayout box = (LinearLayout) root.findViewById(R.id.detail_reviews_container);
        box.removeAllViews();
        if (revs == null || revs.isEmpty()) {
            TextView empty = new TextView(act);
            empty.setText(Strings.t(act, "Отзывов пока нет", "No reviews yet"));
            empty.setTextAppearance(act, android.R.style.TextAppearance_Small);
            box.addView(empty);
            return;
        }
        boolean isOrig = ThemeHelper.isOriginal(act);
        int hPad = ThemeHelper.dp(act, 10);
        int vPad = ThemeHelper.dp(act, 8);
        int gap = ThemeHelper.dp(act, 6);
        DateFormat df = DateFormat.getDateInstance(DateFormat.SHORT);
        for (FdfeClient.ReviewItem r : revs) {
            TextView tv = new TextView(act);
            StringBuilder stars = new StringBuilder();
            for (int i = 0; i < 5; i++) stars.append(i < r.rating ? "★" : "☆");
            StringBuilder line = new StringBuilder();
            line.append(stars.toString()).append("  ").append(r.author);
            if (r.version != null && r.version.length() > 0) line.append("  (v").append(r.version).append(")");
            if (r.timestamp > 0) line.append("  •  ").append(df.format(new Date(r.timestamp)));
            if (r.title != null && r.title.length() > 0) line.append("\n").append(r.title);
            if (r.comment != null && r.comment.length() > 0) line.append("\n").append(r.comment);
            tv.setText(line.toString());
            tv.setTextAppearance(act, android.R.style.TextAppearance_Small);
            if (isOrig) {
                ThemeHelper.styleOriginalRow(act, tv);
                tv.setPadding(hPad, vPad, hPad, vPad);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = gap;
                box.addView(tv, lp);
            } else {
                tv.setPadding(0, ThemeHelper.dp(act, 6), 0, ThemeHelper.dp(act, 6));
                box.addView(tv);
            }
        }
    }

    private void showWriteReviewDialog() {
        final AppItem target = app;
        if (target == null) return;
        if (!Prefs.isLoggedIn(act)) {
            Toast.makeText(act,
                    Strings.t(act, "Войдите или создайте аккаунт, чтобы оставить отзыв", "Sign in or create an account to post a review"),
                    Toast.LENGTH_SHORT).show();
            AccountHelper.showAccountDialog(act, new Runnable() {
                @Override
                public void run() {
                    if (!act.isFinishing() && app == target && Prefs.isLoggedIn(act)) {
                        showWriteReviewDialog();
                    }
                }
            });
            return;
        }
        LinearLayout wrap = new LinearLayout(act);
        wrap.setOrientation(LinearLayout.VERTICAL);
        int p = ThemeHelper.dp(act, 16);
        wrap.setPadding(p, p, p, p);

        final RatingBar rb = new RatingBar(act);
        rb.setNumStars(5);
        rb.setStepSize(1f);
        rb.setRating(5f);
        wrap.addView(rb, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        final EditText titleEt = new EditText(act);
        titleEt.setHint(Strings.t(act, "Заголовок", "Title"));
        titleEt.setSingleLine(true);
        wrap.addView(titleEt);

        final EditText bodyEt = new EditText(act);
        bodyEt.setHint(Strings.t(act, "Комментарий", "Comment"));
        wrap.addView(bodyEt);

        new AlertDialog.Builder(act)
                .setTitle(Strings.t(act, "Ваш отзыв", "Write Review"))
                .setView(wrap)
                .setPositiveButton(Strings.t(act, "Отправить", "Submit"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        final String t = titleEt.getText().toString().trim();
                        final String c = bodyEt.getText().toString().trim();
                        if (t.length() == 0 && c.length() == 0) {
                            Dialogs.showInfo(act,
                                    Strings.t(act, "Пустой отзыв", "Empty Review"),
                                    Strings.t(act, "Введите заголовок или комментарий.", "Please enter a title or comment."));
                            return;
                        }
                        final int stars = Math.max(1, Math.round(rb.getRating()));
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    final ArrayList<FdfeClient.ReviewItem> revs = FdfeClient.submitReview(
                                            act, Prefs.getServerUrl(act),
                                            target.packageName, t, c, stars);
                                    mainHandler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (act.isFinishing() || app != target) return;
                                            if (revs != null && !revs.isEmpty()) renderReviews(revs);
                                            else fetchReviews(target);
                                            Toast.makeText(act,
                                                    Strings.t(act, "Отзыв отправлен", "Review submitted"),
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                } catch (final Exception e) {
                                    mainHandler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (act.isFinishing()) return;
                                            Dialogs.showError(act,
                                                    Strings.t(act, "Не удалось отправить отзыв", "Review Error"),
                                                    FdfeClient.describeError(act, e));
                                        }
                                    });
                                }
                            }
                        }).start();
                    }
                })
                .setNegativeButton(Strings.t(act, "Отмена", "Cancel"), null)
                .show();
    }

    public void fetchFullDetails() {
        if (app != null) fetchFullDetails(app);
    }

    private void fetchFullDetails(final AppItem target) {
        final String baseUrl = Prefs.getServerUrl(act);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final AppItem full = (target.detailsUrl != null && target.detailsUrl.length() > 0)
                            ? FdfeClient.fetchDetailsByUrl(act, baseUrl, target.detailsUrl)
                            : FdfeClient.fetchDetails(act, baseUrl, target.packageName);
                    if (full == null) return;
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (act.isFinishing() || app != target) return;
                            boolean hadReviewsUrl = target.reviewsUrl != null && target.reviewsUrl.length() > 0;
                            if (full.descEn != null && full.descEn.length() > 0) {
                                target.descEn = full.descEn;
                                target.descRu = full.descRu;
                                ((TextView) root.findViewById(R.id.detail_desc)).setText(target.getDescription(act));
                            }
                            if (full.recentChanges != null && full.recentChanges.length() > 0) {
                                TextView ch = (TextView) root.findViewById(R.id.detail_changes_header);
                                TextView cb = (TextView) root.findViewById(R.id.detail_changes);
                                ch.setText(Strings.t(act, "Что нового", "What's New"));
                                if (ThemeHelper.isOriginal(act)) {
                                    ch.setTextColor(ThemeHelper.accentColor(act));
                                }
                                cb.setText(full.recentChanges);
                                ch.setVisibility(View.VISIBLE);
                                cb.setVisibility(View.VISIBLE);
                            }
                            if (full.sizeBytes > 0) target.sizeBytes = full.sizeBytes;
                            if (full.versionCode > 0) target.versionCode = full.versionCode;
                            if (full.versionName != null && full.versionName.length() > 0) target.versionName = full.versionName;
                            if (full.starRating > 0f) target.starRating = full.starRating;
                            if (full.ratingsCount > 0) target.ratingsCount = full.ratingsCount;
                            if (full.priceLabel != null && full.priceLabel.length() > 0) target.priceLabel = full.priceLabel;
                            if (full.shareUrl != null && full.shareUrl.length() > 0) target.shareUrl = full.shareUrl;
                            if (full.reviewsUrl != null && full.reviewsUrl.length() > 0) target.reviewsUrl = full.reviewsUrl;
                            if (full.numDownloads != null && full.numDownloads.length() > 0) target.numDownloads = full.numDownloads;
                            if (full.updatedAt != null && full.updatedAt.length() > 0) target.updatedAt = full.updatedAt;
                            if (full.rawCategory != null && full.rawCategory.length() > 0) target.rawCategory = full.rawCategory;
                            if (full.developerEmail != null && full.developerEmail.length() > 0) target.developerEmail = full.developerEmail;
                            if (full.developerWebsite != null && full.developerWebsite.length() > 0) target.developerWebsite = full.developerWebsite;
                            if (full.permissions != null && !full.permissions.isEmpty() && target.permissions.isEmpty()) {
                                target.permissions.addAll(full.permissions);
                            }
                            if (full.relatedListUrl != null && full.relatedListUrl.length() > 0) {
                                target.relatedTitle = full.relatedTitle;
                                target.relatedListUrl = full.relatedListUrl;
                            }
                            if (full.moreByListUrl != null && full.moreByListUrl.length() > 0) {
                                target.moreByTitle = full.moreByTitle;
                                target.moreByListUrl = full.moreByListUrl;
                            }
                            updateHeaderText();
                            updateInfoBlock();
                            renderExtraActions();
                            if (full.screenshots != null && !full.screenshots.isEmpty() && target.screenshots.isEmpty()) {
                                target.screenshots.addAll(full.screenshots);
                                renderScreenshots();
                            }
                            refreshActionButtons();
                            if (!hadReviewsUrl && target.reviewsUrl != null && target.reviewsUrl.length() > 0) {
                                fetchReviews(target);
                            }
                            fetchRelatedSections(target);
                        }
                    });
                } catch (final Exception e) {
                    android.util.Log.e("InDEXApps", "Details load failed for " + target.packageName, e);
                    if (!inlineMode) {
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                if (act.isFinishing()) return;
                                Dialogs.showErrorWithRetry(act,
                                        Strings.t(act, "Ошибка загрузки данных", "Details Load Error"),
                                        FdfeClient.describeError(act, e),
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                fetchFullDetails(target);
                                            }
                                        });
                            }
                        });
                    }
                }
            }
        }).start();
    }

    private void fetchVersions(final AppItem target) {
        final String baseUrl = Prefs.getServerUrl(act);
        new Thread(new Runnable() {
            @Override
            public void run() {
                final ArrayList<ApiClient.AppVersion> fetched = ApiClient.fetchAppVersions(
                        act, baseUrl, target.packageName, target.versionName, target.versionCode);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (act.isFinishing() || app != target) return;
                        ArrayList<ApiClient.AppVersion> filtered = new ArrayList<ApiClient.AppVersion>();
                        for (ApiClient.AppVersion v : fetched) {
                            if (v.minSdk <= android.os.Build.VERSION.SDK_INT) {
                                filtered.add(v);
                            }
                        }
                        if (filtered.isEmpty()) filtered.addAll(fetched);
                        if (!filtered.isEmpty()) {
                            bindVersionSpinner(filtered);
                        }
                    }
                });
            }
        }).start();
    }

    private void bindVersionSpinner(ArrayList<ApiClient.AppVersion> list) {
        availableVersions.clear();
        availableVersions.addAll(list);
        if (availableVersions.isEmpty()) return;

        View verRow = root.findViewById(R.id.detail_version_row);
        TextView verLabel = (TextView) root.findViewById(R.id.detail_version_label);
        android.widget.Spinner verSpinner = (android.widget.Spinner) root.findViewById(R.id.detail_version_spinner);
        if (verRow == null || verSpinner == null) return;

        if (ThemeHelper.isOriginal(act)) {
            ThemeHelper.styleOriginalRow(act, verRow);
            int pad = ThemeHelper.dp(act, 8);
            verRow.setPadding(pad, ThemeHelper.dp(act, 4), pad, ThemeHelper.dp(act, 4));
        }
        if (verLabel != null) {
            verLabel.setText(Strings.t(act, "Версия:", "Version:"));
            verLabel.setTextColor(ThemeHelper.isOriginal(act) ? ThemeHelper.accentColor(act)
                    : (ThemeHelper.isLightTheme(act) ? 0xFF1A1D1A : 0xFFFFFFFF));
        }
        final int textCol = (android.os.Build.VERSION.SDK_INT < 11 || ThemeHelper.isLightTheme(act))
                ? 0xFF1A1D1A : 0xFFFFFFFF;
        String[] labels = new String[availableVersions.size()];
        for (int i = 0; i < availableVersions.size(); i++) {
            ApiClient.AppVersion v = availableVersions.get(i);
            StringBuilder sb = new StringBuilder();
            sb.append("v").append(v.versionName);
            if (v.isCurrent) sb.append(Strings.t(act, " (актуальная)", " (latest)"));
            if (v.minSdk > 0) sb.append(" • Android ").append(AppItem.sdkToAndroidVersion(v.minSdk)).append("+");
            labels[i] = sb.toString();
        }
        android.widget.ArrayAdapter<String> spAd = new android.widget.ArrayAdapter<String>(
                act, android.R.layout.simple_spinner_item, labels) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                if (v instanceof TextView) ((TextView) v).setTextColor(textCol);
                return v;
            }
        };
        spAd.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        verSpinner.setAdapter(spAd);
        selectedVersion = availableVersions.get(0);
        verSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < availableVersions.size()) {
                    selectedVersion = availableVersions.get(position);
                    refreshActionButtons();
                }
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        verRow.setVisibility(View.VISIBLE);
    }

    private void showFullscreenScreenshot(String url) {
        try {
            if (fullscreenDialog != null && fullscreenDialog.isShowing()) {
                fullscreenDialog.dismiss();
            }
        } catch (Exception ignored) {}
        final android.app.Dialog dlg = new android.app.Dialog(act, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        fullscreenDialog = dlg;
        ImageView full = new ImageView(act);
        full.setScaleType(ImageView.ScaleType.FIT_CENTER);
        full.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        ImageLoader.get(act).load(url, full, 0);
        full.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();
            }
        });
        dlg.setContentView(full);
        if (!act.isFinishing()) {
            dlg.show();
        }
    }

    private AppItem buildDownloadTarget() {
        if (selectedVersion == null) return app;
        AppItem dlTarget = new AppItem();
        dlTarget.id = app.id;
        dlTarget.packageName = app.packageName;
        dlTarget.name = app.name;
        dlTarget.developer = app.developer;
        dlTarget.versionName = selectedVersion.versionName;
        dlTarget.versionCode = selectedVersion.versionCode;
        dlTarget.minSdk = selectedVersion.minSdk;
        dlTarget.sizeBytes = app.sizeBytes;
        dlTarget.iconUrl = app.iconUrl;
        dlTarget.abi = app.abi;
        if (selectedVersion.isCurrent) {
            dlTarget.sha256 = app.sha256;
        }
        if (selectedVersion.apkUrl != null && selectedVersion.apkUrl.length() > 0) {
            dlTarget.apkUrl = selectedVersion.apkUrl;
        } else if (selectedVersion.isCurrent && app.apkUrl != null && app.apkUrl.length() > 0) {
            dlTarget.apkUrl = app.apkUrl;
        } else {
            dlTarget.apkUrl = "";
        }
        return dlTarget;
    }

    private void startDownloadChecked() {
        if (Prefs.isWifiOnly(act)) {
            ConnectivityManager cm = (ConnectivityManager) act.getSystemService(Activity.CONNECTIVITY_SERVICE);
            NetworkInfo ni = cm != null ? cm.getActiveNetworkInfo() : null;
            if (ni == null || !ni.isConnected() || ni.getType() != ConnectivityManager.TYPE_WIFI) {
                Dialogs.showInfo(act,
                        Strings.t(act, "Ограничение загрузки", "Download Restriction"),
                        Strings.t(act, "Загрузка разрешена только по Wi-Fi.\nВы можете изменить это в настройках.",
                                "Downloads are restricted to Wi-Fi only.\nYou can change this in Settings."));
                return;
            }
        }
        DownloadService.startDownload(act, buildDownloadTarget());
        refreshActionButtons();
    }

    public void refreshActionButtons() {
        if (app == null) return;
        final String key = appKey(app);
        Integer pct = DownloadService.getProgress(key);
        if (pct != null) {
            progressBar.setVisibility(View.VISIBLE);
            progressBar.setProgress(pct);
            mainBtn.setEnabled(false);
            mainBtn.setText(Strings.statusDownloading(act) + " " + pct + "%");
            uninstallBtn.setVisibility(View.VISIBLE);
            uninstallBtn.setEnabled(true);
            uninstallBtn.setText(Strings.t(act, "Отмена", "Cancel"));
            uninstallBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DownloadService.cancelDownload(act, key);
                    refreshActionButtons();
                }
            });
            return;
        }
        uninstallBtn.setText(Strings.btnUninstall(act));
        uninstallBtn.setEnabled(true);

        progressBar.setVisibility(View.GONE);
        mainBtn.setEnabled(true);

        boolean altVersionSelected = selectedVersion != null
                && !selectedVersion.isCurrent
                && selectedVersion.versionName != null
                && !selectedVersion.versionName.equals(app.versionName);
        AppItem effectiveApp = altVersionSelected ? buildDownloadTarget() : app;
        boolean compat = PackageHelper.isCompatible(effectiveApp);
        boolean light = ThemeHelper.isLightTheme(act);
        if (!compat) {
            statusText.setTextColor(light ? 0xFFB83232 : 0xFFCC4444);
            statusText.setText(Strings.statusIncompatible(act) + AppItem.sdkToAndroidVersion(effectiveApp.minSdk) + "+)");
        } else {
            statusText.setTextColor(light ? 0xFF4D7500 : 0xFF7FA82A);
            statusText.setText(Strings.t(act, "Совместимо с вашим устройством", "Compatible with your device"));
        }

        int status = PackageHelper.getInstallStatus(act, app);
        final File cachedApk = DownloadService.getTargetFile(effectiveApp);

        if (altVersionSelected) {
            ThemeHelper.styleOriginalAccentButton(act, mainBtn);
            uninstallBtn.setVisibility(status != PackageHelper.STATUS_NOT_INSTALLED ? View.VISIBLE : View.GONE);
            if (status != PackageHelper.STATUS_NOT_INSTALLED) {
                uninstallBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        PackageHelper.uninstallApp(act, app.packageName);
                    }
                });
            }
            if (cachedApk.exists() && cachedApk.length() > 0) {
                mainBtn.setText(Strings.btnInstall(act) + " v" + selectedVersion.versionName);
                mainBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        PackageHelper.installApk(act, cachedApk);
                    }
                });
            } else {
                mainBtn.setText(Strings.btnDownload(act) + " v" + selectedVersion.versionName);
                mainBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startDownloadChecked();
                    }
                });
            }
        } else if (status == PackageHelper.STATUS_INSTALLED) {
            ThemeHelper.styleOriginalNeutralButton(act, mainBtn);
            uninstallBtn.setVisibility(View.VISIBLE);
            uninstallBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PackageHelper.uninstallApp(act, app.packageName);
                }
            });
            mainBtn.setText(Strings.btnOpen(act));
            mainBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PackageHelper.openApp(act, app.packageName);
                }
            });
        } else if (status == PackageHelper.STATUS_UPDATE_AVAILABLE) {
            ThemeHelper.styleOriginalAccentButton(act, mainBtn);
            uninstallBtn.setVisibility(View.VISIBLE);
            uninstallBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PackageHelper.uninstallApp(act, app.packageName);
                }
            });
            mainBtn.setText(Strings.btnUpdate(act));
            mainBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startDownloadChecked();
                }
            });
        } else {
            ThemeHelper.styleOriginalAccentButton(act, mainBtn);
            uninstallBtn.setVisibility(View.GONE);
            if (cachedApk.exists() && cachedApk.length() > 0) {
                mainBtn.setText(Strings.btnInstall(act));
                mainBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        PackageHelper.installApk(act, cachedApk);
                    }
                });
            } else {
                String sz = app.sizeBytes > 0 ? (" (" + app.formatSize() + ")") : "";
                mainBtn.setText(Strings.btnDownload(act) + sz);
                mainBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startDownloadChecked();
                    }
                });
            }
        }
    }
}
