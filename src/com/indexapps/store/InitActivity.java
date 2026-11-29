package com.indexapps.store;

import com.indexapps.client.R;
import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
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
                i.putExtra("resume_step", step);
                finish();
                startActivity(i);
                overridePendingTransition(0, 0);
            }
        };
        rbOrigDark.setOnClickListener(themeClick);
        rbOrigLight.setOnClickListener(themeClick);
        rbHoloDark.setOnClickListener(themeClick);
        rbHoloLight.setOnClickListener(themeClick);
        rbClassicDark.setOnClickListener(themeClick);
        rbClassicLight.setOnClickListener(themeClick);

        testBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testConnection();
            }
        });

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (step > 0) {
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
                nextBtn.setText(Strings.t(this, "Завершить", "Finish"));
                buildDetailedSummary();
                break;
        }
    }

    private void buildDetailedSummary() {
        summaryContainer.removeAllViews();

        String langName = rbRu.isChecked() ? "Русский" : "English";
        String themeName = rbOrigLight.isChecked() ? "InDEX Light" : "InDEX Dark";
        String srv = serverInput.getText().toString().trim();
        if (srv.length() == 0) srv = Prefs.getServerUrl(this);

        addSummaryRow(Strings.t(this, "Приложение", "App"), "InDEX Apps 26.0.0");
        addSummaryRow(Strings.t(this, "Язык", "Language"), langName);
        addSummaryRow(Strings.t(this, "Тема", "Theme"), themeName);
        addSummaryRow(Strings.t(this, "Сервер каталога", "Catalog Server"), srv);
        addSummaryRow(Strings.t(this, "Устройство", "Device"),
                Build.MODEL + " (Android " + Build.VERSION.RELEASE + ")");

        TextView note = new TextView(this);
        note.setPadding(0, ThemeHelper.dp(this, 14), 0, 0);
        note.setTextAppearance(this, android.R.style.TextAppearance_Small);
        note.setText(Strings.t(this,
                "Нажмите «Завершить», чтобы открыть каталог. Дополнительные параметры доступны в меню Настройки.",
                "Tap Finish to open the store. Additional options are available in Settings."));
        summaryContainer.addView(note);
    }

    private void addSummaryRow(String label, String value) {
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
            summaryContainer.addView(row, rlp);
        } else {
            summaryContainer.addView(row, rlp);
            View div = new View(this);
            div.setBackgroundColor(0x33888888);
            summaryContainer.addView(div, new LinearLayout.LayoutParams(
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
        if (!raw.startsWith("http://") && !raw.startsWith("https://")) {
            raw = "http://" + raw;
            serverInput.setText(raw);
        }
        final String url = raw;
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
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
        finish();
    }
}
