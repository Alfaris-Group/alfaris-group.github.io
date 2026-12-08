package com.alfarislabs.voiceclock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.Calendar;
import java.util.Locale;

/** Settings, scheduling and the spoken sentence. */
final class Clock {
    static final String P = "vc";

    static SharedPreferences sp(Context c) { return c.getSharedPreferences(P, Context.MODE_PRIVATE); }
    static boolean on(Context c) { return sp(c).getBoolean("on", false); }
    static int interval(Context c) { return Math.max(5, Math.min(720, sp(c).getInt("iv", 15))); }
    static int from(Context c) { return sp(c).getInt("from", 7 * 60); }
    static int to(Context c) { return sp(c).getInt("to", 22 * 60); }
    static String voice(Context c) { return sp(c).getString("voice", "bn"); }
    static String ui(Context c) { return sp(c).getString("ui", "bn"); }
    static boolean chime(Context c) { return sp(c).getBoolean("chime", true); }
    static boolean loud(Context c) { return sp(c).getBoolean("loud", true); }
    static long muteUntil(Context c) { return sp(c).getLong("mute", 0); }
    static boolean muted(Context c) { return System.currentTimeMillis() < muteUntil(c); }
    static float volume(Context c) { int v = sp(c).getInt("vol", 2); return v == 0 ? 0.4f : v == 1 ? 0.7f : 1f; }
    static float rate(Context c) { int v = sp(c).getInt("spd", 1); return v == 0 ? 0.8f : v == 2 ? 1.15f : 0.95f; }
    static float pitch(Context c) { int v = sp(c).getInt("pitch", 1); return v == 0 ? 0.8f : v == 2 ? 1.25f : 1f; }
    static String voiceName(Context c) { return sp(c).getString("vname_" + voice(c), ""); }
    static String tone(Context c) { return sp(c).getString("tone", ""); }
    static int days(Context c) { return sp(c).getInt("days", 127); }
    static boolean sayDate(Context c) { return sp(c).getBoolean("date", false); }
    static boolean dayOk(Context c, Calendar k) { return (days(c) & (1 << (k.get(Calendar.DAY_OF_WEEK) - 1))) != 0; }

    /** True when minute-of-day m is inside the chosen window (from == to means all day). */
    static boolean active(Context c, int m) {
        int f = from(c), t = to(c);
        if (f == t) return true;
        if (f < t) return m >= f && m <= t;
        return m >= f || m <= t;
    }

    /** Next moment that is a whole multiple of the interval, counted from midnight. */
    static Calendar next(Context c, Calendar now) {
        int iv = interval(c);
        int cur = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        int n = (cur / iv + 1) * iv;
        Calendar k = (Calendar) now.clone();
        k.set(Calendar.HOUR_OF_DAY, 0);
        k.set(Calendar.MINUTE, 0);
        k.set(Calendar.SECOND, 0);
        k.set(Calendar.MILLISECOND, 0);
        if (n >= 24 * 60) k.add(Calendar.DAY_OF_MONTH, 1);
        else { k.add(Calendar.HOUR_OF_DAY, n / 60); k.add(Calendar.MINUTE, n % 60); }
        return k;
    }

    /** Next moment that will actually be spoken (skips quiet hours). */
    static Calendar nextSpoken(Context c) {
        Calendar k = Calendar.getInstance();
        for (int i = 0; i < 400; i++) {
            k = next(c, k);
            if (dayOk(c, k) && active(c, k.get(Calendar.HOUR_OF_DAY) * 60 + k.get(Calendar.MINUTE))) return k;
        }
        return k;
    }

    static PendingIntent pi(Context c) {
        Intent i = new Intent(c, TickReceiver.class).setAction("com.alfarislabs.voiceclock.TICK");
        return PendingIntent.getBroadcast(c, 1, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent p = pi(c);
        am.cancel(p);
        if (!on(c)) return;
        long t = next(c, Calendar.getInstance()).getTimeInMillis();
        try {
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms())
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, p);
            else
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, p);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, p);
        }
    }

    static Locale locale(String v) {
        if ("fr".equals(v)) return Locale.FRANCE;
        if ("en".equals(v)) return Locale.US;
        return new Locale("bn", "BD");
    }

    static String bnDigits(int n) {
        String s = String.valueOf(n);
        StringBuilder b = new StringBuilder();
        for (char ch : s.toCharArray()) b.append((char) ('০' + (ch - '0')));
        return b.toString();
    }

    static String bnPeriod(int h) {
        if (h < 4) return "রাত";
        if (h < 6) return "ভোর";
        if (h < 12) return "সকাল";
        if (h < 15) return "দুপুর";
        if (h < 18) return "বিকেল";
        if (h < 20) return "সন্ধ্যা";
        return "রাত";
    }

    /** The sentence to speak, e.g. "এখন সময় সকাল ১০টা ১৫ মিনিট". */
    static String sentence(String v, int h, int m) {
        int h12 = h % 12 == 0 ? 12 : h % 12;
        if ("fr".equals(v)) {
            String hh = h == 0 ? "minuit" : h == 12 ? "midi" : h + (h == 1 ? " heure" : " heures");
            return "Il est " + hh + (m > 0 ? " " + m : "") + ".";
        }
        if ("en".equals(v)) {
            String ap = h < 12 ? " AM" : " PM";
            return "It's " + h12 + (m == 0 ? "" : ":" + (m < 10 ? "0" : "") + m) + ap + ".";
        }
        return "এখন সময় " + bnPeriod(h) + " " + bnDigits(h12) + "টা" + (m > 0 ? " " + bnDigits(m) + " মিনিট" : "") + "।";
    }

    static final String[] BN_D = {"রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"};
    static final String[] BN_M = {"জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"};
    static final String[] FR_D = {"dimanche", "lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi"};
    static final String[] FR_M = {"janvier", "février", "mars", "avril", "mai", "juin", "juillet", "août", "septembre", "octobre", "novembre", "décembre"};
    static final String[] EN_D = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
    static final String[] EN_M = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

    /** "Today is Tuesday, 8 December." in the voice language. */
    static String date(String v, Calendar k) {
        int d = k.get(Calendar.DAY_OF_WEEK) - 1, m = k.get(Calendar.MONTH), dd = k.get(Calendar.DAY_OF_MONTH);
        if ("fr".equals(v)) return " Nous sommes " + FR_D[d] + " " + (dd == 1 ? "1er" : String.valueOf(dd)) + " " + FR_M[m] + ".";
        if ("en".equals(v)) return " Today is " + EN_D[d] + ", " + EN_M[m] + " " + dd + ".";
        return " আজ " + BN_D[d] + ", " + bnDigits(dd) + " " + BN_M[m] + "।";
    }

    /** Clock text for the screen (12-hour with period in Bengali, 24-hour in French). */
    static String display(String ui, int h, int m) {
        String mm = (m < 10 ? "0" : "") + m;
        int h12 = h % 12 == 0 ? 12 : h % 12;
        if ("bn".equals(ui)) return bnPeriod(h) + " " + bnDigits(h12) + ":" + bnDigits(m / 10) + bnDigits(m % 10);
        if ("fr".equals(ui)) return h + ":" + mm;
        return h12 + ":" + mm + (h < 12 ? " AM" : " PM");
    }
}
