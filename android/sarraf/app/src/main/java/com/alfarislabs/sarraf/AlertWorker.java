package com.alfarislabs.sarraf;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** Checks the user's rate alerts in the background (every ~3 hours, when online). */
public class AlertWorker extends Worker {

    public AlertWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    static void schedule(Context ctx) {
        Constraints c = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
        PeriodicWorkRequest req = new PeriodicWorkRequest.Builder(AlertWorker.class, 3, TimeUnit.HOURS)
                .setConstraints(c)
                .build();
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork("sarraf-alerts", ExistingPeriodicWorkPolicy.KEEP, req);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context ctx = getApplicationContext();
        SharedPreferences sp = ctx.getSharedPreferences("sarraf", Context.MODE_PRIVATE);
        try {
            String raw = sp.getString("alerts", "");
            if (raw == null || raw.isEmpty()) return Result.success();
            JSONObject d = new JSONObject(raw);
            JSONArray list = d.optJSONArray("list");
            if (list == null || list.length() == 0) return Result.success();
            boolean any = false;
            for (int i = 0; i < list.length(); i++) if (list.getJSONObject(i).optBoolean("on")) any = true;
            if (!any) return Result.success();

            JSONObject rates = fetchRates();
            if (rates == null) return Result.retry();
            if (rates.has("EUR")) {
                double xof = rates.getDouble("EUR") * 655.957;
                rates.put("XOF", xof);
                rates.put("XAF", xof);
            }
            String lang = d.optString("lang", "bn");
            String title = "💱 " + ("fr".equals(lang) ? "Alerte de taux" : "en".equals(lang) ? "Rate alert" : "রেট অ্যালার্ট");
            boolean changed = false;
            for (int i = 0; i < list.length(); i++) {
                JSONObject al = list.getJSONObject(i);
                if (!al.optBoolean("on")) continue;
                String a = al.optString("a"), b = al.optString("b");
                if (!rates.has(a) || !rates.has(b)) continue;
                double r = rates.getDouble(b) / rates.getDouble(a);
                double v = al.optDouble("v");
                String cond = al.optString("cond");
                if (("above".equals(cond) && r >= v) || ("below".equals(cond) && r <= v)) {
                    al.put("on", false);
                    al.put("hitAt", System.currentTimeMillis());
                    al.put("hitRate", r);
                    changed = true;
                    String body = String.format(Locale.US, r >= 100 ? "1 %s = %.2f %s (%s %s)" : "1 %s = %.4f %s (%s %s)",
                            a, r, b, "above".equals(cond) ? "≥" : "≤", fmt(v));
                    Notifier.show(ctx, title, body);
                }
            }
            if (changed) {
                d.put("ts", System.currentTimeMillis());
                sp.edit().putString("alerts", d.toString()).apply();
            }
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }

    private static String fmt(double v) {
        return (v == Math.floor(v)) ? String.valueOf((long) v) : String.valueOf(v);
    }

    private static JSONObject fetchRates() {
        HttpURLConnection con = null;
        try {
            con = (HttpURLConnection) new URL("https://open.er-api.com/v6/latest/USD").openConnection();
            con.setConnectTimeout(15000);
            con.setReadTimeout(15000);
            if (con.getResponseCode() != 200) return null;
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            JSONObject j = new JSONObject(sb.toString());
            if (!"success".equals(j.optString("result"))) return null;
            return j.getJSONObject("rates");
        } catch (Exception e) {
            return null;
        } finally {
            if (con != null) con.disconnect();
        }
    }
}
