package com.indexapps.store;

import com.indexapps.client.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;

/**
 * Shared Account UI helper (Login, Registration, Logout, Square Avatar with Green Border).
 * Used from both MainActivity (main menu) and SettingsActivity.
 */
public final class AccountHelper {
    private AccountHelper() {}

    public static Bitmap loadSquareGreenAvatarBitmap(Context ctx, int sizePx) {
        File avFile = Prefs.getAvatarFile(ctx);
        Bitmap src = null;
        if (avFile.exists() && avFile.length() > 0) {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(avFile.getAbsolutePath(), bounds);
            int sample = 1;
            while (bounds.outWidth / sample > sizePx * 2 || bounds.outHeight / sample > sizePx * 2) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            src = BitmapFactory.decodeFile(avFile.getAbsolutePath(), opts);
        }
        if (src == null) return null;
        Bitmap out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        int border = Math.max(1, sizePx / 24);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setFilterBitmap(true);
        c.drawBitmap(src, new Rect(0, 0, src.getWidth(), src.getHeight()),
                new Rect(border, border, sizePx - border, sizePx - border), p);
        Paint bp = new Paint();
        bp.setStyle(Paint.Style.STROKE);
        bp.setStrokeWidth(border * 2);
        bp.setColor(ThemeHelper.TEGRA_GREEN);
        c.drawRect(0, 0, sizePx, sizePx, bp);
        src.recycle();
        return out;
    }

    public static void showAccountDialog(final Activity act, final Runnable onUpdated) {
        if (act == null || act.isFinishing()) return;
        if (Prefs.isLoggedIn(act)) {
            showProfileDialog(act, onUpdated);
            return;
        }
        showAuthDialog(act, onUpdated);
    }

    private static void showProfileDialog(final Activity act, final Runnable onUpdated) {
        LinearLayout root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = ThemeHelper.dp(act, 14);
        root.setPadding(pad, pad, pad, pad);

        LinearLayout avRow = new LinearLayout(act);
        avRow.setOrientation(LinearLayout.HORIZONTAL);
        avRow.setGravity(Gravity.CENTER_VERTICAL);
        final int avSz = ThemeHelper.dp(act, 64);
        final ImageView avView = new ImageView(act);
        Bitmap avBmp = loadSquareGreenAvatarBitmap(act, avSz);
        if (avBmp != null) {
            avView.setImageBitmap(avBmp);
        } else {
            avView.setImageResource(ThemeHelper.isLightTheme(act)
                    ? R.drawable.ic_clean_account_dark : R.drawable.ic_clean_account);
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(0x225C8A00);
            gd.setStroke(ThemeHelper.dp(act, 1), ThemeHelper.accentColor(act));
            avView.setBackgroundDrawable(gd);
            int ip = ThemeHelper.dp(act, 6);
            avView.setPadding(ip, ip, ip, ip);
        }
        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(avSz, avSz);
        avLp.rightMargin = ThemeHelper.dp(act, 12);
        avRow.addView(avView, avLp);

        LinearLayout infoCol = new LinearLayout(act);
        infoCol.setOrientation(LinearLayout.VERTICAL);
        TextView nameTv = new TextView(act);
        nameTv.setText(Prefs.getAccountName(act));
        nameTv.setTextSize(18);
        nameTv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        nameTv.setTextColor(ThemeHelper.accentColor(act));
        infoCol.addView(nameTv);

        String email = Prefs.getAccountEmail(act);
        if (email.length() > 0 && !email.equals(Prefs.getAccountName(act))) {
            TextView emailTv = new TextView(act);
            emailTv.setText(email);
            emailTv.setTextSize(13);
            if (android.os.Build.VERSION.SDK_INT < 11) emailTv.setTextColor(0xFFD0D6DC);
            infoCol.addView(emailTv);
        }
        int uid = Prefs.getAccountUserId(act);
        if (uid > 0) {
            TextView uidTv = new TextView(act);
            uidTv.setText("ID #" + uid);
            uidTv.setTextSize(12);
            if (android.os.Build.VERSION.SDK_INT < 11) uidTv.setTextColor(0xFFB0B8C0);
            infoCol.addView(uidTv);
        }
        avRow.addView(infoCol, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        root.addView(avRow);

        TextView srvTv = new TextView(act);
        srvTv.setPadding(0, ThemeHelper.dp(act, 10), 0, 0);
        srvTv.setTextSize(12);
        if (android.os.Build.VERSION.SDK_INT < 11) srvTv.setTextColor(0xFFB0B8C0);
        srvTv.setText(Strings.t(act, "Сервер: ", "Server: ") + Prefs.getServerUrl(act));
        root.addView(srvTv);

        Button webBtn = new Button(act);
        webBtn.setText(Strings.t(act, "Открыть веб-панель", "Open Web Console"));
        ThemeHelper.styleOriginalNeutralButton(act, webBtn);
        webBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    act.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://oldmarket.xyz")));
                } catch (Exception e) {
                    Dialogs.showInfo(act, "OldMarket", "http://oldmarket.xyz");
                }
            }
        });
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        wlp.topMargin = ThemeHelper.dp(act, 10);
        root.addView(webBtn, wlp);

        ScrollView sv = new ScrollView(act);
        sv.addView(root);

        final AlertDialog dlg = new AlertDialog.Builder(act)
                .setTitle(Strings.t(act, "Профиль аккаунта", "Account Profile"))
                .setView(sv)
                .setPositiveButton(Strings.t(act, "Выйти", "Sign Out"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ApiClient.logoutAccountRemote(act, Prefs.getServerUrl(act), Prefs.getAccountToken(act));
                        Prefs.logoutAccount(act);
                        if (onUpdated != null) onUpdated.run();
                        Toast.makeText(act, Strings.t(act, "Вы вышли из аккаунта", "Signed out"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(Strings.t(act, "Закрыть", "Close"), null)
                .create();
        dlg.show();
        ThemeHelper.animateStaggeredChildren(root, 0, 50);
    }

    private static void showAuthDialog(final Activity act, final Runnable onUpdated) {
        LinearLayout root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = ThemeHelper.dp(act, 14);
        root.setPadding(pad, pad, pad, pad);

        LinearLayout avRow = new LinearLayout(act);
        avRow.setOrientation(LinearLayout.HORIZONTAL);
        avRow.setGravity(Gravity.CENTER_VERTICAL);
        int avSz = ThemeHelper.dp(act, 56);
        ImageView avView = new ImageView(act);
        Bitmap avBmp = loadSquareGreenAvatarBitmap(act, avSz);
        if (avBmp != null) {
            avView.setImageBitmap(avBmp);
        } else {
            avView.setImageResource(ThemeHelper.isLightTheme(act)
                    ? R.drawable.ic_clean_account_dark : R.drawable.ic_clean_account);
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(0x225C8A00);
            gd.setStroke(ThemeHelper.dp(act, 1), ThemeHelper.accentColor(act));
            avView.setBackgroundDrawable(gd);
            int ip = ThemeHelper.dp(act, 6);
            avView.setPadding(ip, ip, ip, ip);
        }
        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(avSz, avSz);
        avLp.rightMargin = ThemeHelper.dp(act, 12);
        avRow.addView(avView, avLp);

        final TextView statusTv = new TextView(act);
        if (android.os.Build.VERSION.SDK_INT < 11) statusTv.setTextColor(0xFFEAECEF);
        statusTv.setText(Prefs.isLoggedIn(act)
                ? Strings.t(act, "Вы вошли как: ", "Signed in as: ") + Prefs.getAccountName(act)
                : Strings.t(act, "Войдите в аккаунт OldMarket", "Sign in to your OldMarket account"));
        avRow.addView(statusTv);
        root.addView(avRow);

        final EditText userEt = new EditText(act);
        userEt.setHint(Strings.t(act, "Никнейм", "Username"));
        userEt.setText(Prefs.getAccountName(act));
        userEt.setSingleLine(true);
        root.addView(userEt);

        final EditText passEt = new EditText(act);
        passEt.setHint(Strings.t(act, "Пароль", "Password"));
        passEt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passEt.setSingleLine(true);
        root.addView(passEt);

        final LinearLayout captchaBox = new LinearLayout(act);
        captchaBox.setOrientation(LinearLayout.VERTICAL);
        captchaBox.setVisibility(android.view.View.GONE);
        captchaBox.setPadding(0, ThemeHelper.dp(act, 8), 0, 0);

        final ImageView captchaImg = new ImageView(act);
        captchaImg.setScaleType(ImageView.ScaleType.FIT_CENTER);
        captchaBox.addView(captchaImg, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, ThemeHelper.dp(act, 72)));

        final TextView captchaHint = new TextView(act);
        if (android.os.Build.VERSION.SDK_INT < 11) captchaHint.setTextColor(0xFFB0B8C0);
        captchaHint.setText(Strings.t(act, "Нажмите на картинку, чтобы обновить капчу", "Tap image to refresh captcha"));
        captchaHint.setTextSize(11);
        captchaBox.addView(captchaHint);

        final EditText captchaEt = new EditText(act);
        captchaEt.setHint(Strings.t(act, "Код с картинки", "Captcha code"));
        captchaEt.setSingleLine(true);
        captchaEt.setInputType(InputType.TYPE_CLASS_NUMBER);
        captchaBox.addView(captchaEt);
        root.addView(captchaBox);

        final boolean[] isRegister = new boolean[]{false};
        final String[] captchaId = new String[]{null};
        final Handler h = new Handler(Looper.getMainLooper());
        final Runnable loadCaptchaTask = new Runnable() {
            @Override
            public void run() {
                captchaHint.setText(Strings.t(act, "Загрузка капчи...", "Loading captcha..."));
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        final ApiClient.CaptchaResult cr = ApiClient.fetchAccountCaptcha(act, Prefs.getServerUrl(act));
                        final Bitmap bmp = (cr.ok && cr.imageBytes != null)
                                ? BitmapFactory.decodeByteArray(cr.imageBytes, 0, cr.imageBytes.length) : null;
                        h.post(new Runnable() {
                            @Override
                            public void run() {
                                if (act.isFinishing()) return;
                                if (cr.unsupported) {
                                    captchaId[0] = null;
                                    captchaBox.setVisibility(android.view.View.GONE);
                                } else if (bmp != null) {
                                    captchaId[0] = cr.id;
                                    captchaImg.setImageBitmap(bmp);
                                    captchaEt.setText("");
                                    captchaHint.setText(Strings.t(act, "Нажмите на картинку, чтобы обновить капчу", "Tap image to refresh captcha"));
                                    if (isRegister[0]) captchaBox.setVisibility(android.view.View.VISIBLE);
                                } else {
                                    captchaHint.setText(cr.error != null ? cr.error : Strings.t(act, "Ошибка загрузки капчи", "Captcha error"));
                                }
                            }
                        });
                    }
                }).start();
            }
        };
        captchaImg.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                loadCaptchaTask.run();
            }
        });

        ScrollView sv = new ScrollView(act);
        sv.addView(root);

        AlertDialog.Builder b = new AlertDialog.Builder(act)
                .setTitle(Strings.t(act, "Аккаунт", "Account"))
                .setView(sv)
                .setPositiveButton(Strings.t(act, "Войти", "Sign In"), null)
                .setNeutralButton(Strings.t(act, "Регистрация", "Register"), null)
                .setNegativeButton(Strings.t(act, "Закрыть", "Close"), null);
        final AlertDialog dlg = b.create();
        dlg.show();
        ThemeHelper.animateStaggeredChildren(root, 0, 45);
        final android.widget.Button okBtn = dlg.getButton(AlertDialog.BUTTON_POSITIVE);
        final android.widget.Button regBtn = dlg.getButton(AlertDialog.BUTTON_NEUTRAL);
        if (regBtn != null) {
            regBtn.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    isRegister[0] = !isRegister[0];
                    if (isRegister[0]) {
                        statusTv.setText(Strings.t(act, "Регистрация нового аккаунта", "Create a new account"));
                        if (okBtn != null) okBtn.setText(Strings.t(act, "Создать", "Create"));
                        regBtn.setText(Strings.t(act, "Есть аккаунт", "Sign In"));
                        captchaBox.setVisibility(android.view.View.VISIBLE);
                        loadCaptchaTask.run();
                    } else {
                        statusTv.setText(Strings.t(act, "Войдите в аккаунт OldMarket", "Sign in to your OldMarket account"));
                        if (okBtn != null) okBtn.setText(Strings.t(act, "Войти", "Sign In"));
                        regBtn.setText(Strings.t(act, "Регистрация", "Register"));
                        captchaBox.setVisibility(android.view.View.GONE);
                    }
                }
            });
        }
        if (okBtn != null) {
            okBtn.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    String u = userEt.getText().toString().trim();
                    String p = passEt.getText().toString();
                    String c = captchaEt.getText().toString().trim();
                    if (u.length() == 0 || p.length() == 0) {
                        Dialogs.showError(act, Strings.t(act, "Аккаунт", "Account"),
                                Strings.t(act, "Введите никнейм и пароль.", "Please enter username and password."));
                        return;
                    }
                    if (isRegister[0] && captchaBox.getVisibility() == android.view.View.VISIBLE && c.length() == 0) {
                        Dialogs.showError(act, Strings.t(act, "Регистрация", "Register"),
                                Strings.t(act, "Введите код с картинки.", "Please enter captcha code."));
                        return;
                    }
                    dlg.dismiss();
                    submitAuth(act, isRegister[0], u, "", p, captchaId[0], c, onUpdated);
                }
            });
        }
    }

    private static void submitAuth(final Activity act, final boolean register,
                                   final String user, final String email, final String pass,
                                   final String captchaId, final String captchaCode,
                                   final Runnable onUpdated) {
        Toast.makeText(act, Strings.t(act, "Выполняется...", "Connecting..."), Toast.LENGTH_SHORT).show();
        final Handler h = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                String url = Prefs.getServerUrl(act);
                final ApiClient.AuthResult res = register
                        ? ApiClient.registerAccount(act, url, user, email, pass, captchaId, captchaCode)
                        : ApiClient.loginAccount(act, url, user, pass);
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        if (act.isFinishing()) return;
                        if (res.ok) {
                            if (onUpdated != null) onUpdated.run();
                            Dialogs.showInfo(act,
                                    Strings.t(act, "Успешно", "Success"),
                                    Strings.t(act, "Добро пожаловать, ", "Welcome, ") + res.username);
                        } else if (res.unsupported) {
                            new AlertDialog.Builder(act)
                                    .setTitle(Strings.t(act, "Регистрация", "Registration"))
                                    .setMessage(res.error)
                                    .setPositiveButton(Strings.t(act, "Открыть сайт", "Open Website"),
                                            new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialog, int which) {
                                                    try {
                                                        act.startActivity(new android.content.Intent(
                                                                android.content.Intent.ACTION_VIEW,
                                                                android.net.Uri.parse("http://oldmarket.xyz")));
                                                    } catch (Exception ignored) {}
                                                }
                                            })
                                    .setNegativeButton("OK", null)
                                    .show();
                        } else {
                            Dialogs.showError(act,
                                    Strings.t(act, "Ошибка авторизации", "Auth Error"),
                                    res.error);
                        }
                    }
                });
            }
        }).start();
    }
}
