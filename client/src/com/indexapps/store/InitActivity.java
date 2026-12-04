package com.indexapps.store;

import com.indexapps.client.R;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.ScaleAnimation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.ViewFlipper;

/**
 * Multi-step 2012 Holo Setup Wizard for initial configuration.
 * Focused on essential first-run setup (Language -> Theme -> Server -> Detailed Summary).
 */
public class InitActivity extends Activity {
    private static final int TOTAL_STEPS = 4;
    private int step = 0;

    private ViewFlipper flipper;
    private TextView stepTitle, stepSub;
    private TextView welcomeText, langLabel, themeLabel, themeHint, serverLabel, serverHint, testStatus;
    private RadioButton rbEn, rbRu;
    private RadioButton rbOrigDark, rbOrigLight, rbHoloDark, rbHoloLight, rbClassicDark, rbClassicLight;
    private EditText serverInput;
    private Button testBtn, backBtn, nextBtn;
    private LinearLayout summaryContainer;
    private boolean summaryAnimating = false;
    private final Handler animHandler = new Handler(Looper.getMainLooper());

    @Override
    public void onBackPressed() {
        if (summaryAnimating) return;
        if (step == 3) {
            goBackFromSummary();
            return;
        }
        if (step > 0) {
            step--;
            renderStep();
            return;
        }
        super.onBackPressed();
    }

    private void goBackFromSummary() {
        if (summaryAnimating) return;
        summaryAnimating = true;
        if (summaryContainer.getParent() instanceof android.widget.ScrollView) {
            final android.widget.ScrollView sv = (android.widget.ScrollView) summaryContainer.getParent();
            sv.scrollTo(0, 0);
            sv.post(new Runnable() {
                @Override
                public void run() {
                    sv.scrollTo(0, 0);
                }
            });
            sv.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, android.view.MotionEvent event) {
                    if (summaryAnimating) {
                        sv.scrollTo(0, 0);
                        return true;
                    }
                    return false;
                }
            });
        }
        animHandler.removeCallbacksAndMessages(null);
        backBtn.setEnabled(false);
        nextBtn.setEnabled(false);
        AlphaAnimation fadeOut = new AlphaAnimation(1f, 0f);
        fadeOut.setDuration(240);
        fadeOut.setFillAfter(true);
        backBtn.startAnimation(fadeOut);
        nextBtn.startAnimation(fadeOut);
        summaryContainer.startAnimation(fadeOut);
        animHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isFinishing()) return;
                summaryAnimating = false;
                backBtn.clearAnimation();
                nextBtn.clearAnimation();
                summaryContainer.clearAnimation();
                if (summaryContainer.getParent() instanceof android.widget.ScrollView) {
                    ((android.widget.ScrollView) summaryContainer.getParent()).setOnTouchListener(null);
                }
                step = 2;
                renderStep();
            }
        }, 250);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyActivityTheme(this, false);
        ThemeHelper.applyOrientation(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_init);
        if (ThemeHelper.isOriginal(this)) {
            getWindow().getDecorView().setBackgroundColor(ThemeHelper.origBgColor(this));
        }

        if (savedInstanceState != null) {
            step = savedInstanceState.getInt("step", 0);
        } else if (getIntent() != null && getIntent().hasExtra("resume_step")) {
            step = getIntent().getIntExtra("resume_step", 0);
        }

        flipper = (ViewFlipper) findViewById(R.id.init_flipper);
        stepTitle = (TextView) findViewById(R.id.init_step_title);
        stepSub = (TextView) findViewById(R.id.init_step_sub);
        int accent = ThemeHelper.accentColor(this);
        stepTitle.setTextColor(accent);
        findViewById(R.id.init_step_divider).setBackgroundColor(accent);
        if (ThemeHelper.isOriginal(this)) {
            ThemeHelper.styleOriginalActionBar(this, (View) stepTitle.getParent());
        }

        welcomeText = (TextView) findViewById(R.id.init_welcome_text);
        android.widget.ImageView initIcon = (android.widget.ImageView) findViewById(R.id.init_icon);
        if (initIcon != null) {
            initIcon.setImageResource(Prefs.getLauncherIconRes(this));
        }
        langLabel = (TextView) findViewById(R.id.init_lang_label);
        rbEn = (RadioButton) findViewById(R.id.init_rb_en);
        rbRu = (RadioButton) findViewById(R.id.init_rb_ru);

        themeLabel = (TextView) findViewById(R.id.init_theme_label);
        themeHint = (TextView) findViewById(R.id.init_theme_hint);
        rbOrigDark = (RadioButton) findViewById(R.id.init_rb_orig_dark);
        rbOrigLight = (RadioButton) findViewById(R.id.init_rb_orig_light);
        rbHoloDark = (RadioButton) findViewById(R.id.init_rb_holo_dark);
        rbHoloLight = (RadioButton) findViewById(R.id.init_rb_holo_light);
        rbClassicDark = (RadioButton) findViewById(R.id.init_rb_classic_dark);
        rbClassicLight = (RadioButton) findViewById(R.id.init_rb_classic_light);
        rbHoloDark.setVisibility(View.GONE);
        rbHoloLight.setVisibility(View.GONE);
        rbClassicDark.setVisibility(View.GONE);
        rbClassicLight.setVisibility(View.GONE);

        serverLabel = (TextView) findViewById(R.id.init_server_label);
        serverInput = (EditText) findViewById(R.id.init_server_input);
        serverHint = (TextView) findViewById(R.id.init_server_hint);
        testBtn = (Button) findViewById(R.id.init_test_btn);
        testStatus = (TextView) findViewById(R.id.init_test_status);

        if (ThemeHelper.isOriginal(this)) {
            langLabel.setTextColor(accent);
            themeLabel.setTextColor(accent);
            serverLabel.setTextColor(accent);
            int cp = ThemeHelper.dp(this, 12);
            View welcomeCard = (View) welcomeText.getParent();
            ThemeHelper.styleOriginalRow(this, welcomeCard);
            welcomeCard.setPadding(cp, cp, cp, cp);

            View langGroup = findViewById(R.id.init_lang_group);
            ThemeHelper.styleOriginalRow(this, langGroup);
            langGroup.setPadding(cp, ThemeHelper.dp(this, 6), cp, ThemeHelper.dp(this, 6));

            View themeGroup = findViewById(R.id.init_theme_group);
            ThemeHelper.styleOriginalRow(this, themeGroup);
            themeGroup.setPadding(cp, ThemeHelper.dp(this, 6), cp, ThemeHelper.dp(this, 6));

            ThemeHelper.styleOriginalRow(this, serverInput);
            int ip = ThemeHelper.dp(this, 10);
            serverInput.setPadding(ip, ip, ip, ip);
        }

        summaryContainer = (LinearLayout) findViewById(R.id.init_summary_container);
        backBtn = (Button) findViewById(R.id.init_back_btn);
        nextBtn = (Button) findViewById(R.id.init_next_btn);
        ThemeHelper.styleOriginalNeutralButton(this, testBtn);
        ThemeHelper.styleOriginalNeutralButton(this, backBtn);
        ThemeHelper.styleOriginalAccentButton(this, nextBtn);
        if (ThemeHelper.isOriginal(this)) {
            ThemeHelper.styleOriginalActionBar(this, (View) backBtn.getParent());
        }

        loadInitialValues();
        wireListeners();
        renderStep();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("step", step);
    }

    private void loadInitialValues() {
        if ("ru".equals(Prefs.getLanguage(this))) rbRu.setChecked(true);
        else rbEn.setChecked(true);

        String dm = Prefs.getDesignMode(this);
        if (Prefs.DESIGN_ORIG_LIGHT.equals(dm)) rbOrigLight.setChecked(true);
        else rbOrigDark.setChecked(true);

        serverInput.setText(Prefs.getServerUrl(this));
    }

    private void wireListeners() {
        View.OnClickListener langClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Prefs.setLanguage(InitActivity.this, rbRu.isChecked() ? "ru" : "en");
                renderStep();
            }
        };
        rbEn.setOnClickListener(langClick);
        rbRu.setOnClickListener(langClick);

        View.OnClickListener themeClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveThemeChoice();
                Prefs.setServerUrl(InitActivity.this, serverInput.getText().toString());
                Intent i = new Intent(InitActivity.this, InitActivity.class);
                if (getIntent() != null && getIntent().getData() != null) {
                    i.setAction(getIntent().getAction());
                    i.setData(getIntent().getData());
                }
                i.putExtra("resume_step", step);
                finish();
                startActivity(i);
                overridePendingTransition(0, 0);
            }
        };
        rbOrigDark.setOnClickListener(themeClick);
        rbOrigLight.setOnClickListener(themeClick);

        testBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testConnection();
            }
        });

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (summaryAnimating) return;
                if (step == 3) {
                    goBackFromSummary();
                } else if (step > 0) {
                    step--;
                    renderStep();
                }
            }
        });

        nextBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (step < TOTAL_STEPS - 1) {
                    step++;
                    renderStep();
                } else {
                    finishSetup();
                }
            }
        });
    }

    private void saveThemeChoice() {
        if (rbOrigLight.isChecked()) Prefs.setDesignMode(this, Prefs.DESIGN_ORIG_LIGHT);
        else Prefs.setDesignMode(this, Prefs.DESIGN_ORIG_DARK);
    }

    private void renderStep() {
        animHandler.removeCallbacksAndMessages(null);
        summaryAnimating = false;
        View headerBar = (View) stepTitle.getParent();
        if (headerBar != null) {
            headerBar.clearAnimation();
            headerBar.setVisibility(View.VISIBLE);
        }
        summaryContainer.clearAnimation();
        backBtn.clearAnimation();
        nextBtn.clearAnimation();
        nextBtn.setEnabled(true);
        nextBtn.setVisibility(View.VISIBLE);
        flipper.setDisplayedChild(step);

        welcomeText.setText(Strings.t(this,
                "Выберите язык, тему оформления и проверьте подключение к каталогу — это займёт меньше минуты.",
                "Pick your language, theme and catalog connection — it takes less than a minute."));
        langLabel.setText(Strings.t(this, "Язык интерфейса:", "Language:"));
        themeLabel.setText(Strings.t(this, "Тема оформления:", "Theme:"));
        themeHint.setText(Strings.t(this,
                "Тему и остальные настройки всегда можно изменить позже в меню «Настройки».",
                "You can always change the theme and other options later in Settings."));
        serverLabel.setText(Strings.t(this, "Сервер каталога:", "Catalog server:"));
        testBtn.setText(Strings.t(this, "Проверить", "Test"));
        serverHint.setText(Strings.t(this,
                "Оставьте адрес по умолчанию или укажите свой сервер каталога.",
                "Keep the default server address or enter your own catalog server."));

        backBtn.setText(Strings.t(this, "Назад", "Back"));
        backBtn.setEnabled(step > 0);
        backBtn.setVisibility(step > 0 ? View.VISIBLE : View.INVISIBLE);

        switch (step) {
            case 0:
                stepTitle.setText(Strings.t(this, "Добро пожаловать", "Welcome"));
                stepSub.setText(Strings.t(this, "Шаг 1 из 4 — Выбор языка", "Step 1 of 4 — Language"));
                nextBtn.setText(Strings.t(this, "Далее", "Next"));
                break;
            case 1:
                stepTitle.setText(Strings.t(this, "Оформление", "Appearance"));
                stepSub.setText(Strings.t(this, "Шаг 2 из 4 — Тема интерфейса", "Step 2 of 4 — Theme"));
                nextBtn.setText(Strings.t(this, "Далее", "Next"));
                break;
            case 2:
                stepTitle.setText(Strings.t(this, "Подключение", "Connection"));
                stepSub.setText(Strings.t(this, "Шаг 3 из 4 — Сервер каталога", "Step 3 of 4 — Server"));
                nextBtn.setText(Strings.t(this, "Далее", "Next"));
                break;
            case 3:
                stepTitle.setText(Strings.t(this, "Готово к работе", "Ready to Start"));
                stepSub.setText(Strings.t(this, "Шаг 4 из 4 — Проверка конфигурации", "Step 4 of 4 — Configuration Summary"));
                nextBtn.setText(Strings.t(this, "Начать", "Start"));
                buildDetailedSummary();
                break;
        }
        if (step < 3) {
            ThemeHelper.animateFadeIn(stepTitle, 220);
            ThemeHelper.animateSlideUpFade(stepSub, 220);
            View cur = flipper.getCurrentView();
            if (cur instanceof android.widget.ScrollView && ((android.widget.ScrollView) cur).getChildCount() > 0) {
                cur = ((android.widget.ScrollView) cur).getChildAt(0);
            }
            if (cur instanceof android.view.ViewGroup) {
                ThemeHelper.animateStaggeredChildren((android.view.ViewGroup) cur, 0, 55);
            }
        }
    }

    private void buildDetailedSummary() {
        summaryContainer.removeAllViews();
        animHandler.removeCallbacksAndMessages(null);
        summaryAnimating = true;
        if (summaryContainer.getParent() instanceof android.widget.ScrollView) {
            final android.widget.ScrollView sv = (android.widget.ScrollView) summaryContainer.getParent();
            sv.scrollTo(0, 0);
            sv.post(new Runnable() {
                @Override
                public void run() {
                    sv.scrollTo(0, 0);
                }
            });
            sv.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, android.view.MotionEvent event) {
                    if (summaryAnimating) {
                        sv.scrollTo(0, 0);
                        return true;
                    }
                    return false;
                }
            });
        }
        backBtn.setEnabled(false);
        backBtn.setVisibility(View.INVISIBLE);
        nextBtn.setEnabled(false);
        nextBtn.setVisibility(View.INVISIBLE);
        final View headerBar = (View) stepTitle.getParent();
        if (headerBar != null) {
            headerBar.setVisibility(View.INVISIBLE);
        }

        String langName = rbRu.isChecked() ? "Русский" : "English";
        String themeName = rbOrigLight.isChecked() ? "InDEX Light" : "InDEX Dark";
        String srv = Prefs.normalizeServerUrl(serverInput.getText().toString());

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        int hp = ThemeHelper.dp(this, 16);
        hero.setPadding(hp, ThemeHelper.dp(this, 12), hp, ThemeHelper.dp(this, 18));

        TextView heroTitle = new TextView(this);
        heroTitle.setText("InDEX Apps");
        heroTitle.setTextSize(30);
        heroTitle.setTypeface(Typeface.DEFAULT_BOLD);
        heroTitle.setGravity(Gravity.CENTER);
        heroTitle.setTextColor(ThemeHelper.accentColor(this));
        hero.addView(heroTitle);

        TextView heroVer = new TextView(this);
        heroVer.setText("26.0.1");
        heroVer.setTextSize(17);
        heroVer.setTypeface(Typeface.DEFAULT_BOLD);
        heroVer.setGravity(Gravity.CENTER);
        heroVer.setPadding(0, ThemeHelper.dp(this, 4), 0, 0);
        heroVer.setTextColor(ThemeHelper.isOriginalLight(this) ? 0xFF444444 : 0xFFCCCCCC);
        hero.addView(heroVer);

        summaryContainer.addView(hero);

        final LinearLayout detailsBox = new LinearLayout(this);
        detailsBox.setOrientation(LinearLayout.VERTICAL);
        detailsBox.setVisibility(View.INVISIBLE);
        summaryContainer.addView(detailsBox);

        addSummaryRow(detailsBox, Strings.t(this, "Приложение", "App"), "InDEX Apps 26.0.1");
        addSummaryRow(detailsBox, Strings.t(this, "Язык", "Language"), langName);
        addSummaryRow(detailsBox, Strings.t(this, "Тема", "Theme"), themeName);
        addSummaryRow(detailsBox, Strings.t(this, "Сервер каталога", "Catalog Server"), srv);
        addSummaryRow(detailsBox, Strings.t(this, "Устройство", "Device"),
                Build.MODEL + " (Android " + Build.VERSION.RELEASE + ")");

        TextView note = new TextView(this);
        note.setPadding(0, ThemeHelper.dp(this, 14), 0, 0);
        note.setTextAppearance(this, android.R.style.TextAppearance_Small);
        note.setText(Strings.t(this,
                "Нажмите «Начать», чтобы открыть каталог. Дополнительные параметры доступны в меню Настройки.",
                "Tap Start to open the store. Additional options are available in Settings."));
        detailsBox.addView(note);

        // 1. "InDEX Apps" flies in first (0 - 550ms)
        AnimationSet titleAnim = new AnimationSet(true);
        titleAnim.setInterpolator(new DecelerateInterpolator(2.0f));
        titleAnim.setDuration(550);
        titleAnim.setFillAfter(true);
        titleAnim.addAnimation(new TranslateAnimation(
                Animation.RELATIVE_TO_SELF, 0f, Animation.RELATIVE_TO_SELF, 0f,
                Animation.RELATIVE_TO_PARENT, -0.35f, Animation.RELATIVE_TO_SELF, 0f));
        titleAnim.addAnimation(new ScaleAnimation(
                0.76f, 1f, 0.76f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f));
        titleAnim.addAnimation(new AlphaAnimation(0f, 1f));
        heroTitle.startAnimation(titleAnim);

        // 2. "26.0.1" rises smoothly below title (420 - 850ms)
        AnimationSet verAnim = new AnimationSet(true);
        verAnim.setInterpolator(new DecelerateInterpolator(1.8f));
        verAnim.setStartOffset(420);
        verAnim.setDuration(430);
        verAnim.setFillAfter(true);
        verAnim.addAnimation(new TranslateAnimation(
                Animation.RELATIVE_TO_SELF, 0f, Animation.RELATIVE_TO_SELF, 0f,
                Animation.RELATIVE_TO_SELF, 1.1f, Animation.RELATIVE_TO_SELF, 0f));
        verAnim.addAnimation(new AlphaAnimation(0f, 1f));
        heroVer.startAnimation(verAnim);

        // 3. Top header ("Готово к работе") slides down into place (780 - 1180ms)
        animHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || step != 3 || headerBar == null) return;
                headerBar.setVisibility(View.VISIBLE);
                AnimationSet hdrAnim = new AnimationSet(true);
                hdrAnim.setInterpolator(new DecelerateInterpolator(1.8f));
                hdrAnim.setDuration(400);
                hdrAnim.setFillAfter(true);
                hdrAnim.addAnimation(new TranslateAnimation(
                        Animation.RELATIVE_TO_SELF, 0f, Animation.RELATIVE_TO_SELF, 0f,
                        Animation.RELATIVE_TO_SELF, -1.0f, Animation.RELATIVE_TO_SELF, 0f));
                hdrAnim.addAnimation(new AlphaAnimation(0f, 1f));
                headerBar.startAnimation(hdrAnim);
            }
        }, 780);

        // 4. Summary cards cascade in one-by-one (1080ms+)
        animHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || step != 3) return;
                detailsBox.setVisibility(View.VISIBLE);
                ThemeHelper.animateStaggeredChildren(detailsBox, 0, 75);
            }
        }, 1080);

        // 5. Back & Start buttons unlock and fade in cleanly last (1680ms)
        animHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || step != 3) return;
                summaryAnimating = false;
                if (summaryContainer.getParent() instanceof android.widget.ScrollView) {
                    ((android.widget.ScrollView) summaryContainer.getParent()).setOnTouchListener(null);
                }
                backBtn.setVisibility(View.VISIBLE);
                backBtn.setEnabled(true);
                nextBtn.setVisibility(View.VISIBLE);
                nextBtn.setEnabled(true);
                AlphaAnimation btnFade = new AlphaAnimation(0f, 1f);
                btnFade.setDuration(400);
                btnFade.setFillAfter(true);
                backBtn.startAnimation(btnFade);
                nextBtn.startAnimation(btnFade);
            }
        }, 1680);
    }

    private void addSummaryRow(LinearLayout target, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        int vPad = ThemeHelper.dp(this, 8);
        int hPad = ThemeHelper.dp(this, 12);
        row.setPadding(hPad, vPad, hPad, vPad);
        boolean isOrig = ThemeHelper.isOriginal(this);
        if (isOrig) {
            ThemeHelper.styleOriginalRow(this, row);
        }

        TextView lbl = new TextView(this);
        lbl.setText(label);
        lbl.setTextAppearance(this, android.R.style.TextAppearance_Small);
        lbl.setTextColor(ThemeHelper.accentColor(this));
        row.addView(lbl);

        TextView val = new TextView(this);
        val.setText(value);
        val.setTextAppearance(this, android.R.style.TextAppearance_Medium);
        row.addView(val);

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        if (isOrig) {
            rlp.bottomMargin = ThemeHelper.dp(this, 6);
            target.addView(row, rlp);
        } else {
            target.addView(row, rlp);
            View div = new View(this);
            div.setBackgroundColor(0x33888888);
            target.addView(div, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
        }
    }

    private void testConnection() {
        String raw = serverInput.getText().toString().trim();
        if (raw.length() == 0) {
            Dialogs.showError(this,
                    Strings.t(this, "Адрес сервера", "Server URL"),
                    Strings.t(this, "Введите адрес сервера каталога.", "Please enter a catalog server URL."));
            return;
        }
        final String url = Prefs.normalizeServerUrl(raw);
        serverInput.setText(url);
        testBtn.setEnabled(false);
        testStatus.setText(Strings.t(this, "Проверка...", "Testing..."));
        final Handler h = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                final ApiClient.TestResult tr = ApiClient.testConnectionDetailed(InitActivity.this, url);
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing()) return;
                        testBtn.setEnabled(true);
                        if (tr.ok) {
                            String okMsg = Strings.t(InitActivity.this,
                                    "Подключено (" + tr.elapsedMs + " мс, приложений: " + tr.appCount + ", категорий: " + tr.categoryCount + ")",
                                    "Connected (" + tr.elapsedMs + " ms, apps: " + tr.appCount + ", categories: " + tr.categoryCount + ")");
                            testStatus.setText(okMsg);
                            Dialogs.showInfo(InitActivity.this,
                                    Strings.t(InitActivity.this, "Соединение установлено", "Connection Succeeded"),
                                    okMsg);
                        } else {
                            testStatus.setText(Strings.t(InitActivity.this, "Ошибка: ", "Failed: ") + tr.error);
                            Dialogs.showErrorWithRetry(InitActivity.this,
                                    Strings.t(InitActivity.this, "Ошибка подключения", "Connection Failed"),
                                    tr.error,
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            testConnection();
                                        }
                                    });
                        }
                    }
                });
            }
        }).start();
    }

    private void finishSetup() {
        Prefs.setLanguage(this, rbRu.isChecked() ? "ru" : "en");
        saveThemeChoice();
        Prefs.setServerUrl(this, serverInput.getText().toString());
        Prefs.setInitialized(this, true);
        SyncReceiver.schedule(this);

        Intent i = new Intent(this, MainActivity.class);
        if (getIntent() != null && getIntent().getData() != null) {
            i.setAction(getIntent().getAction());
            i.setData(getIntent().getData());
        }
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
        finish();
    }
}
