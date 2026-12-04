package com.indexapps.store;

import com.indexapps.client.R;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Native Holo About Developer activity.
 */
public class AboutActivity extends Activity {
    private static final String TG_URL = "https://t.me/resonatesourse";
    private static final String GH_URL = "https://github.com/Workstation5495/InDEX-Apps-Android-App";
    private static final String INSTANCE_SITE_URL = "http://oldmarket.xyz";
    private static final String INSTANCE_TG_URL = "https://t.me/apksherr";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyActivityTheme(this, true);
        ThemeHelper.applyOrientation(this);
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 11) {
            setContentView(R.layout.activity_about);
            HoloBar.enableHomeUp(this, Strings.aboutTitle(this));
        } else {
            android.widget.LinearLayout wrap = new android.widget.LinearLayout(this);
            wrap.setOrientation(android.widget.LinearLayout.VERTICAL);
            LegacyBar.attachLegacySubBar(this, wrap, Strings.aboutTitle(this));
            android.view.View content = android.view.LayoutInflater.from(this)
                    .inflate(R.layout.activity_about, wrap, false);
            wrap.addView(content, new android.widget.LinearLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            setContentView(wrap);
        }
        if (ThemeHelper.isOriginal(this)) {
            getWindow().getDecorView().setBackgroundColor(ThemeHelper.origBgColor(this));
        }

        ImageView aboutIcon = (ImageView) findViewById(R.id.about_icon);
        if (aboutIcon != null) aboutIcon.setImageResource(Prefs.getLauncherIconRes(this));
        TextView aboutTitle = (TextView) findViewById(R.id.about_title);
        aboutTitle.setText(Prefs.getCustomTitle(this));
        if (ThemeHelper.isOriginal(this)) aboutTitle.setTextColor(ThemeHelper.accentColor(this));
        ((TextView) findViewById(R.id.about_version)).setText(Strings.t(this, "Версия 26.0.1", "Version 26.0.1"));
        ((TextView) findViewById(R.id.about_desc)).setText(Strings.t(this,
                "InDEX Apps — удобный магазин игр и программ для Android 2.3 – 4.4.\n\n"
                        + "Что умеет приложение:\n"
                        + "• Быстрый каталог с поиском, сортировкой и вкладками (Все, Приложения, Игры).\n"
                        + "• Карточки программ с описанием, скриншотами, отзывами и оценками.\n"
                        + "• Фоновая загрузка и установка в одно нажатие, отслеживание обновлений.\n"
                        + "• Фирменные темы InDEX Dark и InDEX Light.\n"
                        + "• Понятные настройки внешнего вида, аккаунта, InDEX Dev, уведомлений и кэша.",
                "InDEX Apps — a clean, fast app store for Android 2.3 – 4.4.\n\n"
                        + "What's included:\n"
                        + "• Store catalog with instant search, sorting and tabs (All, Apps, Games).\n"
                        + "• App pages with descriptions, screenshots, user reviews and ratings.\n"
                        + "• Background downloads, one-tap install and update detection.\n"
                        + "• Signature InDEX Dark & InDEX Light themes.\n"
                        + "• Organized settings for appearance, account, InDEX Dev, notifications and storage."));
        TextView linksHdr = (TextView) findViewById(R.id.about_links_header);
        linksHdr.setText(Strings.t(this, "Ссылки проекта", "Project Links"));
        if (ThemeHelper.isOriginal(this)) linksHdr.setTextColor(ThemeHelper.accentColor(this));
        ((TextView) findViewById(R.id.about_device)).setText(
                Strings.t(this, "Устройство: ", "Device: ") + Build.MODEL
                        + " (Android " + Build.VERSION.RELEASE + ")");

        Button tgBtn = (Button) findViewById(R.id.about_tg_btn);
        tgBtn.setText(Strings.t(this, "Telegram проекта — @resonatesourse", "Project Telegram — @resonatesourse"));
        ThemeHelper.styleOriginalNeutralButton(this, tgBtn);
        tgBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(TG_URL);
            }
        });

        Button ghBtn = (Button) findViewById(R.id.about_gh_btn);
        ghBtn.setText(Strings.t(this, "Исходный код — GitHub", "Source Code — GitHub"));
        ThemeHelper.styleOriginalNeutralButton(this, ghBtn);
        ghBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(GH_URL);
            }
        });

        Button siteBtn = (Button) findViewById(R.id.about_instance_site_btn);
        siteBtn.setText(Strings.t(this, "Сайт инстанса — oldmarket.xyz", "Instance Site — oldmarket.xyz"));
        ThemeHelper.styleOriginalNeutralButton(this, siteBtn);
        siteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(INSTANCE_SITE_URL);
            }
        });

        Button instTgBtn = (Button) findViewById(R.id.about_instance_tg_btn);
        instTgBtn.setText(Strings.t(this, "Telegram инстанса — @apksherr", "Instance Telegram — @apksherr"));
        ThemeHelper.styleOriginalNeutralButton(this, instTgBtn);
        instTgBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(INSTANCE_TG_URL);
            }
        });
        ThemeHelper.animateSlideUpFade(findViewById(android.R.id.content), 240);
        if (aboutTitle.getParent() instanceof android.view.ViewGroup) {
            ThemeHelper.animateSlideFromLeft((android.view.ViewGroup) aboutTitle.getParent(), 40);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Dialogs.showInfo(this,
                    Strings.t(this, "Не удалось открыть ссылку", "Could not open link"),
                    url);
        }
    }
}
