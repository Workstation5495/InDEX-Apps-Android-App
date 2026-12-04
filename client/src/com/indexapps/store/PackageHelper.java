package com.indexapps.store;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import java.io.File;

/**
 * PackageManager & APK install/launch/uninstall helpers for Android 2.1 - 4.4.
 */
public final class PackageHelper {
    public static final int STATUS_NOT_INSTALLED = 0;
    public static final int STATUS_INSTALLED = 1;
    public static final int STATUS_UPDATE_AVAILABLE = 2;

    private PackageHelper() {}

    public static int getInstallStatus(Context ctx, AppItem item) {
        if (item == null || item.packageName == null || item.packageName.length() == 0) {
            return STATUS_NOT_INSTALLED;
        }
        try {
            PackageInfo info = ctx.getPackageManager().getPackageInfo(item.packageName, 0);
            if (info.versionCode < item.versionCode) {
                return STATUS_UPDATE_AVAILABLE;
            }
            return STATUS_INSTALLED;
        } catch (PackageManager.NameNotFoundException e) {
            return STATUS_NOT_INSTALLED;
        }
    }

    public static boolean isCompatible(AppItem item) {
        if (item == null) return false;
        if (item.minSdk > Build.VERSION.SDK_INT) return false;
        if (item.abi != null && item.abi.length() > 0 && !"universal".equalsIgnoreCase(item.abi)) {
            String devAbi = Build.CPU_ABI != null ? Build.CPU_ABI.toLowerCase(java.util.Locale.US) : "";
            String devAbi2 = Build.CPU_ABI2 != null ? Build.CPU_ABI2.toLowerCase(java.util.Locale.US) : "";
            String[] tokens = item.abi.toLowerCase(java.util.Locale.US).split("[,;\\s]+");
            boolean matched = false;
            for (String tok : tokens) {
                if (tok.length() == 0) continue;
                if ("universal".equals(tok) || "all".equals(tok) || "noarch".equals(tok)) {
                    matched = true;
                    break;
                }
                if (tok.equals(devAbi) || tok.equals(devAbi2)) {
                    matched = true;
                    break;
                }
                if ("armeabi".equals(tok) && ("armeabi-v7a".equals(devAbi) || "armeabi-v7a".equals(devAbi2))) {
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                return false;
            }
        }
        return true;
    }

    public static void installApk(Context ctx, File apkFile) {
        if (apkFile == null || !apkFile.exists()) {
            Dialogs.showError(ctx,
                    Strings.t(ctx, "Ошибка установки", "Install Error"),
                    Strings.t(ctx, "Файл APK не найден.", "APK file not found."));
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(Uri.fromFile(apkFile), "application/vnd.android.package-archive");
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Exception e) {
            Dialogs.showError(ctx,
                    Strings.t(ctx, "Ошибка установки", "Install Error"),
                    Strings.t(ctx, "Не удалось открыть установщик пакетов.", "Could not launch package installer."));
        }
    }

    public static void openApp(Context ctx, String packageName) {
        try {
            Intent launch = ctx.getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(launch);
            } else {
                Dialogs.showInfo(ctx,
                        Strings.t(ctx, "Запуск невозможен", "Cannot Open"),
                        Strings.t(ctx, "У приложения нет экрана запуска.", "App has no launchable activity."));
            }
        } catch (Exception e) {
            Dialogs.showError(ctx,
                    Strings.t(ctx, "Ошибка запуска", "Launch Error"),
                    Strings.t(ctx, "Не удалось запустить приложение.", "Could not launch app."));
        }
    }

    public static void uninstallApp(Context ctx, String packageName) {
        try {
            Intent intent = new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + packageName));
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Exception e) {
            Dialogs.showError(ctx,
                    Strings.t(ctx, "Ошибка удаления", "Uninstall Error"),
                    Strings.t(ctx, "Не удалось открыть удаление пакета.", "Could not open uninstaller."));
        }
    }
}
