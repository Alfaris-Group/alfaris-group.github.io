package com.alfarislabs.sarraf;

import android.Manifest;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Base64;
import android.webkit.JavascriptInterface;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;

public class Bridge {
    private final MainActivity act;

    Bridge(MainActivity a) {
        act = a;
    }

    @JavascriptInterface
    public void shareText(String text) {
        act.runOnUiThread(() -> {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT, text);
            act.startActivity(Intent.createChooser(i, "Sarraf"));
        });
    }

    @JavascriptInterface
    public void shareImage(String dataUrl) {
        try {
            String b64 = dataUrl.substring(dataUrl.indexOf(',') + 1);
            byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
            File dir = new File(act.getCacheDir(), "share");
            if (!dir.exists()) dir.mkdirs();
            File f = new File(dir, "sarraf.png");
            try (FileOutputStream out = new FileOutputStream(f)) {
                out.write(bytes);
            }
            Uri uri = FileProvider.getUriForFile(act, "com.alfarislabs.sarraf.files", f);
            act.runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("image/png");
                i.putExtra(Intent.EXTRA_STREAM, uri);
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                act.startActivity(Intent.createChooser(i, "Sarraf"));
            });
        } catch (Exception ignored) {
        }
    }

    @JavascriptInterface
    public String notifPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && act.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return act.getSharedPreferences("sarraf", Context.MODE_PRIVATE).getBoolean("asked", false) ? "denied" : "default";
        }
        NotificationManager nm = (NotificationManager) act.getSystemService(Context.NOTIFICATION_SERVICE);
        return (nm != null && nm.areNotificationsEnabled()) ? "granted" : "denied";
    }

    @JavascriptInterface
    public void requestNotif() {
        if (Build.VERSION.SDK_INT >= 33) {
            act.getSharedPreferences("sarraf", Context.MODE_PRIVATE).edit().putBoolean("asked", true).apply();
            act.runOnUiThread(() -> act.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7));
        }
    }

    @JavascriptInterface
    public void notify(String title, String body) {
        Notifier.show(act, title, body);
    }

    @JavascriptInterface
    public void saveAlerts(String json) {
        act.getSharedPreferences("sarraf", Context.MODE_PRIVATE).edit().putString("alerts", json).apply();
    }

    @JavascriptInterface
    public String getAlerts() {
        return act.getSharedPreferences("sarraf", Context.MODE_PRIVATE).getString("alerts", "");
    }

    @JavascriptInterface
    public void vibrate(int ms) {
        try {
            Vibrator v = (Vibrator) act.getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null) v.vibrate(VibrationEffect.createOneShot(Math.max(1, ms), VibrationEffect.DEFAULT_AMPLITUDE));
        } catch (Exception ignored) {
        }
    }

    @JavascriptInterface
    public String version() {
        return BuildConfig.VERSION_NAME;
    }
}
