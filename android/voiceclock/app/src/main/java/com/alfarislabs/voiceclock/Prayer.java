package com.alfarislabs.voiceclock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;

/** Prayer-time reminders: when a waqt starts, how long is left, and "only N minutes left" alerts. */
final class Prayer {
    // Prayers in display order: Fajr, Dhuhr, Asr, Maghrib, Isha
    static final int[] ST = {PrayerTimes.FAJR, PrayerTimes.DHUHR, PrayerTimes.ASR, PrayerTimes.MAGHRIB, PrayerTimes.ISHA};
    static final int[] EN = {PrayerTimes.SUNRISE, PrayerTimes.ASR, PrayerTimes.MAGHRIB, PrayerTimes.ISHA, -1};
    static final int[] CP = {60, 45, 40, 30, 20, 15, 10, 5};   // "minutes left" alerts to choose from
    static final int[] REP = {0, 15, 20, 30, 60};              // repeat every N minutes inside the waqt (0 = off)
    static final int[] PRE = {0, 5, 10, 15, 30};               // alert before the waqt starts (0 = off)
    static final double BOUAKE_LAT = 7.69, BOUAKE_LNG = -5.03;

    static final class Ev { long t, end; int kind, p, arg; }  // kind: 0 before start, 1 start, 2 time left

    static SharedPreferences sp(Context c) { return Clock.sp(c); }
    static boolean on(Context c) { return sp(c).getBoolean("pr_on", false); }
    static int method(Context c) { return sp(c).getInt("pr_m", 0); }
    static boolean hanafi(Context c) { return sp(c).getBoolean("pr_h", true); }
    static double lat(Context c) { return sp(c).getFloat("pr_lat", (float) BOUAKE_LAT); }
    static double lng(Context c) { return sp(c).getFloat("pr_lng", (float) BOUAKE_LNG); }
    static boolean gps(Context c) { return sp(c).getBoolean("pr_gps", false); }
    static int mask(Context c) { return sp(c).getInt("pr_mask", 31); }
    static boolean adhan(Context c) { return sp(c).getBoolean("pr_adhan", true); }
    static int pre(Context c) { return sp(c).getInt("pr_pre", 0); }
    static int cpMask(Context c) { return sp(c).getInt("pr_cp", 1 | 4 | 32); } // 60, 40, 15 by default
    static int rep(Context c) { return sp(c).getInt("pr_rep", 0); }
    static boolean enabled(Context c, int p) { return (mask(c) & (1 << p)) != 0; }

    static String[] names(String v) {
        if ("fr".equals(v)) return new String[]{"Fajr", "Dohr", "Asr", "Maghreb", "Icha"};
        if ("en".equals(v)) return new String[]{"Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"};
        return new String[]{"ফজর", "যোহর", "আসর", "মাগরিব", "এশা"};
    }

    static final String[] BN_GEN = {"ফজরের", "যোহরের", "আসরের", "মাগরিবের", "এশার"};

    /** Minutes after midnight for FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA on the date of k. */
    static double[] day(Context c, Calendar k) {
        Calendar noon = (Calendar) k.clone();
        noon.set(Calendar.HOUR_OF_DAY, 12); noon.set(Calendar.MINUTE, 0); noon.set(Calendar.SECOND, 0);
        double tz = TimeZone.getDefault().getOffset(noon.getTimeInMillis()) / 3600000.0;
        return PrayerTimes.calc(k.get(Calendar.YEAR), k.get(Calendar.MONTH) + 1, k.get(Calendar.DAY_OF_MONTH),
                lat(c), lng(c), tz, method(c), hanafi(c));
    }

    static long at(Calendar k, double min) {
        Calendar x = (Calendar) k.clone();
        x.set(Calendar.HOUR_OF_DAY, 0); x.set(Calendar.MINUTE, 0); x.set(Calendar.SECOND, 0); x.set(Calendar.MILLISECOND, 0);
        return x.getTimeInMillis() + (long) (min * 60000);
    }

    /** {start, end} in millis of prayer p (0..4) that belongs to the date of k. Isha ends at the next Fajr. */
    static long[] window(Context c, Calendar k, int p) {
        double[] t = day(c, k);
        long s = at(k, t[ST[p]]);
        long e;
        if (p < 4) e = at(k, t[EN[p]]);
        else {
            Calendar n = (Calendar) k.clone(); n.add(Calendar.DAY_OF_MONTH, 1);
            e = at(n, day(c, n)[PrayerTimes.FAJR]);
        }
        return new long[]{s, e};
    }

    static Ev ev(long t, int kind, int p, long end, int arg) {
        Ev e = new Ev(); e.t = t; e.kind = kind; e.p = p; e.end = end; e.arg = arg; return e;
    }

    /** All alerts of one prayer, in order. Nothing is ever placed after the waqt has ended. */
    static List<Ev> events(Context c, Calendar k, int p) {
        long[] w = window(c, k, p);
        List<Ev> raw = new ArrayList<>();
        int pre = pre(c);
        if (pre > 0) raw.add(ev(w[0] - pre * 60000L, 0, p, w[1], pre));
        if (adhan(c)) raw.add(ev(w[0], 1, p, w[1], 0));
        int rep = rep(c);
        if (rep > 0) for (long t = w[0] + rep * 60000L; w[1] - t >= 4 * 60000L; t += rep * 60000L) raw.add(ev(t, 2, p, w[1], 0));
        int cm = cpMask(c);
        for (int i = 0; i < CP.length; i++) {
            if ((cm & (1 << i)) == 0) continue;
            long t = w[1] - CP[i] * 60000L;
            if (t > w[0] + 60000L) raw.add(ev(t, 2, p, w[1], CP[i]));
        }
        Collections.sort(raw, (a, b) -> Long.compare(a.t, b.t));
        List<Ev> out = new ArrayList<>();
        for (Ev e : raw) {
            if (!out.isEmpty() && e.t - out.get(out.size() - 1).t < 90000L) continue;
            out.add(e);
        }
        return out;
    }

    static Ev next(Context c) {
        Calendar now = Calendar.getInstance();
        long n = now.getTimeInMillis() + 30000L;
        Ev best = null;
        for (int d = -1; d <= 1; d++) {
            Calendar k = (Calendar) now.clone();
            k.add(Calendar.DAY_OF_MONTH, d);
            for (int p = 0; p < 5; p++) {
                if (!enabled(c, p)) continue;
                for (Ev e : events(c, k, p)) if (e.t > n && (best == null || e.t < best.t)) best = e;
            }
        }
        return best;
    }

    static PendingIntent pi(Context c, Ev e) {
        Intent i = new Intent(c, PrayerReceiver.class).setAction("com.alfarislabs.voiceclock.PRAY");
        if (e != null) i.putExtra("t", e.t).putExtra("end", e.end).putExtra("kind", e.kind).putExtra("p", e.p).putExtra("arg", e.arg);
        return PendingIntent.getBroadcast(c, 77, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        am.cancel(pi(c, null));
        if (!on(c)) return;
        Ev e = next(c);
        if (e == null) return;
        PendingIntent p = pi(c, e);
        try {
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms())
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, e.t, p);
            else
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, e.t, p);
        } catch (SecurityException x) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, e.t, p);
        }
    }

    /** The waqt that is running now, or null. {p, start, end} */
    static long[] current(Context c) {
        Calendar now = Calendar.getInstance();
        long n = now.getTimeInMillis();
        for (int d = -1; d <= 0; d++) {
            Calendar k = (Calendar) now.clone();
            k.add(Calendar.DAY_OF_MONTH, d);
            for (int p = 0; p < 5; p++) {
                long[] w = window(c, k, p);
                if (n >= w[0] && n < w[1]) return new long[]{p, w[0], w[1]};
            }
        }
        return null;
    }

    /** The next waqt to start. {p, start} */
    static long[] upcoming(Context c) {
        Calendar now = Calendar.getInstance();
        long n = now.getTimeInMillis();
        long[] best = null;
        for (int d = 0; d <= 1; d++) {
            Calendar k = (Calendar) now.clone();
            k.add(Calendar.DAY_OF_MONTH, d);
            for (int p = 0; p < 5; p++) {
                long s = window(c, k, p)[0];
                if (s > n && (best == null || s < best[1])) best = new long[]{p, s};
            }
        }
        return best;
    }

    // ---- spoken text ----

    static String dur(String v, int m) {
        int h = m / 60, mm = m % 60;
        if ("fr".equals(v)) {
            String a = h > 0 ? h + (h == 1 ? " heure" : " heures") : "";
            String b = mm > 0 ? mm + (mm == 1 ? " minute" : " minutes") : "";
            return h > 0 && mm > 0 ? a + " " + b : h > 0 ? a : b;
        }
        if ("en".equals(v)) {
            String a = h > 0 ? h + (h == 1 ? " hour" : " hours") : "";
            String b = mm > 0 ? mm + (mm == 1 ? " minute" : " minutes") : "";
            return h > 0 && mm > 0 ? a + " " + b : h > 0 ? a : b;
        }
        String a = h > 0 ? Clock.bnDigits(h) + " ঘণ্টা" : "";
        String b = mm > 0 ? Clock.bnDigits(mm) + " মিনিট" : "";
        return h > 0 && mm > 0 ? a + " " + b : h > 0 ? a : b;
    }

    /** kind 0: starts in m minutes; kind 1: starts now, m minutes long; kind 2: only m minutes left. */
    static String say(String v, int kind, int p, int m) {
        String n = names(v)[p], d = dur(v, m);
        if ("fr".equals(v)) {
            if (kind == 0) return "La prière de " + n + " commence dans " + d + ".";
            if (kind == 1) return "C'est l'heure de la prière de " + n + ". Il reste " + d + ".";
            return "Plus que " + d + " pour la prière de " + n + ".";
        }
        if ("en".equals(v)) {
            if (kind == 0) return n + " prayer starts in " + d + ".";
            if (kind == 1) return "It is time for " + n + " prayer. " + d + " remain.";
            return "Only " + d + " left for " + n + " prayer.";
        }
        if (kind == 0) return BN_GEN[p] + " ওয়াক্ত শুরু হতে আর " + d + " বাকি।";
        if (kind == 1) return "এখন " + BN_GEN[p] + " আজানের সময়, ওয়াক্ত শুরু হয়েছে। ওয়াক্ত আছে আরও " + d + "।";
        return BN_GEN[p] + " ওয়াক্ত শেষ হতে মাত্র " + d + " বাকি।";
    }
}
