package com.indexapps.store;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.lang.ref.WeakReference;

/**
 * Unified native AlertDialog error & info presenter (Android 2.3 - 4.4).
 * Replaces transient error Toasts with readable, actionable dialogs.
 */
public final class Dialogs {
    private static WeakReference<AlertDialog> lastErrorDialogRef;

    private Dialogs() {}

    private static void dismissPrevious() {
        try {
            AlertDialog prev = lastErrorDialogRef != null ? lastErrorDialogRef.get() : null;
            if (prev != null && prev.isShowing()) {
                prev.dismiss();
            }
        } catch (Exception ignored) {
        } finally {
            lastErrorDialogRef = null;
        }
    }

    public static void showError(Context ctx, String title, String message) {
        showErrorWithRetry(ctx, title, message, null);
    }

    public static void showErrorWithRetry(Context ctx, String title, String message, final Runnable onRetry) {
        showNetworkError(ctx, title, message, onRetry, null);
    }

    public static void showNetworkError(Context ctx, String title, String message,
                                        final Runnable onRetry, final Runnable onSettings) {
        if (ctx == null) return;
        String safeTitle = (title != null && title.length() > 0)
                ? title : Strings.t(ctx, "Ошибка", "Error");
        String safeMsg = (message != null && message.length() > 0)
                ? message : Strings.t(ctx, "Произошла неизвестная ошибка.", "An unknown error occurred.");

        if (!(ctx instanceof Activity) || Looper.myLooper() != Looper.getMainLooper()) {
            final Context appCtx = ctx.getApplicationContext();
            final String text = safeTitle + ": " + safeMsg;
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(appCtx, text, Toast.LENGTH_LONG).show();
                }
            });
            return;
        }
        Activity act = (Activity) ctx;
        if (act.isFinishing()) return;

        dismissPrevious();
        try {
            AlertDialog.Builder b = new AlertDialog.Builder(act)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setTitle(safeTitle)
                    .setMessage(safeMsg);

            if (onRetry != null) {
                b.setPositiveButton(Strings.t(act, "Повторить", "Retry"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        onRetry.run();
                    }
                });
                b.setNegativeButton(Strings.t(act, "Закрыть", "Close"), null);
            } else {
                b.setPositiveButton("OK", null);
            }

            if (onSettings != null) {
                b.setNeutralButton(Strings.settingsTitle(act), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        onSettings.run();
                    }
                });
            }

            lastErrorDialogRef = new WeakReference<AlertDialog>(b.show());
        } catch (Exception ignored) {}
    }

    public static void showInfo(Context ctx, String title, String message) {
        if (ctx == null) return;
        if (!(ctx instanceof Activity)) {
            Toast.makeText(ctx, message != null ? message : "", Toast.LENGTH_LONG).show();
            return;
        }
        Activity act = (Activity) ctx;
        if (act.isFinishing()) return;

        try {
            new AlertDialog.Builder(act)
                    .setIcon(android.R.drawable.ic_dialog_info)
                    .setTitle(title != null ? title : Prefs.getCustomTitle(act))
                    .setMessage(message != null ? message : "")
                    .setPositiveButton("OK", null)
                    .show();
        } catch (Exception ignored) {}
    }
}
