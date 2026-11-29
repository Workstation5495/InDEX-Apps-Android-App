package com.indexapps.store;

import android.content.Context;

/**
 * English (default) and Russian localization strings (clean Title Case, no ALL CAPS).
 */
public final class Strings {
    private Strings() {}

    public static boolean isRu(Context ctx) {
        return "ru".equals(Prefs.getLanguage(ctx));
    }

    public static String t(Context ctx, String ru, String en) {
        return isRu(ctx) ? ru : en;
    }

    public static String tabStore(Context ctx) {
        return t(ctx, "Приложения", "Apps");
    }

    public static String tabCategories(Context ctx) {
        return t(ctx, "Категории", "Categories");
    }

    public static String tabMyApps(Context ctx) {
        return t(ctx, "Установленные", "Installed");
    }

    public static String searchHint(Context ctx) {
        return t(ctx, "Поиск в InDEX Apps", "Search InDEX Apps");
    }

    public static String btnDownload(Context ctx) {
        return t(ctx, "Скачать", "Download");
    }

    public static String btnInstall(Context ctx) {
        return t(ctx, "Установить", "Install");
    }

    public static String btnUpdate(Context ctx) {
        return t(ctx, "Обновить", "Update");
    }

    public static String btnOpen(Context ctx) {
        return t(ctx, "Открыть", "Open");
    }

    public static String btnUninstall(Context ctx) {
        return t(ctx, "Удалить", "Uninstall");
    }

    public static String statusDownloading(Context ctx) {
        return t(ctx, "Загрузка", "Downloading");
    }

    public static String statusDownloaded(Context ctx) {
        return t(ctx, "Загрузка завершена — нажмите для установки", "Download complete — tap to install");
    }

    public static String statusDownloadFailed(Context ctx) {
        return t(ctx, "Ошибка загрузки", "Download failed");
    }

    public static String statusIncompatible(Context ctx) {
        return t(ctx, "Несовместимо (требуется Android ", "Incompatible (requires Android ");
    }

    public static String loadingCatalog(Context ctx) {
        return t(ctx, "Загрузка каталога...", "Loading catalog...");
    }

    public static String emptyList(Context ctx) {
        return t(ctx, "Приложения не найдены", "No applications found");
    }

    public static String settingsTitle(Context ctx) {
        return t(ctx, "Настройки", "Settings");
    }

    public static String aboutTitle(Context ctx) {
        return t(ctx, "О приложении", "About");
    }
}
