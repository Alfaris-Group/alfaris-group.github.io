package com.alfarislabs.voiceclock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

/** Reminders: a title at a date/time, repeated or not, announced by voice or alarm. */
final class Reminders {
    static final class R {
        int id; String title; long t; int rep; boolean alarm; int pre;
        // rep: 0 once, 1 daily, 2 weekly, 3 monthly
    }

    static List<R> all(Context c) {
        List<R> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(Clock.sp(c).getString("rem", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                R r = new R();
                r.id = o.getInt("id"); r.title = o.optString("title"); r.t = o.getLong("t");
                r.rep = o.optInt("rep"); r.alarm = o.optBoolean("alarm"); r.pre = o.optInt("pre");
                out.add(r);
            }
        } catch (Exception ignored) {}
        Collections.sort(out, (x, y) -> Long.compare(x.t, y.t));
        return out;
    }

    static void save(Context c, List<R> list) {
        JSONArray a = new JSONArray();
        try {
            for (R r : list) {
                JSONObject o = new JSONObject();
                o.put("id", r.id); o.put("title", r.title); o.put("t", r.t);
                o.put("rep", r.rep); o.put("alarm", r.alarm); o.put("pre", r.pre);
                a.put(o);
            }
        } catch (Exception ignored) {}
        Clock.sp(c).edit().putString("rem", a.toString()).apply();
    }

    static R find(Context c, int id) { for (R r : all(c)) if (r.id == id) return r; return null; }

    static void add(Context c, R r) {
        List<R> l = all(c);
        r.id = (int) (System.currentTimeMillis() / 1000 % 1000000) + 10;
        l.add(r); save(c, l); schedule(c, r);
    }

    static void remove(Context c, int id) {
        List<R> l = all(c);
        for (int i = l.size() - 1; i >= 0; i--) if (l.get(i).id == id) l.remove(i);
        save(c, l); cancel(c, id);
    }

    static long step(long t, int rep) {
        Calendar k = Calendar.getInstance(); k.setTimeInMillis(t);
        if (rep == 1) k.add(Calendar.DAY_OF_MONTH, 1);
        else if (rep == 2) k.add(Calendar.DAY_OF_MONTH, 7);
        else if (rep == 3) k.add(Calendar.MONTH, 1);
        return k.getTimeInMillis();
    }

    /** Move repeating reminders past "now" (after a fire, a reboot or a long time off). */
    static void rollForward(Context c) {
        List<R> l = all(c); long now = System.currentTimeMillis(); boolean ch = false;
        for (R r : l) if (r.rep > 0) while (r.t <= now) { r.t = step(r.t, r.rep); ch = true; }
        if (ch) save(c, l);
    }

    static PendingIntent pi(Context c, int id, boolean pre) {
        Intent i = new Intent(c, ReminderReceiver.class).setAction("com.alfarislabs.voiceclock.REM")
                .putExtra("id", id).putExtra("pre", pre);
        return PendingIntent.getBroadcast(c, pre ? id + 2000000 : id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void cancel(Context c, int id) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        am.cancel(pi(c, id, false)); am.cancel(pi(c, id, true));
    }

    static void at(Context c, long t, PendingIntent p) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        try {
            PendingIntent show = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, p);
            else am.setAlarmClock(new AlarmManager.AlarmClockInfo(t, show), p);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, p);
        }
    }

    static void schedule(Context c, R r) {
        cancel(c, r.id);
        long now = System.currentTimeMillis();
        if (r.t > now) at(c, r.t, pi(c, r.id, false));
        long p = r.t - r.pre * 60000L;
        if (r.pre > 0 && p > now) at(c, p, pi(c, r.id, true));
    }

    static void scheduleAll(Context c) {
        rollForward(c);
        for (R r : all(c)) schedule(c, r);
    }

    /** Spoken text for a reminder. */
    static String say(String v, R r, boolean pre) {
        if ("fr".equals(v)) return pre ? "Dans " + r.pre + " minutes : " + r.title + "." : "Rappel : " + r.title + ".";
        if ("en".equals(v)) return pre ? "In " + r.pre + " minutes: " + r.title + "." : "Reminder: " + r.title + ".";
        return pre ? Clock.bnDigits(r.pre) + " মিনিট পর: " + r.title + "।" : "রিমাইন্ডার: " + r.title + "।";
    }
}
