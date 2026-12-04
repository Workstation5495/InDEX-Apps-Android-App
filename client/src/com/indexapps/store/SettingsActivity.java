package com.indexapps.store;

import com.indexapps.client.R;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.CheckBoxPreference;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import org.json.JSONObject;

/**
 * Native Android PreferenceActivity for InDEX Apps v26.0.1.
 */
@SuppressWarnings("deprecation")
public class SettingsActivity extends PreferenceActivity {
    private static final int REQ_PICK_BANNER = 201;
    private static final int REQ_PICK_ICON = 202;
    private PreferenceScreen activeSubScreen;
    private String activeSubKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyActivityTheme(this, true);
        ThemeHelper.applyOrientation(this);
        super.onCreate(savedInstanceState);

        getPreferenceManager().setSharedPreferencesName("index_apps_prefs");
        addPreferencesFromResource(R.xml.preferences);

        if (ThemeHelper.isOriginal(this)) {
            getWindow().getDecorView().setBackgroundColor(ThemeHelper.origBgColor(this));
            getListView().setCacheColorHint(0);
        }
        ThemeHelper.applyListAnimation(getListView());
        if (Build.VERSION.SDK_INT >= 11) {
            HoloBar.enableHomeUp(this, Strings.settingsTitle(this));
        } else {
            setTitle(Strings.settingsTitle(this));
        }

        setupPreferences();
        setResult(RESULT_OK);

        final String reopenKey = getIntent() != null ? getIntent().getStringExtra("open_cat_key") : null;
        if (reopenKey != null && reopenKey.length() > 0) {
            getIntent().removeExtra("open_cat_key");
            getListView().post(new Runnable() {
                @Override
                public void run() {
                    if (isFinishing()) return;
                    Preference target = findPreference(reopenKey);
                    if (target instanceof PreferenceScreen) {
                        PreferenceScreen root = getPreferenceScreen();
                        for (int i = 0; i < root.getPreferenceCount(); i++) {
                            if (root.getPreference(i) == target) {
                                root.onItemClick(getListView(), null, i, 0);
                                styleSubScreen((PreferenceScreen) target);
                                break;
                            }
                        }
                    }
                }
            });
        }
    }

    @Override
    public boolean onPreferenceTreeClick(PreferenceScreen preferenceScreen, Preference preference) {
        boolean handled = super.onPreferenceTreeClick(preferenceScreen, preference);
        if (preference instanceof PreferenceScreen) {
            styleSubScreen((PreferenceScreen) preference);
        }
        return handled;
    }

    private void styleSubScreen(PreferenceScreen ps) {
        activeSubScreen = ps;
        activeSubKey = ps.getKey();
        Dialog dlg = activeSubScreen.getDialog();
        if (dlg != null) {
            if (ThemeHelper.isOriginal(this)) {
                dlg.getWindow().getDecorView().setBackgroundColor(ThemeHelper.origBgColor(this));
                android.view.View lv = dlg.findViewById(android.R.id.list);
                if (lv instanceof android.widget.ListView) {
                    ((android.widget.ListView) lv).setCacheColorHint(0);
                    ThemeHelper.applyListAnimation((android.widget.ListView) lv);
                }
            }
            if (Build.VERSION.SDK_INT >= 11) {
                HoloBar.styleDialogActionBar(this, dlg, ps.getTitle());
            }
        }
    }

    @Override
    protected void onDestroy() {
        try {
            if (activeSubScreen != null && activeSubScreen.getDialog() != null
                    && activeSubScreen.getDialog().isShowing()) {
                activeSubScreen.getDialog().dismiss();
            }
        } catch (Exception ignored) {}
        super.onDestroy();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        if (requestCode == REQ_PICK_BANNER) {
            savePickedImageAsync(uri, Prefs.getCustomBannerFile(this), 800, false,
                    Strings.t(this, "Баннер обновлён", "Banner Updated"),
                    Strings.t(this, "Новый баннер сохранён и появится на главном экране.", "Your custom banner has been saved."),
                    null);
        } else if (requestCode == REQ_PICK_ICON) {
            savePickedImageAsync(uri, Prefs.getCustomIconFile(this), 192, false,
                    Strings.t(this, "Иконка обновлена", "Icon Updated"),
                    Strings.t(this, "Новая иконка сохранена для шапки магазина.", "Your custom header icon has been saved."),
                    null);
        }
    }

    private void bindList(String key, CharSequence[] entries, CharSequence[] values, String currentVal,
                          final Preference.OnPreferenceChangeListener extra) {
        bindList(key, entries, values, currentVal, null, extra);
    }

    private void bindList(String key, CharSequence[] entries, CharSequence[] values, String currentVal,
                          String fallbackSummary,
                          final Preference.OnPreferenceChangeListener extra) {
        final ListPreference lp = (ListPreference) findPreference(key);
        if (lp == null) return;
        lp.setEntries(entries);
        lp.setEntryValues(values);
        boolean found = false;
        if (currentVal != null) {
            for (CharSequence v : values) {
                if (currentVal.equals(String.valueOf(v))) {
                    found = true;
                    break;
                }
            }
        }
        if (found) {
            lp.setValue(currentVal);
            lp.setSummary(lp.getEntry());
        } else {
            lp.setValue(null);
            lp.setSummary(fallbackSummary != null ? fallbackSummary : "");
        }
        lp.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
            @Override
            public boolean onPreferenceChange(Preference p, Object newVal) {
                if (extra != null) {
                    boolean persist = extra.onPreferenceChange(p, newVal);
                    if (persist) {
                        lp.setValue(String.valueOf(newVal));
                        lp.setSummary(lp.getEntry());
                    }
                    return persist;
                }
                lp.setValue(String.valueOf(newVal));
                lp.setSummary(lp.getEntry());
                return true;
            }
        });
    }

    private void setupPreferences() {
        localizeTitles();

        // 1. General
        bindList("language",
                new CharSequence[]{"English", "Русский"},
                new CharSequence[]{"en", "ru"},
                Prefs.getLanguage(this),
                new Preference.OnPreferenceChangeListener() {
                    @Override
                    public boolean onPreferenceChange(Preference p, Object newVal) {
                        Prefs.setLanguage(SettingsActivity.this, String.valueOf(newVal));
                        recreateSelf();
                        return true;
                    }
                });

        String curDesign = Prefs.getDesignMode(this);
        bindList("design_mode",
                new CharSequence[]{"InDEX Dark", "InDEX Light"},
                new CharSequence[]{Prefs.DESIGN_ORIG_DARK, Prefs.DESIGN_ORIG_LIGHT},
                curDesign,
                new Preference.OnPreferenceChangeListener() {
                    @Override
                    public boolean onPreferenceChange(Preference p, Object newVal) {
                        Prefs.setDesignMode(SettingsActivity.this, String.valueOf(newVal));
                        recreateSelf();
                        return true;
                    }
                });

        bindList("screen_orientation",
                new CharSequence[]{
                        Strings.t(this, "Портретная (фиксированная)", "Portrait (Locked)"),
                        Strings.t(this, "Альбомная (фиксированная)", "Landscape (Locked)"),
                        Strings.t(this, "Автоповорот", "Auto-rotate")
                },
                new CharSequence[]{"portrait", "landscape", "sensor"},
                Prefs.getOrientation(this),
                new Preference.OnPreferenceChangeListener() {
                    @Override
                    public boolean onPreferenceChange(Preference p, Object newVal) {
                        ThemeHelper.applyOrientation(SettingsActivity.this, String.valueOf(newVal));
                        return true;
                    }
                });

        bindList("default_category",
                new CharSequence[]{
                        Strings.t(this, "Все", "All"),
                        Strings.t(this, "Приложения", "Apps"),
                        Strings.t(this, "Игры", "Games")
                },
                new CharSequence[]{"0", "1", "2"},
                String.valueOf(Prefs.getDefaultCategory(this)),
                null);

        bindList("default_sort",
                new CharSequence[]{
                        Strings.t(this, "По умолчанию", "Default Order"),
                        Strings.t(this, "Имя (А → Я)", "Name (A → Z)"),
                        Strings.t(this, "Имя (Я → А)", "Name (Z → A)"),
                        Strings.t(this, "Рейтинг (высокие)", "Rating (Highest)"),
                        Strings.t(this, "Размер (маленькие)", "Size (Smallest)"),
                        Strings.t(this, "Размер (большие)", "Size (Largest)"),
                        Strings.t(this, "Сначала новые", "Newest first"),
                        Strings.t(this, "Мин. версия Android", "Min Android")
                },
                new CharSequence[]{"0", "1", "2", "3", "4", "5", "6", "7"},
                String.valueOf(Prefs.getDefaultSort(this)),
                null);

        // 2. Banner & Header
        final EditTextPreference titlePref = (EditTextPreference) findPreference("custom_title");
        titlePref.setSummary(Prefs.getCustomTitle(this));
        titlePref.setText(Prefs.getCustomTitle(this));
        titlePref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
            @Override
            public boolean onPreferenceChange(Preference p, Object newVal) {
                Prefs.setCustomTitle(SettingsActivity.this, String.valueOf(newVal));
                String saved = Prefs.getCustomTitle(SettingsActivity.this);
                titlePref.setText(saved);
                titlePref.setSummary(saved);
                return false;
            }
        });

        findPreference("pref_pick_banner").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference p) {
                pickImage(REQ_PICK_BANNER);
                return true;
            }
        });

        findPreference("pref_reset_banner").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference p) {
                File f = Prefs.getCustomBannerFile(SettingsActivity.this);
                if (f.exists()) f.delete();
                Toast.makeText(SettingsActivity.this, Strings.t(SettingsActivity.this, "Баннер сброшен", "Banner reset"), Toast.LENGTH_SHORT).show();
                return true;
            }
        });

        Preference nyPref = findPreference("new_year_icon");
        if (nyPref != null) {
            nyPref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference p, Object newVal) {
                    boolean enabled = Boolean.TRUE.equals(newVal);
                    Prefs.applyLauncherIconAlias(SettingsActivity.this, enabled);
                    if (Build.VERSION.SDK_INT >= 14) {
                        File cf = Prefs.getCustomIconFile(SettingsActivity.this);
                        if (cf == null || !cf.exists()) {
                            HoloBar.setActionBarIcon(SettingsActivity.this,
                                    enabled ? R.drawable.ic_launcher_newyear : R.drawable.ic_launcher);
                        }
                    }
                    Toast.makeText(SettingsActivity.this,
                            enabled
                                    ? Strings.t(SettingsActivity.this, "Новогодняя иконка включена", "New Year icon enabled")
                                    : Strings.t(SettingsActivity.this, "Обычная иконка восстановлена", "Default icon restored"),
                            Toast.LENGTH_SHORT).show();
                    return true;
                }
            });
        }

        findPreference("pref_pick_icon").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference p) {
                pickImage(REQ_PICK_ICON);
                return true;
            }
        });

        findPreference("pref_reset_icon").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference p) {
                File f = Prefs.getCustomIconFile(SettingsActivity.this);
                if (f.exists()) f.delete();
                Toast.makeText(SettingsActivity.this, Strings.t(SettingsActivity.this, "Иконка сброшена", "Icon reset"), Toast.LENGTH_SHORT).show();
                return true;
            }
        });

        // 3. Catalog & List
        bindList("list_icon_size",
                new CharSequence[]{
                        Strings.t(this, "36dp (Маленькие)", "36dp (Small)"),
                        Strings.t(this, "48dp (Обычные)", "48dp (Normal)"),
                        Strings.t(this, "60dp (Крупные)", "60dp (Large)")
                },
                new CharSequence[]{"36", "48", "60"},
                String.valueOf(Prefs.getListIconSizeDp(this)),
                null);

        // 4. Server & Network
        final EditTextPreference serverPref = (EditTextPreference) findPreference("server_url");
        serverPref.setSummary(Prefs.getServerUrl(this));
        serverPref.setText(Prefs.getServerUrl(this));
        serverPref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
            @Override
            public boolean onPreferenceChange(Preference p, Object newVal) {
                String raw = newVal != null ? String.valueOf(newVal).trim() : "";
                if (raw.length() == 0) {
                    Dialogs.showError(SettingsActivity.this,
                            Strings.t(SettingsActivity.this, "Адрес сервера", "Server URL"),
                            Strings.t(SettingsActivity.this, "Адрес сервера не может быть пустым.", "Server URL cannot be empty."));
                    return false;
                }
                if (!raw.startsWith("http://") && !raw.startsWith("https://")) {
                    raw = "http://" + raw;
                }
                Prefs.setServerUrl(SettingsActivity.this, raw);
                CatalogCache.clear(SettingsActivity.this);
                ApiClient.clearPackageIdCache();
                String saved = Prefs.getServerUrl(SettingsActivity.this);
                serverPref.setText(saved);
                serverPref.setSummary(saved);
                Toast.makeText(SettingsActivity.this,
                        Strings.t(SettingsActivity.this, "Сервер обновлён", "Server updated"),
                        Toast.LENGTH_SHORT).show();
                return false;
            }
        });

        findPreference("pref_test_server").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference p) {
                testServer(Prefs.getServerUrl(SettingsActivity.this));
                return true;
            }
        });

        bindList("network_timeout",
                new CharSequence[]{
                        Strings.t(this, "5 сек", "5s"),
                        Strings.t(this, "8 сек", "8s"),
                        Strings.t(this, "15 сек", "15s"),
                        Strings.t(this, "30 сек", "30s")
                },
                new CharSequence[]{"5000", "8000", "15000", "30000"},
                String.valueOf(Prefs.getNetworkTimeoutMs(this)),
                null);

        bindList("network_retries",
                new CharSequence[]{"1", "2", "3", "4", "5"},
                new CharSequence[]{"1", "2", "3", "4", "5"},
                String.valueOf(Prefs.getNetworkRetries(this)),
                null);

        bindList("user_agent_mode",
                new CharSequence[]{"InDEX-Apps/26.0.1", "Android-Finsky/3.4.7", "Dalvik/1.6.0 (Android)"},
                new CharSequence[]{"index", "finsky", "dalvik"},
                Prefs.getUserAgentMode(this),
                null);

        findPreference("pref_server_stats").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference p) {
                showDeviceStats();
                return true;
            }
        });

        // 5. Downloads & Storage
        Preference dlFolderPref = findPreference("pref_open_dl_folder");
        dlFolderPref.setSummary(DownloadService.getApkDir().getAbsolutePath());
        dlFolderPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference p) {
                File dir = DownloadService.getApkDir();
                File[] files = dir.listFiles();
                int count = 0;
                long totalBytes = 0;
                if (files != null) {
                    for (File f : files) {
                        if (f.isFile()) {
                            count++;
                            totalBytes += f.length();
                        }
                    }
                }
                Dialogs.showInfo(SettingsActivity.this,
                        Strings.t(SettingsActivity.this, "Папка загрузок", "Download Folder"),
                        dir.getAbsolutePath() + "\n\n"
                                + Strings.t(SettingsActivity.this, "Файлов: ", "Files: ") + count
                                + " (" + (totalBytes / 1024) + " KB)");
                return true;
            }
        });

        findPreference("pref_clear_cache").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference p) {
                Toast.makeText(SettingsActivity.this,
                        Strings.t(SettingsActivity.this, "Очистка кэша...", "Clearing cache..."),
                        Toast.LENGTH_SHORT).show();
                final Handler h = new Handler(Looper.getMainLooper());
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        long bytes = ImageLoader.get(SettingsActivity.this).getCacheSizeBytes();
                        ImageLoader.get(SettingsActivity.this).clearCache();
                        CatalogCache.clear(SettingsActivity.this);
                        ApiClient.clearPackageIdCache();
                        File[] apks = DownloadService.getApkDir().listFiles();
                        if (apks != null) {
                            for (File f : apks) {
                                bytes += f.length();
                                f.delete();
                            }
                        }
                        final long freedKb = bytes / 1024;
                        h.post(new Runnable() {
                            @Override
                            public void run() {
                                if (isFinishing()) return;
                                Toast.makeText(SettingsActivity.this,
                                        Strings.t(SettingsActivity.this, "Очищено: ", "Freed: ") + freedKb + " KB",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                }).start();
                return true;
            }
        });

        // 6. Notifications & Background
        final CheckBoxPreference bgSyncPref = (CheckBoxPreference) findPreference("bg_sync_enabled");
        final ListPreference bgHoursPref = (ListPreference) findPreference("bg_sync_hours_str");
        bgSyncPref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
            @Override
            public boolean onPreferenceChange(Preference p, Object newVal) {
                boolean enabled = Boolean.TRUE.equals(newVal);
                Prefs.setBgSyncEnabled(SettingsActivity.this, enabled);
                if (enabled && Prefs.getBgSyncIntervalHours(SettingsActivity.this) <= 0) {
                    Prefs.setBgSyncIntervalHours(SettingsActivity.this, 4);
                }
                if (bgHoursPref != null) {
                    String val = enabled ? String.valueOf(Prefs.getBgSyncIntervalHours(SettingsActivity.this)) : "0";
                    bgHoursPref.setValue(val);
                    bgHoursPref.setSummary(bgHoursPref.getEntry());
                }
                SyncReceiver.schedule(SettingsActivity.this, true);
                if (!enabled) {
                    android.app.NotificationManager nm = (android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                    if (nm != null) nm.cancel(SyncService.NOTIF_RECOMMENDATION_ID);
                }
                return true;
            }
        });

        String curHours = Prefs.isBgSyncEnabled(this) ? String.valueOf(Prefs.getBgSyncIntervalHours(this)) : "0";
        bindList("bg_sync_hours_str",
                new CharSequence[]{
                        Strings.t(this, "Выключено", "Disabled"),
                        Strings.t(this, "1 час", "1h"),
                        Strings.t(this, "2 часа", "2h"),
                        Strings.t(this, "4 часа", "4h"),
                        Strings.t(this, "8 часов", "8h"),
                        Strings.t(this, "12 часов", "12h"),
                        Strings.t(this, "24 часа", "24h")
                },
                new CharSequence[]{"0", "1", "2", "4", "8", "12", "24"},
                curHours,
                new Preference.OnPreferenceChangeListener() {
                    @Override
                    public boolean onPreferenceChange(Preference p, Object newVal) {
                        int h = 4;
                        try { h = Integer.parseInt(String.valueOf(newVal)); } catch (Exception ignored) {}
                        if (h <= 0) {
                            Prefs.setBgSyncEnabled(SettingsActivity.this, false);
                            bgSyncPref.setChecked(false);
                            android.app.NotificationManager nm = (android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                            if (nm != null) nm.cancel(SyncService.NOTIF_RECOMMENDATION_ID);
                        } else {
                            Prefs.setBgSyncEnabled(SettingsActivity.this, true);
                            Prefs.setBgSyncIntervalHours(SettingsActivity.this, h);
                            bgSyncPref.setChecked(true);
                        }
                        SyncReceiver.schedule(SettingsActivity.this, true);
                        return true;
                    }
                });

        findPreference("pref_sync_now").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference p) {
                Intent si = new Intent(SettingsActivity.this, SyncService.class);
                si.putExtra(SyncService.EXTRA_MANUAL, true);
                startService(si);
                Toast.makeText(SettingsActivity.this, Strings.t(SettingsActivity.this, "Проверка запущена", "Check-in started"), Toast.LENGTH_SHORT).show();
                return true;
            }
        });

        // 7. Account
        Preference accManage = findPreference("pref_account_manage");
        if (accManage != null) {
            accManage.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                @Override
                public boolean onPreferenceClick(Preference p) {
                    AccountHelper.showAccountDialog(SettingsActivity.this, new Runnable() {
                        @Override
                        public void run() {
                            updateAccountUi();
                        }
                    });
                    return true;
                }
            });
        }
        Preference accLogout = findPreference("pref_account_logout");
        if (accLogout != null) {
            accLogout.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                @Override
                public boolean onPreferenceClick(Preference p) {
                    ApiClient.logoutAccountRemote(SettingsActivity.this,
                            Prefs.getServerUrl(SettingsActivity.this),
                            Prefs.getAccountToken(SettingsActivity.this));
                    Prefs.logoutAccount(SettingsActivity.this);
                    updateAccountUi();
                    Toast.makeText(SettingsActivity.this,
                            Strings.t(SettingsActivity.this, "Вы вышли из аккаунта", "Signed out"),
                            Toast.LENGTH_SHORT).show();
                    return true;
                }
            });
        }
        updateAccountUi();

        // 8. Info & Reset
        findPreference("pref_open_about").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference p) {
                startActivity(new Intent(SettingsActivity.this, AboutActivity.class));
                return true;
            }
        });

        findPreference("pref_factory_reset").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference p) {
                confirmReset();
                return true;
            }
        });
    }

    private void localizeTitles() {
        Preference pGen = findPreference("cat_general");
        pGen.setTitle(Strings.t(this, "Основные и тема", "General & Theme"));
        pGen.setSummary(Strings.t(this, "Язык, тема оформления, ориентация, сортировка", "Language, theme, orientation, startup sort"));
        findPreference("language").setTitle(Strings.t(this, "Язык", "Language"));
        findPreference("design_mode").setTitle(Strings.t(this, "Тема оформления", "Theme"));
        findPreference("screen_orientation").setTitle(Strings.t(this, "Ориентация экрана", "Screen Orientation"));
        findPreference("default_category").setTitle(Strings.t(this, "Категория при запуске", "Startup Category"));
        findPreference("default_sort").setTitle(Strings.t(this, "Сортировка по умолчанию", "Default Sort Order"));
        findPreference("confirm_exit").setTitle(Strings.t(this, "Подтверждать выход", "Confirm Before Exit"));

        Preference pBan = findPreference("cat_banner");
        pBan.setTitle(Strings.t(this, "Шапка, иконка и баннер", "Header, Icon & Banner"));
        pBan.setSummary(Strings.t(this, "Название, иконка магазина, опциональный баннер", "Store title, custom icon, optional banner"));
        findPreference("custom_title").setTitle(Strings.t(this, "Название магазина", "Store Title"));
        Preference nyPref = findPreference("new_year_icon");
        if (nyPref != null) {
            nyPref.setTitle(Strings.t(this, "Новогодняя иконка", "New Year Icon"));
            nyPref.setSummary(Strings.t(this,
                    "Праздничная иконка в шапке и меню приложений",
                    "Festive icon in header and app launcher"));
        }
        findPreference("pref_pick_icon").setTitle(Strings.t(this, "Выбрать свою иконку", "Choose Custom Icon"));
        findPreference("pref_reset_icon").setTitle(Strings.t(this, "Сбросить иконку", "Reset Icon"));
        findPreference("show_banner").setTitle(Strings.t(this, "Баннер на главном экране", "Show Banner"));
        findPreference("banner_border").setTitle(Strings.t(this, "Рамка баннера", "Banner Border"));
        findPreference("pref_pick_banner").setTitle(Strings.t(this, "Свой баннер", "Custom Banner"));
        findPreference("pref_reset_banner").setTitle(Strings.t(this, "Сбросить баннер", "Reset Banner"));

        Preference pCat = findPreference("cat_catalog");
        pCat.setTitle(Strings.t(this, "Каталог и список", "Catalog & List"));
        pCat.setSummary(Strings.t(this, "Фильтры, размер иконок, компактность, кэш", "Filters, icon size, compact rows, disk cache"));
        findPreference("hide_incompatible").setTitle(Strings.t(this, "Скрывать несовместимые", "Hide Incompatible Apps"));
        findPreference("show_meta_in_list").setTitle(Strings.t(this, "Версия и размер в списке", "Show Version & Size"));
        findPreference("show_dev_in_list").setTitle(Strings.t(this, "Показывать разработчика", "Show Developer Name"));
        findPreference("list_icon_size").setTitle(Strings.t(this, "Размер иконок списка", "List Icon Size"));
        findPreference("compact_rows").setTitle(Strings.t(this, "Компактные строки", "Compact List Rows"));
        findPreference("auto_refresh_resume").setTitle(Strings.t(this, "Автообновление при возврате", "Auto-refresh on Resume"));
        findPreference("enable_image_cache").setTitle(Strings.t(this, "Кэшировать картинки на диск", "Disk Image Cache"));

        Preference pSrv = findPreference("cat_server");
        pSrv.setTitle(Strings.t(this, "Сервер и подключение", "Server & Connection"));
        pSrv.setSummary(Strings.t(this, "Адрес каталога, проверка связи, таймаут, User-Agent", "Catalog server, connection test, timeout, User-Agent"));
        findPreference("server_url").setTitle(Strings.t(this, "Адрес каталога", "Catalog Server"));
        findPreference("pref_test_server").setTitle(Strings.t(this, "Проверить соединение", "Test Connection"));
        findPreference("network_timeout").setTitle(Strings.t(this, "Ожидание ответа", "Connection Timeout"));
        Preference retryPref = findPreference("network_retries");
        if (retryPref != null) {
            retryPref.setTitle(Strings.t(this, "Автоповтор запроса", "Auto-retry Attempts"));
        }
        findPreference("user_agent_mode").setTitle(Strings.t(this, "Идентификация клиента", "Client Identity"));
        findPreference("verify_sha256").setTitle(Strings.t(this, "Проверка целостности APK", "Verify APK Integrity"));
        findPreference("pref_server_stats").setTitle(Strings.t(this, "Состояние устройства и кэша", "Device & Cache Info"));

        Preference pDl = findPreference("cat_downloads");
        pDl.setTitle(Strings.t(this, "Загрузки и память", "Downloads & Storage"));
        pDl.setSummary(Strings.t(this, "Wi-Fi, автоустановка, папка и очистка кэша", "Wi-Fi only, auto-install, folder & cache"));
        findPreference("wifi_only").setTitle(Strings.t(this, "Скачивать только по Wi-Fi", "Download over Wi-Fi Only"));
        findPreference("auto_install").setTitle(Strings.t(this, "Открывать установщик сразу", "Auto-launch Installer"));
        findPreference("delete_apk_after").setTitle(Strings.t(this, "Удалять старые APK перед загрузкой", "Clean Old APKs Before Download"));
        findPreference("keep_dl_notif").setTitle(Strings.t(this, "Уведомлять после загрузки", "Keep Completion Notification"));
        findPreference("pref_open_dl_folder").setTitle(Strings.t(this, "Папка загрузок", "Download Folder"));
        findPreference("pref_clear_cache").setTitle(Strings.t(this, "Очистить кэш и загруженные APK", "Clear Cache & Downloaded APKs"));

        Preference pSync = findPreference("cat_sync");
        pSync.setTitle(Strings.t(this, "Уведомления", "Notifications"));
        pSync.setSummary(Strings.t(this, "Рекомендации, звук, вибрация, интервал проверки", "Recommendations, sound, vibration, check interval"));
        findPreference("bg_sync_enabled").setTitle(Strings.t(this, "Показывать рекомендации", "Recommendation Notifications"));
        findPreference("notify_sound").setTitle(Strings.t(this, "Звук уведомлений", "Notification Sound"));
        findPreference("notify_vibrate").setTitle(Strings.t(this, "Вибрация уведомлений", "Notification Vibration"));
        findPreference("bg_sync_hours_str").setTitle(Strings.t(this, "Интервал проверки", "Check Interval"));
        findPreference("pref_sync_now").setTitle(Strings.t(this, "Проверить обновления сейчас", "Check Now"));

        Preference pAcc = findPreference("cat_account");
        if (pAcc != null) {
            pAcc.setTitle(Strings.t(this, "Аккаунт", "Account"));
            pAcc.setSummary(Prefs.isLoggedIn(this)
                    ? Strings.t(this, "Вход выполнен: ", "Signed in as: ") + Prefs.getAccountName(this)
                    : Strings.t(this, "Вход в аккаунт, профиль и веб-панель", "Sign in, profile and web console"));
            if (Build.VERSION.SDK_INT >= 11 && ThemeHelper.isLightTheme(this)) {
                HoloBar.setPrefIcon(pAcc, R.drawable.ic_clean_account_dark);
            }
        }
        Preference pAccManage = findPreference("pref_account_manage");
        if (pAccManage != null) pAccManage.setTitle(Strings.t(this, "Аккаунт OldMarket", "OldMarket Account"));
        Preference pAccOut = findPreference("pref_account_logout");
        if (pAccOut != null) pAccOut.setTitle(Strings.t(this, "Выйти из аккаунта", "Sign Out"));

        Preference pReset = findPreference("cat_reset");
        pReset.setTitle(Strings.aboutTitle(this));
        pReset.setSummary(Strings.t(this, "Версия, ссылки и сброс", "Version, links & reset"));
        if (Build.VERSION.SDK_INT >= 11 && ThemeHelper.isLightTheme(this)) {
            HoloBar.setPrefIcon(pReset, R.drawable.ic_clean_readme_dark);
        }
        findPreference("pref_open_about").setTitle(Strings.aboutTitle(this));
        findPreference("pref_factory_reset").setTitle(Strings.t(this, "Сбросить всё", "Reset All"));
    }

    private void showDeviceStats() {
        long cacheKb = ImageLoader.get(this).getCacheSizeBytes() / 1024;
        File[] apks = DownloadService.getApkDir().listFiles();
        int apkCount = apks != null ? apks.length : 0;
        new AlertDialog.Builder(this)
                .setTitle(Strings.t(this, "Устройство и кэш", "Device & Cache"))
                .setMessage(
                        Strings.t(this, "Модель: ", "Model: ") + Build.MODEL + "\n"
                                + "Android: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n"
                                + Strings.t(this, "Кэш картинок: ", "Image cache: ") + cacheKb + " KB\n"
                                + Strings.t(this, "Сохранённых APK: ", "Saved APKs: ") + apkCount)
                .setPositiveButton("OK", null)
                .show();
    }

    private void recreateSelf() {
        try {
            if (activeSubScreen != null && activeSubScreen.getDialog() != null
                    && activeSubScreen.getDialog().isShowing()) {
                activeSubScreen.getDialog().dismiss();
            }
        } catch (Exception ignored) {}
        Intent i = new Intent(this, SettingsActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_FORWARD_RESULT | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        if (activeSubKey != null && activeSubKey.length() > 0) {
            i.putExtra("open_cat_key", activeSubKey);
        }
        startActivity(i);
        finish();
        overridePendingTransition(0, 0);
    }

    private void pickImage(int reqCode) {
        try {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("image/*");
            startActivityForResult(Intent.createChooser(i, Strings.t(this, "Выберите изображение", "Select Image")), reqCode);
        } catch (Exception e) {
            Dialogs.showError(this,
                    Strings.t(this, "Галерея недоступна", "Gallery Unavailable"),
                    Strings.t(this, "На устройстве не найдено приложение для выбора изображений.", "No image picker app found on this device."));
        }
    }

    private void savePickedImageAsync(final Uri uri, final File target, final int maxWidth,
                                      final boolean squareCrop, final String okTitle,
                                      final String okMsg, final Runnable onDone) {
        final Handler h = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                InputStream is = null;
                FileOutputStream fos = null;
                Bitmap raw = null;
                Bitmap cropped = null;
                Bitmap out = null;
                boolean ok = false;
                String err = null;
                try {
                    is = getContentResolver().openInputStream(uri);
                    BitmapFactory.Options bounds = new BitmapFactory.Options();
                    bounds.inJustDecodeBounds = true;
                    BitmapFactory.decodeStream(is, null, bounds);
                    if (is != null) { is.close(); is = null; }

                    int sample = 1;
                    while (bounds.outWidth / sample > maxWidth * 2 || bounds.outHeight / sample > maxWidth * 2) {
                        sample *= 2;
                    }
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inSampleSize = sample;
                    is = getContentResolver().openInputStream(uri);
                    raw = BitmapFactory.decodeStream(is, null, opts);
                    if (raw != null) {
                        Bitmap src = raw;
                        if (squareCrop) {
                            int s = Math.min(raw.getWidth(), raw.getHeight());
                            int x = (raw.getWidth() - s) / 2;
                            int y = (raw.getHeight() - s) / 2;
                            cropped = Bitmap.createBitmap(raw, x, y, s, s);
                            src = cropped;
                        }
                        out = src;
                        if (src.getWidth() > maxWidth) {
                            int hh = squareCrop ? maxWidth : Math.round(src.getHeight() * ((float) maxWidth / src.getWidth()));
                            out = Bitmap.createScaledBitmap(src, maxWidth, hh, true);
                        }
                        fos = new FileOutputStream(target);
                        out.compress(Bitmap.CompressFormat.PNG, 95, fos);
                        fos.flush();
                        ok = true;
                    }
                } catch (Throwable e) {
                    err = FdfeClient.describeError(SettingsActivity.this, e);
                } finally {
                    if (fos != null) try { fos.close(); } catch (Exception ignored) {}
                    if (is != null) try { is.close(); } catch (Exception ignored) {}
                    if (out != null && out != cropped && out != raw) out.recycle();
                    if (cropped != null && cropped != raw) cropped.recycle();
                    if (raw != null) raw.recycle();
                }
                final boolean fOk = ok;
                final String fErr = err;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing()) return;
                        if (fOk) {
                            if (okTitle != null && okMsg != null) {
                                Dialogs.showInfo(SettingsActivity.this, okTitle, okMsg);
                            }
                            if (onDone != null) onDone.run();
                        } else {
                            Dialogs.showError(SettingsActivity.this,
                                    Strings.t(SettingsActivity.this, "Ошибка изображения", "Image Error"),
                                    fErr != null ? fErr : Strings.t(SettingsActivity.this,
                                            "Не удалось прочитать выбранное изображение.",
                                            "Could not read the selected image."));
                        }
                    }
                });
            }
        }).start();
    }

    private void updateAccountUi() {
        Preference pAcc = findPreference("cat_account");
        Preference pManage = findPreference("pref_account_manage");
        Preference pLogout = findPreference("pref_account_logout");
        boolean logged = Prefs.isLoggedIn(this);
        if (pAcc != null) {
            pAcc.setSummary(logged
                    ? Strings.t(this, "Вход выполнен: ", "Signed in as: ") + Prefs.getAccountName(this)
                    : Strings.t(this, "Вход в аккаунт и аватарка", "Sign in and avatar"));
        }
        if (pManage != null) {
            pManage.setSummary(logged ? Prefs.getAccountName(this)
                    : Strings.t(this, "Нажмите для входа в аккаунт", "Tap to sign in"));
        }
        if (pLogout != null) {
            pLogout.setEnabled(logged);
        }
    }

    private void testServer(final String url) {
        Toast.makeText(this, Strings.t(this, "Проверка...", "Testing..."), Toast.LENGTH_SHORT).show();
        final Handler h = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                final ApiClient.TestResult res = ApiClient.testConnectionDetailed(SettingsActivity.this, url);
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing()) return;
                        if (res.ok) {
                            Dialogs.showInfo(SettingsActivity.this,
                                    Strings.t(SettingsActivity.this, "Соединение установлено", "Connection Succeeded"),
                                    Strings.t(SettingsActivity.this,
                                            "Сервер доступен.\nОтвет: " + res.elapsedMs + " мс\nПриложений на странице: " + res.appCount + "\nКатегорий: " + res.categoryCount,
                                            "Server reachable.\nLatency: " + res.elapsedMs + " ms\nApps loaded: " + res.appCount + "\nCategories: " + res.categoryCount));
                        } else {
                            Dialogs.showErrorWithRetry(SettingsActivity.this,
                                    Strings.t(SettingsActivity.this, "Ошибка подключения", "Connection Failed"),
                                    res.error,
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            testServer(url);
                                        }
                                    });
                        }
                    }
                });
            }
        }).start();
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle(Strings.t(this, "Сбросить всё", "Reset All"))
                .setMessage(Strings.t(this,
                        "Сбросить все настройки, иконку, баннер и открыть мастер настройки?",
                        "Reset all settings, custom icon/banner and open setup?"))
                .setPositiveButton(Strings.t(this, "Сбросить", "Reset"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Prefs.resetAll(SettingsActivity.this);
                        ImageLoader.get(SettingsActivity.this).clearCache();
                        CatalogCache.clear(SettingsActivity.this);
                        SyncReceiver.schedule(SettingsActivity.this, true);
                        Intent i = new Intent(SettingsActivity.this, InitActivity.class);
                        if (Build.VERSION.SDK_INT >= 11) {
                            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        } else {
                            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        }
                        startActivity(i);
                        finish();
                    }
                })
                .setNegativeButton(Strings.t(this, "Отмена", "Cancel"), null)
                .show();
    }
}
