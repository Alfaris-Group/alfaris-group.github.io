package com.alfarislabs.voiceclock;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {
    static final int BG = 0xFF0B3F30, CARD = 0xFF12503F, CARD2 = 0xFF1A5E4B, GOLD = 0xFFF2B632, INK = 0xFFF2F6F3, MUTE = 0xFFA9C4B9, DARK = 0xFF2B1D00;
    static final String VER = "1.2.0", URL = "https://alfaris-group.github.io/";
    static final Map<String, String[]> S = new HashMap<>();

    static void s(String k, String bn, String fr, String en) { S.put(k, new String[]{bn, fr, en}); }

    static {
        s("app", "কথা বলা ঘড়ি", "Horloge parlante", "Talking Clock");
        s("sub", "নির্দিষ্ট সময় পর পর মুখে সময় বলে দেয়", "Annonce l'heure à voix haute à intervalles réguliers", "Speaks the time aloud at regular intervals");
        s("on", "চালু আছে — ছুঁয়ে বন্ধ করুন", "Activée — touchez pour arrêter", "On — tap to turn off");
        s("off", "বন্ধ আছে — ছুঁয়ে চালু করুন", "Désactivée — touchez pour activer", "Off — tap to turn on");
        s("next", "পরের ঘোষণা:", "Prochaine annonce :", "Next announcement:");
        s("every", "কতক্ষণ পর পর বলবে", "Fréquence", "How often");
        s("min", "মিনিট", "min", "min");
        s("hr", "১ ঘণ্টা", "1 h", "1 hour");
        s("own", "নিজে লিখুন", "Autre", "Custom");
        s("ownq", "কত মিনিট পর পর? (৫ – ৭২০)", "Toutes les combien de minutes ? (5 – 720)", "Every how many minutes? (5 – 720)");
        s("ok", "ঠিক আছে", "OK", "OK");
        s("cancel", "বাতিল", "Annuler", "Cancel");
        s("when", "কখন বলবে", "Plage horaire", "Active hours");
        s("from", "শুরু", "De", "From");
        s("to", "শেষ", "À", "To");
        s("all", "সারাদিন", "Toute la journée", "All day");
        s("quiet", "এর বাইরে চুপ থাকবে", "En dehors, silence", "Silent outside these hours");
        s("voice", "কোন ভাষায় বলবে", "Langue de la voix", "Voice language");
        s("chime", "বলার আগে ছোট্ট টুং শব্দ", "Petit bip avant l'annonce", "Short beep before speaking");
        s("loud", "ফোন সাইলেন্টে থাকলেও বলবে (অ্যালার্মের ভলিউমে)", "Parler même en mode silencieux (volume d'alarme)", "Speak even on silent (alarm volume)");
        s("test", "▶  এখনই শুনুন", "▶  Écouter maintenant", "▶  Hear it now");
        s("ttsok", "এই ফোনে এই ভাষার কণ্ঠ আছে ✓", "La voix de cette langue est installée ✓", "A voice for this language is installed ✓");
        s("ttsno", "এই ফোনে এই ভাষার কণ্ঠ নেই, তাই ইংরেজিতে বলবে। নিচের বোতাম চেপে কণ্ঠ নামিয়ে নিন।", "Aucune voix pour cette langue : l'heure sera dite en anglais. Installez la voix ci-dessous.", "No voice for this language on this phone, so it will speak English. Install the voice below.");
        s("ttsget", "কণ্ঠ ইনস্টল করুন", "Installer la voix", "Install voice");
        s("batt", "ব্যাটারি সেভার যেন ঘড়িটা বন্ধ না করে — এখানে চাপুন", "Empêcher l'économie de batterie d'arrêter l'horloge", "Stop battery saver from pausing the clock");
        s("about", "অ্যাপ সম্পর্কে", "À propos de l'application", "About the app");
        s("tag", "আন্তরিকতায় গড়া উপকারী অ্যাপ", "Des applications utiles, faites avec soin", "Useful apps made with care");
        s("fd", "প্রতিষ্ঠাতা: সালেহ আহমেদ", "Fondateur : Saleh Ahmed", "Founder: Saleh Ahmed");
        s("desc", "কাজের মাঝেও সময়ের খেয়াল রাখতে: আপনার বাছাই করা বিরতিতে ঘড়ি মুখে সময় বলে দেবে — বাংলা, ফরাসি বা ইংরেজিতে। ইন্টারনেট লাগে না।",
          "Pour garder l'heure en tête pendant le travail : l'horloge annonce l'heure à l'intervalle choisi, en bengali, français ou anglais. Sans internet.",
          "Keep track of time while you work: the clock speaks the time at the interval you choose, in Bengali, French or English. No internet needed.");
        s("share", "↗  শেয়ার", "↗  Partager", "↗  Share");
        s("mute1", "১ ঘণ্টা চুপ", "Silence 1 h", "Quiet 1 hour");
        s("mute2", "আজ আর না", "Plus aujourd'hui", "Not today");
        s("muted", "চুপ আছে, আবার বলবে:", "En pause jusqu'à", "Paused until");
        s("unmute", "আবার চালু", "Reprendre", "Resume");
        s("vol", "কণ্ঠের জোর", "Volume de la voix", "Voice volume");
        s("v0", "আস্তে", "Faible", "Low");
        s("v1", "মাঝারি", "Moyen", "Medium");
        s("v2", "পুরো", "Fort", "Full");
        s("spd", "বলার গতি", "Vitesse", "Speed");
        s("s0", "ধীরে", "Lente", "Slow");
        s("s1", "স্বাভাবিক", "Normale", "Normal");
        s("s2", "দ্রুত", "Rapide", "Fast");
        s("tile", "টিপস: নোটিফিকেশন প্যানেল টেনে ✎ চাপুন, \"এখন সময়\" বোতামটা যোগ করুন — এক চাপেই সময় শুনবেন।", "Astuce : ajoutez le bouton « Quelle heure ? » aux réglages rapides pour entendre l'heure d'un geste.", "Tip: add the \"What time\" button to Quick Settings to hear the time with one tap.");
        s("vc", "কণ্ঠ বাছাই", "Choix de la voix", "Choose voice");
        s("vdef", "ফোনের নিজের কণ্ঠ", "Voix par défaut", "Phone default");
        s("vn", "কণ্ঠ", "Voix", "Voice");
        s("vonly", "(ইন্টারনেট লাগে)", "(internet requis)", "(needs internet)");
        s("pt", "কণ্ঠের ধরন", "Tonalité", "Pitch");
        s("pt0", "মোটা", "Grave", "Deep");
        s("pt1", "স্বাভাবিক", "Normale", "Normal");
        s("pt2", "চিকন", "Aiguë", "High");
        s("eng", "ফোনের কণ্ঠ সেটিংস (অন্য ইঞ্জিন/কণ্ঠ নামাতে)", "Réglages de synthèse vocale du téléphone", "Phone text-to-speech settings");
        s("tone", "রিমাইন্ডারের অ্যালার্ম সাউন্ড", "Sonnerie des rappels", "Reminder alarm sound");
        s("tdef", "ফোনের ডিফল্ট অ্যালার্ম", "Alarme par défaut", "Default alarm");
        s("days", "কোন কোন দিন", "Jours", "Days");
        s("date", "প্রতি ঘণ্টায় সাথে বার ও তারিখও বলবে", "À chaque heure pile, dire aussi la date", "On the hour, also say the day and date");
        s("rem", "রিমাইন্ডার ও ক্যালেন্ডার", "Rappels et agenda", "Reminders & calendar");
        s("remd", "নির্দিষ্ট দিনে ও সময়ে মুখে বা অ্যালার্ম দিয়ে মনে করিয়ে দেবে", "Annonce vocale ou alarme au jour et à l'heure choisis", "A voice or alarm reminder at the day and time you choose");
        s("none", "কোনো রিমাইন্ডার নেই", "Aucun rappel", "No reminders yet");
        s("add", "＋  নতুন রিমাইন্ডার", "＋  Nouveau rappel", "＋  New reminder");
        s("what", "কী মনে করাবে? (যেমন: দোকানে মাল পাঠানো)", "Quoi ? (ex. : livrer la boutique)", "What? (e.g. deliver to the shop)");
        s("date1", "তারিখ", "Date", "Date");
        s("time1", "সময়", "Heure", "Time");
        s("rep", "পুনরাবৃত্তি", "Répéter", "Repeat");
        s("r0", "একবার", "Une fois", "Once");
        s("r1", "প্রতিদিন", "Chaque jour", "Daily");
        s("r2", "প্রতি সপ্তাহে", "Chaque semaine", "Weekly");
        s("r3", "প্রতি মাসে", "Chaque mois", "Monthly");
        s("how", "কীভাবে জানাবে", "Comment", "How");
        s("mv", "🗣 কণ্ঠে", "🗣 Voix", "🗣 Voice");
        s("ma", "⏰ অ্যালার্ম + কণ্ঠ", "⏰ Alarme + voix", "⏰ Alarm + voice");
        s("pre", "আগেও মনে করাবে", "Prévenir avant", "Also remind before");
        s("p0", "না", "Non", "No");
        s("phone", "ফোনের ক্যালেন্ডারেও যোগ করুন", "Ajouter aussi à l'agenda du téléphone", "Also add to the phone's calendar");
        s("save", "সেভ করুন", "Enregistrer", "Save");
        s("del", "মুছে ফেলবেন?", "Supprimer ?", "Delete?");
        s("past", "সময় পেরিয়ে গেছে — ভবিষ্যতের সময় দিন", "Heure passée — choisissez une heure future", "That time has passed — pick a future time");
        s("yes", "হ্যাঁ", "Oui", "Yes");
    }

    SharedPreferences sp;
    TextToSpeech tts;
    Boolean ttsHas;
    final Handler h = new Handler(Looper.getMainLooper());
    TextView clock, nextTv;
    final Runnable tick = new Runnable() {
        @Override public void run() { updateClock(); h.postDelayed(this, 1000); }
    };

    int li() { String u = Clock.ui(this); return "fr".equals(u) ? 1 : "en".equals(u) ? 2 : 0; }
    String t(String k) { String[] v = S.get(k); return v == null ? k : v[li()]; }
    int dp(float v) { return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = Clock.sp(this);
        Reminders.scheduleAll(this);
        build();
        checkVoice();
    }

    @Override protected void onResume() { super.onResume(); h.post(tick); if (Clock.on(this)) Clock.schedule(this); }
    @Override protected void onPause() { super.onPause(); h.removeCallbacks(tick); }
    @Override protected void onDestroy() { if (tts != null) tts.shutdown(); super.onDestroy(); }

    void checkVoice() {
        ttsHas = null;
        if (tts != null) { tts.shutdown(); tts = null; }
        tts = new TextToSpeech(this, st -> {
            if (st == TextToSpeech.SUCCESS) {
                int r = tts.isLanguageAvailable(Clock.locale(Clock.voice(this)));
                ttsHas = r >= TextToSpeech.LANG_AVAILABLE;
            } else ttsHas = false;
            runOnUiThread(this::build);
        });
    }

    GradientDrawable round(int color, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(r));
        return g;
    }

    TextView text(String s, float size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setLineSpacing(0, 1.15f);
        return v;
    }

    LinearLayout card(LinearLayout root) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(round(CARD, 20));
        c.setPadding(dp(16), dp(14), dp(16), dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        root.addView(c, lp);
        return c;
    }

    TextView chip(LinearLayout row, String label, boolean on, View.OnClickListener l) {
        TextView v = text(label, 15, on ? DARK : INK, on);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(12), dp(10), dp(12), dp(10));
        v.setBackground(round(on ? GOLD : CARD2, 14));
        v.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
        lp.setMargins(dp(3), dp(3), dp(3), dp(3));
        row.addView(v, lp);
        return v;
    }

    LinearLayout row(LinearLayout parent) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        parent.addView(r, new LinearLayout.LayoutParams(-1, -2));
        return r;
    }

    TextView button(LinearLayout parent, String label, int bg, int fg, View.OnClickListener l) {
        TextView v = text(label, 17, fg, true);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(14), dp(14), dp(14), dp(14));
        v.setBackground(round(bg, 16));
        v.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(10);
        parent.addView(v, lp);
        return v;
    }

    String hm(int m) { return Clock.display(Clock.ui(this), m / 60, m % 60); }
    String num(int n) { return li() == 0 ? Clock.bnDigits(n) : String.valueOf(n); }

    void set(String k, Object v) {
        SharedPreferences.Editor e = sp.edit();
        if (v instanceof Boolean) e.putBoolean(k, (Boolean) v);
        else if (v instanceof Integer) e.putInt(k, (Integer) v);
        else e.putString(k, String.valueOf(v));
        e.apply();
        Clock.schedule(this);
    }

    void build() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(28));
        sv.addView(root);

        // Header: title + interface language
        LinearLayout hd = row(root);
        hd.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text(t("app"), 24, GOLD, true);
        hd.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        String[] uis = {"bn", "fr", "en"}, uil = {"বাং", "FR", "EN"};
        for (int i = 0; i < 3; i++) {
            final String u = uis[i];
            TextView c = text(uil[i], 14, u.equals(Clock.ui(this)) ? DARK : INK, true);
            c.setPadding(dp(10), dp(6), dp(10), dp(6));
            c.setBackground(round(u.equals(Clock.ui(this)) ? GOLD : CARD2, 12));
            c.setOnClickListener(v -> { set("ui", u); build(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.leftMargin = dp(6);
            hd.addView(c, lp);
        }
        root.addView(text(t("sub"), 14, MUTE, false));

        // Big clock + on/off
        LinearLayout c0 = card(root);
        clock = text("", 44, INK, true);
        clock.setGravity(Gravity.CENTER);
        c0.addView(clock);
        nextTv = text("", 15, MUTE, false);
        nextTv.setGravity(Gravity.CENTER);
        c0.addView(nextTv);
        final boolean on = Clock.on(this);
        button(c0, on ? t("on") : t("off"), on ? GOLD : CARD2, on ? DARK : INK, v -> {
            boolean n = !Clock.on(this);
            set("on", n);
            if (n) askNotify();
            build();
        });
        button(c0, t("test"), CARD2, INK, v -> testNow());
        if (on) {
            if (Clock.muted(this)) {
                Calendar mu = Calendar.getInstance(); mu.setTimeInMillis(Clock.muteUntil(this));
                TextView mt = text("🔕  " + t("muted") + " " + when(mu.getTimeInMillis()), 14, 0xFFFFC46B, false);
                mt.setGravity(Gravity.CENTER); mt.setPadding(0, dp(10), 0, 0); c0.addView(mt);
                LinearLayout rm = row(c0);
                chip(rm, t("unmute"), true, v -> { sp.edit().putLong("mute", 0).apply(); build(); });
            } else {
                LinearLayout rm = row(c0);
                chip(rm, "🔕 " + t("mute1"), false, v -> { sp.edit().putLong("mute", System.currentTimeMillis() + 3600000L).apply(); build(); });
                chip(rm, "🌙 " + t("mute2"), false, v -> {
                    Calendar k = Calendar.getInstance(); k.add(Calendar.DAY_OF_MONTH, 1);
                    k.set(Calendar.HOUR_OF_DAY, 0); k.set(Calendar.MINUTE, 0); k.set(Calendar.SECOND, 0);
                    sp.edit().putLong("mute", k.getTimeInMillis()).apply(); build();
                });
            }
        }

        // Interval
        LinearLayout c1 = card(root);
        c1.addView(text(t("every"), 17, INK, true));
        int iv = Clock.interval(this);
        int[] opts = {5, 10, 15, 30, 60};
        LinearLayout r1 = row(c1), r2 = row(c1);
        boolean preset = false;
        for (int i = 0; i < opts.length; i++) {
            final int o = opts[i];
            if (o == iv) preset = true;
            String lab = o == 60 ? t("hr") : num(o) + " " + t("min");
            chip(i < 3 ? r1 : r2, lab, o == iv, v -> { set("iv", o); build(); });
        }
        chip(r2, preset ? t("own") : num(iv) + " " + t("min") + " ✎", !preset, v -> askMinutes());

        // Active hours
        LinearLayout c2 = card(root);
        c2.addView(text(t("when"), 17, INK, true));
        boolean allDay = Clock.from(this) == Clock.to(this);
        LinearLayout r3 = row(c2);
        chip(r3, t("from") + "  " + hm(Clock.from(this)), false, v -> pickTime("from"));
        chip(r3, t("to") + "  " + hm(Clock.to(this)), false, v -> pickTime("to"));
        LinearLayout r4 = row(c2);
        chip(r4, t("all"), allDay, v -> {
            if (Clock.from(this) == Clock.to(this)) { set("from", 7 * 60); set("to", 22 * 60); }
            else { set("from", 0); set("to", 0); }
            build();
        });
        if (!allDay) c2.addView(text(t("quiet"), 13, MUTE, false));
        TextView dl = text(t("days"), 14, MUTE, false); dl.setPadding(0, dp(10), 0, dp(2)); c2.addView(dl);
        LinearLayout r6 = row(c2);
        String[][] dn = {{"র", "সো", "ম", "বু", "বৃ", "শু", "শ"}, {"D", "L", "M", "M", "J", "V", "S"}, {"S", "M", "T", "W", "T", "F", "S"}};
        int days = Clock.days(this);
        for (int i = 0; i < 7; i++) {
            final int bit = 1 << i;
            TextView d = chip(r6, dn[li()][i], (days & bit) != 0, v -> {
                int nd = Clock.days(this) ^ bit;
                if (nd != 0) { set("days", nd); build(); }
            });
            d.setPadding(0, dp(9), 0, dp(9));
        }
        CheckBox dt = check(c2, t("date"), Clock.sayDate(this));
        dt.setOnCheckedChangeListener((b, x) -> set("date", x));

        // Voice language
        LinearLayout c3 = card(root);
        c3.addView(text(t("voice"), 17, INK, true));
        LinearLayout r5 = row(c3);
        String[] vs = {"bn", "fr", "en"}, vl = {"বাংলা", "Français", "English"};
        for (int i = 0; i < 3; i++) {
            final String vv = vs[i];
            chip(r5, vl[i], vv.equals(Clock.voice(this)), v -> { set("voice", vv); checkVoice(); });
        }
        if (ttsHas != null) {
            TextView st = text(ttsHas ? t("ttsok") : t("ttsno"), 13.5f, ttsHas ? 0xFF8EE0B8 : 0xFFFFC46B, false);
            st.setPadding(0, dp(8), 0, 0);
            c3.addView(st);
            if (!ttsHas) button(c3, t("ttsget"), GOLD, DARK, v -> installVoice());
        }
        c3.addView(label(t("vol")));
        final int[] vol = {sp.getInt("vol", 2)};
        LinearLayout rv = row(c3);
        for (int i = 0; i < 3; i++) { final int k = i; chip(rv, t("v" + i), i == vol[0], v -> { sp.edit().putInt("vol", k).apply(); build(); }); }
        c3.addView(label(t("spd")));
        LinearLayout rsp = row(c3);
        for (int i = 0; i < 3; i++) { final int k = i; chip(rsp, t("s" + i), i == sp.getInt("spd", 1), v -> { sp.edit().putInt("spd", k).apply(); build(); }); }
        c3.addView(label(t("pt")));
        LinearLayout rpt = row(c3);
        for (int i = 0; i < 3; i++) { final int k = i; chip(rpt, t("pt" + i), i == sp.getInt("pitch", 1), v -> { sp.edit().putInt("pitch", k).apply(); build(); }); }
        c3.addView(label(t("vc")));
        String vn = Clock.voiceName(this);
        button(c3, "🎙  " + (vn.isEmpty() ? t("vdef") : vn), CARD2, INK, v -> pickVoice());
        button(c3, "⚙  " + t("eng"), CARD2, INK, v -> { try { startActivity(new Intent("com.android.settings.TTS_SETTINGS")); } catch (Exception ignored) {} });
        CheckBox ch = check(c3, t("chime"), Clock.chime(this));
        ch.setOnCheckedChangeListener((b, x) -> set("chime", x));
        CheckBox ld = check(c3, t("loud"), Clock.loud(this));
        ld.setOnCheckedChangeListener((b, x) -> set("loud", x));

        if (Build.VERSION.SDK_INT >= 24) { TextView tp = text("💡 " + t("tile"), 13, MUTE, false); tp.setPadding(dp(4), dp(10), dp(4), 0); root.addView(tp); }

        // Reminders
        LinearLayout c4 = card(root);
        c4.addView(text("🔔  " + t("rem"), 17, INK, true));
        c4.addView(text(t("remd"), 13, MUTE, false));
        java.util.List<Reminders.R> rs = Reminders.all(this);
        if (rs.isEmpty()) { TextView e = text(t("none"), 14, MUTE, false); e.setPadding(0, dp(10), 0, 0); c4.addView(e); }
        for (final Reminders.R r : rs) {
            LinearLayout it = new LinearLayout(this);
            it.setOrientation(LinearLayout.HORIZONTAL);
            it.setGravity(Gravity.CENTER_VERTICAL);
            it.setBackground(round(CARD2, 14));
            it.setPadding(dp(12), dp(10), dp(6), dp(10));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = dp(8);
            c4.addView(it, lp);
            LinearLayout tx = new LinearLayout(this); tx.setOrientation(LinearLayout.VERTICAL);
            it.addView(tx, new LinearLayout.LayoutParams(0, -2, 1));
            tx.addView(text((r.alarm ? "⏰ " : "🗣 ") + r.title, 16, INK, true));
            String rep = r.rep == 0 ? "" : " · " + t("r" + r.rep);
            tx.addView(text(when(r.t) + rep, 13, GOLD, false));
            TextView x = text("✕", 20, MUTE, true);
            x.setPadding(dp(14), dp(6), dp(10), dp(6));
            x.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle(t("del")).setMessage(r.title)
                    .setPositiveButton(t("yes"), (d, w) -> { Reminders.remove(this, r.id); build(); })
                    .setNegativeButton(t("cancel"), null).show());
            it.addView(x);
        }
        button(c4, t("add"), GOLD, DARK, v -> addReminder());
        String tn = Clock.tone(this), tl = t("tdef");
        if (!tn.isEmpty()) { try { tl = android.media.RingtoneManager.getRingtone(this, Uri.parse(tn)).getTitle(this); } catch (Exception ignored) {} }
        button(c4, "🎵  " + t("tone") + ": " + tl, CARD2, INK, v -> {
            Intent i = new Intent(android.media.RingtoneManager.ACTION_RINGTONE_PICKER)
                    .putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TYPE, android.media.RingtoneManager.TYPE_ALARM)
                    .putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                    .putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false);
            if (!Clock.tone(this).isEmpty()) i.putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(Clock.tone(this)));
            try { startActivityForResult(i, 42); } catch (Exception ignored) {}
        });

        // Battery
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (Build.VERSION.SDK_INT >= 23 && pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
            button(root, "🔋  " + t("batt"), CARD, INK, v -> {
                try {
                    startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getPackageName())));
                } catch (Exception e) {
                    try { startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)); } catch (Exception ignored) {}
                }
            });
        }

        // About
        TextView ah = text(t("about"), 17, GOLD, true);
        ah.setPadding(dp(4), dp(22), 0, 0);
        root.addView(ah);
        LinearLayout ab = card(root);
        ab.setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher);
        ab.addView(logo, new LinearLayout.LayoutParams(dp(72), dp(72)));
        TextView brand = text("Alfaris Labs", 26, GOLD, true);
        brand.setGravity(Gravity.CENTER);
        ab.addView(brand);
        TextView tg = text(t("tag"), 14, MUTE, false); tg.setGravity(Gravity.CENTER); ab.addView(tg);
        TextView fd = text(t("fd"), 16, INK, true); fd.setGravity(Gravity.CENTER); fd.setPadding(0, dp(8), 0, 0); ab.addView(fd);
        TextView dv = text("Developed by Saleh Ahmed\nAlfaris Labs · Bouaké, Côte d'Ivoire", 14, MUTE, false); dv.setGravity(Gravity.CENTER); ab.addView(dv);
        LinearLayout ai = card(root);
        ai.addView(text(t("app") + "  v" + VER, 17, INK, true));
        TextView ds = text(t("desc"), 14, MUTE, false); ds.setPadding(0, dp(6), 0, 0); ai.addView(ds);
        button(ai, t("share"), CARD2, INK, v -> {
            Intent s = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, t("app") + " – Alfaris Labs\n" + URL);
            startActivity(Intent.createChooser(s, t("share").replace("↗", "").trim()));
        });
        TextView cp = text("© 2026 Alfaris Labs · Saleh Ahmed. All rights reserved.", 12, MUTE, false);
        cp.setGravity(Gravity.CENTER);
        cp.setPadding(0, dp(16), 0, 0);
        root.addView(cp);

        setContentView(sv);
        updateClock();
    }

    CheckBox check(LinearLayout parent, String label, boolean on) {
        CheckBox c = new CheckBox(this);
        c.setText(label);
        c.setTextColor(INK);
        c.setTextSize(15);
        c.setChecked(on);
        if (Build.VERSION.SDK_INT >= 21) c.setButtonTintList(android.content.res.ColorStateList.valueOf(GOLD));
        c.setPadding(dp(4), dp(8), 0, dp(8));
        parent.addView(c);
        return c;
    }

    void updateClock() {
        if (clock == null) return;
        Calendar n = Calendar.getInstance();
        clock.setText(Clock.display(Clock.ui(this), n.get(Calendar.HOUR_OF_DAY), n.get(Calendar.MINUTE)));
        if (Clock.on(this)) {
            Calendar k = Clock.nextSpoken(this);
            nextTv.setText(t("next") + " " + Clock.display(Clock.ui(this), k.get(Calendar.HOUR_OF_DAY), k.get(Calendar.MINUTE)));
        } else nextTv.setText("");
    }

    String when(long ms) {
        Calendar k = Calendar.getInstance(); k.setTimeInMillis(ms);
        int i = li();
        int d = k.get(Calendar.DAY_OF_WEEK) - 1, m = k.get(Calendar.MONTH), dd = k.get(Calendar.DAY_OF_MONTH);
        String day = i == 0 ? Clock.BN_D[d] + ", " + Clock.bnDigits(dd) + " " + Clock.BN_M[m]
                : i == 1 ? Clock.FR_D[d] + " " + dd + " " + Clock.FR_M[m] : Clock.EN_D[d] + ", " + Clock.EN_M[m] + " " + dd;
        return day + " · " + Clock.display(Clock.ui(this), k.get(Calendar.HOUR_OF_DAY), k.get(Calendar.MINUTE));
    }

    int pick(LinearLayout row, String[] labels, int sel, int[] holder) {
        row.removeAllViews();
        for (int i = 0; i < labels.length; i++) {
            final int k = i;
            TextView c = chip(row, labels[i], i == sel, v -> { holder[0] = k; pick(row, labels, k, holder); });
            c.setTextSize(13.5f);
            c.setPadding(dp(4), dp(9), dp(4), dp(9));
        }
        return sel;
    }

    void addReminder() {
        final Calendar k = Calendar.getInstance();
        k.add(Calendar.HOUR_OF_DAY, 1); k.set(Calendar.MINUTE, 0); k.set(Calendar.SECOND, 0); k.set(Calendar.MILLISECOND, 0);
        LinearLayout f = new LinearLayout(this);
        f.setOrientation(LinearLayout.VERTICAL);
        f.setPadding(dp(18), dp(8), dp(18), dp(4));
        f.setBackgroundColor(CARD);
        ScrollView sv = new ScrollView(this); sv.addView(f);
        final EditText ti = new EditText(this);
        ti.setHint(t("what")); ti.setTextColor(INK); ti.setHintTextColor(MUTE); ti.setSingleLine(false);
        f.addView(ti);
        LinearLayout dr = row(f);
        final TextView[] db = new TextView[2];
        db[0] = chip(dr, "", false, null);
        db[1] = chip(dr, "", false, null);
        final Runnable showDT = () -> {
            db[0].setText("📅 " + when(k.getTimeInMillis()).split(" · ")[0]);
            db[1].setText("🕒 " + Clock.display(Clock.ui(this), k.get(Calendar.HOUR_OF_DAY), k.get(Calendar.MINUTE)));
        };
        showDT.run();
        db[0].setOnClickListener(v -> new android.app.DatePickerDialog(this, (dp_, y, mo, d) -> { k.set(y, mo, d); showDT.run(); },
                k.get(Calendar.YEAR), k.get(Calendar.MONTH), k.get(Calendar.DAY_OF_MONTH)).show());
        db[1].setOnClickListener(v -> new TimePickerDialog(this, (tp, hh, mm) -> { k.set(Calendar.HOUR_OF_DAY, hh); k.set(Calendar.MINUTE, mm); showDT.run(); },
                k.get(Calendar.HOUR_OF_DAY), k.get(Calendar.MINUTE), "fr".equals(Clock.ui(this))).show());
        f.addView(label(t("rep")));
        final int[] rep = {0}; pick(row(f), new String[]{t("r0"), t("r1"), t("r2"), t("r3")}, 0, rep);
        f.addView(label(t("how")));
        final int[] mode = {0}; pick(row(f), new String[]{t("mv"), t("ma")}, 0, mode);
        f.addView(label(t("pre")));
        final int[] pre = {0}; final int[] preM = {0, 5, 10, 15, 30};
        pick(row(f), new String[]{t("p0"), num(5) + " " + t("min"), num(10) + " " + t("min"), num(15) + " " + t("min"), num(30) + " " + t("min")}, 0, pre);
        final CheckBox ph = check(f, t("phone"), false);
        final AlertDialog dlg = new AlertDialog.Builder(this).setTitle(t("add").replace("＋", "").trim()).setView(sv)
                .setPositiveButton(t("save"), null).setNegativeButton(t("cancel"), null).create();
        dlg.setOnShowListener(d -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String title = ti.getText().toString().trim();
            if (title.isEmpty()) { ti.requestFocus(); return; }
            if (rep[0] == 0 && k.getTimeInMillis() <= System.currentTimeMillis()) {
                android.widget.Toast.makeText(this, t("past"), android.widget.Toast.LENGTH_LONG).show(); return;
            }
            Reminders.R r = new Reminders.R();
            r.title = title; r.t = k.getTimeInMillis(); r.rep = rep[0]; r.alarm = mode[0] == 1; r.pre = preM[pre[0]];
            Reminders.add(this, r);
            Reminders.rollForward(this);
            Reminders.scheduleAll(this);
            askNotify();
            if (ph.isChecked()) addToPhoneCalendar(r);
            dlg.dismiss();
            build();
        }));
        dlg.show();
    }

    TextView label(String s) { TextView v = text(s, 14, MUTE, false); v.setPadding(0, dp(12), 0, dp(2)); return v; }

    void addToPhoneCalendar(Reminders.R r) {
        try {
            Intent i = new Intent(Intent.ACTION_INSERT).setData(android.provider.CalendarContract.Events.CONTENT_URI)
                    .putExtra(android.provider.CalendarContract.EXTRA_EVENT_BEGIN_TIME, r.t)
                    .putExtra(android.provider.CalendarContract.EXTRA_EVENT_END_TIME, r.t + 30 * 60000L)
                    .putExtra(android.provider.CalendarContract.Events.TITLE, r.title);
            if (r.rep > 0) i.putExtra(android.provider.CalendarContract.Events.RRULE, r.rep == 1 ? "FREQ=DAILY" : r.rep == 2 ? "FREQ=WEEKLY" : "FREQ=MONTHLY");
            startActivity(i);
        } catch (Exception ignored) {}
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 42 && res == RESULT_OK && data != null) {
            Uri u = data.getParcelableExtra(android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
            sp.edit().putString("tone", u == null ? "" : u.toString()).apply();
            build();
        }
    }

    void pickVoice() {
        if (tts == null) return;
        final java.util.List<android.speech.tts.Voice> list = new java.util.ArrayList<>();
        String lang = Clock.locale(Clock.voice(this)).getLanguage();
        try {
            for (android.speech.tts.Voice vo : tts.getVoices())
                if (vo.getLocale() != null && lang.equals(vo.getLocale().getLanguage())) list.add(vo);
        } catch (Exception ignored) {}
        java.util.Collections.sort(list, (a, b) -> a.getName().compareTo(b.getName()));
        String[] items = new String[list.size() + 1];
        items[0] = t("vdef");
        for (int i = 0; i < list.size(); i++) {
            android.speech.tts.Voice vo = list.get(i);
            items[i + 1] = t("vn") + " " + num(i + 1) + " · " + vo.getLocale().getDisplayCountry() + (vo.isNetworkConnectionRequired() ? " " + t("vonly") : "");
        }
        new AlertDialog.Builder(this).setTitle(t("vc")).setItems(items, (d, w) -> {
            String key = "vname_" + Clock.voice(this);
            sp.edit().putString(key, w == 0 ? "" : list.get(w - 1).getName()).apply();
            build();
            testNow();
        }).show();
    }

    void askMinutes() {
        final EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setText(String.valueOf(Clock.interval(this)));
        e.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this).setTitle(t("ownq")).setView(e)
                .setPositiveButton(t("ok"), (d, w) -> {
                    try {
                        int v = Integer.parseInt(e.getText().toString().trim());
                        set("iv", Math.max(5, Math.min(720, v)));
                    } catch (Exception ignored) {}
                    build();
                })
                .setNegativeButton(t("cancel"), null).show();
    }

    void pickTime(final String key) {
        int m = "from".equals(key) ? Clock.from(this) : Clock.to(this);
        new TimePickerDialog(this, (tp, hh, mm) -> { set(key, hh * 60 + mm); build(); }, m / 60, m % 60, !"en".equals(Clock.ui(this)) && !"bn".equals(Clock.ui(this))).show();
    }

    void testNow() {
        Calendar n = Calendar.getInstance();
        Intent s = new Intent(this, SpeakService.class)
                .putExtra("h", n.get(Calendar.HOUR_OF_DAY)).putExtra("m", n.get(Calendar.MINUTE));
        try {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(s); else startService(s);
        } catch (Exception ignored) {}
    }

    void installVoice() {
        try {
            startActivity(new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA));
        } catch (Exception e) {
            try { startActivity(new Intent("com.android.settings.TTS_SETTINGS")); } catch (Exception ignored) {}
        }
    }

    void askNotify() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 3);
    }
}
