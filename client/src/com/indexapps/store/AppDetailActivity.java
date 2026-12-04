package com.indexapps.store;

import com.indexapps.client.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

/**
 * Standalone application details activity for Portrait / single-pane screens.
 */
public class AppDetailActivity extends Activity {
    public static final String EXTRA_APP = "extra_app";

    private AppItem app;
    private DetailPanel panel;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final BroadcastReceiver dlReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (panel != null) panel.onDownloadBroadcast(intent);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyActivityTheme(this, true);
        ThemeHelper.applyOrientation(this);
        super.onCreate(savedInstanceState);

        app = (AppItem) getIntent().getSerializableExtra(EXTRA_APP);
        if (app == null) {
            finish();
            return;
        }

        if (Build.VERSION.SDK_INT >= 11) {
            setContentView(R.layout.activity_detail);
            HoloBar.enableHomeUp(this, app.name);
        } else {
            android.widget.LinearLayout wrap = new android.widget.LinearLayout(this);
            wrap.setOrientation(android.widget.LinearLayout.VERTICAL);
            LegacyBar.attachLegacySubBar(this, wrap, app.name);
            android.view.View content = android.view.LayoutInflater.from(this)
                    .inflate(R.layout.activity_detail, wrap, false);
            wrap.addView(content, new android.widget.LinearLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            setContentView(wrap);
        }
        if (ThemeHelper.isOriginal(this)) {
            getWindow().getDecorView().setBackgroundColor(ThemeHelper.origBgColor(this));
        }

        panel = new DetailPanel(this, getWindow().getDecorView(), false);
        panel.bind(app);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ThemeHelper.applyOrientation(this);
        registerReceiver(dlReceiver, new IntentFilter(DownloadService.ACTION_PROGRESS));
        if (panel != null) panel.refreshActionButtons();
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
        if (panel != null) panel.cleanup();
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (Build.VERSION.SDK_INT < 11) {
            menu.clear();
            return false;
        }
        MenuItem share = menu.add(0, 101, 0, Strings.t(this, "Поделиться", "Share"));
        share.setIcon(android.R.drawable.ic_menu_share);
        share.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        MenuItem flag = menu.add(0, 102, 1, Strings.t(this, "Пожаловаться", "Flag as inappropriate"));
        flag.setIcon(android.R.drawable.ic_menu_info_details);
        flag.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        if (item.getItemId() == 101 && app != null) {
            try {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_SUBJECT, app.name);
                String link = (app.shareUrl != null && app.shareUrl.length() > 0)
                        ? app.shareUrl : ("market://details?id=" + app.packageName);
                share.putExtra(Intent.EXTRA_TEXT, app.name + " (v" + app.versionName + ") — " + link);
                startActivity(Intent.createChooser(share, Strings.t(this, "Поделиться", "Share")));
            } catch (Exception e) {
                Dialogs.showInfo(this,
                        Strings.t(this, "Поделиться", "Share"),
                        Strings.t(this, "На устройстве нет приложения для отправки текста.", "No app available to share text."));
            }
            return true;
        }
        if (item.getItemId() == 102 && app != null) {
            showFlagDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showFlagDialog() {
        final String[] reasons = new String[]{
                Strings.t(this, "Не работает / вылетает", "Broken / crashes"),
                Strings.t(this, "Неверное описание", "Misleading description"),
                Strings.t(this, "Нежелательный контент", "Inappropriate content")
        };
        new AlertDialog.Builder(this)
                .setTitle(Strings.t(this, "Пожаловаться", "Report App"))
                .setItems(reasons, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, final int which) {
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    FdfeClient.flagContent(AppDetailActivity.this,
                                            Prefs.getServerUrl(AppDetailActivity.this),
                                            app.packageName, reasons[which]);
                                    mainHandler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (isFinishing()) return;
                                            Toast.makeText(AppDetailActivity.this,
                                                    Strings.t(AppDetailActivity.this, "Жалоба отправлена", "Report sent"),
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                } catch (final Exception e) {
                                    mainHandler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (isFinishing()) return;
                                            Dialogs.showError(AppDetailActivity.this,
                                                    Strings.t(AppDetailActivity.this, "Не удалось отправить жалобу", "Report Error"),
                                                    FdfeClient.describeError(AppDetailActivity.this, e));
                                        }
                                    });
                                }
                            }
                        }).start();
                    }
                })
                .setNegativeButton(Strings.t(this, "Отмена", "Cancel"), null)
                .show();
    }
}
