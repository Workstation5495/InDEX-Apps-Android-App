package com.indexapps.store;

import com.indexapps.client.R;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;

/**
 * InDEX Dev console: read-only viewer for the user's apps.
 */
public class DevActivity extends Activity {
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ArrayList<AppItem> myApps = new ArrayList<AppItem>();
    private DevAdapter adapter;
    private TextView statusTv;
    private Button refreshBtn;
    private Button accountBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyActivityTheme(this, true);
        ThemeHelper.applyOrientation(this);
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= 11) {
            HoloBar.enableHomeUp(this, "InDEX Dev");
        } else {
            setTitle("InDEX Dev");
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        if (ThemeHelper.isOriginal(this)) {
            root.setBackgroundColor(ThemeHelper.origBgColor(this));
        }
        if (Build.VERSION.SDK_INT < 11) {
            LegacyBar.attachLegacySubBar(this, root, "InDEX Dev");
        }

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        int pad = ThemeHelper.dp(this, 8);
        topBar.setPadding(pad, pad, pad, pad);

        refreshBtn = new Button(this);
        refreshBtn.setText(Strings.t(this, "Обновить", "Refresh"));
        ThemeHelper.styleOriginalAccentButton(this, refreshBtn);
        refreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadDevApps();
            }
        });
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wlp.rightMargin = ThemeHelper.dp(this, 6);
        topBar.addView(refreshBtn, wlp);

        accountBtn = new Button(this);
        accountBtn.setText(Strings.t(this, "Аккаунт", "Account"));
        ThemeHelper.styleOriginalNeutralButton(this, accountBtn);
        accountBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AccountHelper.showAccountDialog(DevActivity.this, new Runnable() {
                    @Override
                    public void run() {
                        loadDevApps();
                    }
                });
            }
        });
        topBar.addView(accountBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(topBar);
        ThemeHelper.animateSlideUpFade(topBar, 220);

        statusTv = new TextView(this);
        statusTv.setPadding(pad, ThemeHelper.dp(this, 4), pad, ThemeHelper.dp(this, 6));
        statusTv.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(statusTv);

        ListView lv = new ListView(this);
        lv.setCacheColorHint(0);
        if (ThemeHelper.isOriginal(this)) {
            lv.setDivider(null);
            lv.setDividerHeight(ThemeHelper.dp(this, 6));
            int lp = ThemeHelper.dp(this, 6);
            lv.setPadding(lp, 0, lp, lp);
        }
        ThemeHelper.applyListAnimation(lv);
        adapter = new DevAdapter();
        lv.setAdapter(adapter);
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= myApps.size()) return;
                Intent i = new Intent(DevActivity.this, AppDetailActivity.class);
                i.putExtra(AppDetailActivity.EXTRA_APP, myApps.get(position));
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });
        root.addView(lv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
        loadDevApps();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadDevApps() {
        if (!Prefs.isLoggedIn(this)) {
            myApps.clear();
            accountBtn.setText(Strings.t(this, "Войти в аккаунт", "Sign In"));
            adapter.notifyDataSetChanged();
            statusTv.setText(Strings.t(this,
                    "Войдите в аккаунт, чтобы просматривать свои приложения.",
                    "Sign in to view your apps."));
            return;
        }
        accountBtn.setText(Prefs.getAccountName(this));
        statusTv.setText(Strings.t(this, "Загрузка списка приложений...", "Loading your apps..."));
        new Thread(new Runnable() {
            @Override
            public void run() {
                final ApiClient.DevListResult res = ApiClient.fetchDevApps(
                        DevActivity.this, Prefs.getServerUrl(DevActivity.this));
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing()) return;
                        myApps.clear();
                        if (res.apps != null) myApps.addAll(res.apps);
                        adapter.notifyDataSetChanged();
                        if (res.error != null && res.error.length() > 0 && myApps.isEmpty()) {
                            statusTv.setText(res.error);
                        } else {
                            statusTv.setText(Strings.t(DevActivity.this,
                                    "Просмотр приложений (" + Prefs.getAccountName(DevActivity.this) + "): " + myApps.size(),
                                    "Viewing apps (" + Prefs.getAccountName(DevActivity.this) + "): " + myApps.size()));
                        }
                    }
                });
            }
        }).start();
    }

    private class DevAdapter extends BaseAdapter {
        @Override
        public int getCount() { return myApps.size(); }

        @Override
        public Object getItem(int position) { return myApps.get(position); }

        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final AppItem item = myApps.get(position);
            LinearLayout row;
            ImageView iv;
            TextView title;
            TextView sub;
            if (convertView instanceof LinearLayout && convertView.getTag() instanceof View[]) {
                row = (LinearLayout) convertView;
                View[] refs = (View[]) row.getTag();
                iv = (ImageView) refs[0];
                title = (TextView) refs[1];
                sub = (TextView) refs[2];
            } else {
                row = new LinearLayout(DevActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                int p = ThemeHelper.dp(DevActivity.this, 10);
                row.setPadding(p, p, p, p);
                if (ThemeHelper.isOriginal(DevActivity.this)) {
                    ThemeHelper.styleOriginalRow(DevActivity.this, row);
                }

                iv = new ImageView(DevActivity.this);
                int sz = ThemeHelper.dp(DevActivity.this, 44);
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(sz, sz);
                ilp.rightMargin = ThemeHelper.dp(DevActivity.this, 10);
                row.addView(iv, ilp);

                LinearLayout info = new LinearLayout(DevActivity.this);
                info.setOrientation(LinearLayout.VERTICAL);
                title = new TextView(DevActivity.this);
                title.setTypeface(Typeface.DEFAULT_BOLD);
                info.addView(title);

                sub = new TextView(DevActivity.this);
                sub.setTextSize(12);
                sub.setTextColor(Color.GRAY);
                info.addView(sub);
                row.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView badge = new TextView(DevActivity.this);
                badge.setText("›");
                badge.setTextSize(20);
                badge.setTextColor(ThemeHelper.accentColor(DevActivity.this));
                badge.setPadding(ThemeHelper.dp(DevActivity.this, 8), 0, ThemeHelper.dp(DevActivity.this, 4), 0);
                row.addView(badge);
                row.setTag(new View[]{iv, title, sub});
            }
            ImageLoader.get(DevActivity.this).load(item.iconUrl, iv, R.drawable.ic_launcher);
            title.setText(item.name + "  v" + item.versionName);
            sub.setText(item.packageName);
            return row;
        }
    }
}
