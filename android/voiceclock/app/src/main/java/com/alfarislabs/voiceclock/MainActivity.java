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
    static final String VER = "1.4.4", URL = "https://alfaris-group.github.io/";
    static final Map<String, String[]> S = new HashMap<>();

    static void s(String k, String bn, String fr, String en) { S.put(k, new String[]{bn, fr, en}); }

    static {
        s("app", "আলফারিস ভয়েস", "Alfaris Voice", "Alfaris Voice");
        s("sub", "সময়, নামাজ, রিমাইন্ডার আর নোটিফিকেশন মুখে বলে দেয়", "Dit à voix haute l'heure, les prières, les rappels et les notifications", "Speaks the time, prayers, reminders and notifications");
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
        s("desc", "কাজের মাঝে ফোন হাতে না নিয়েই সব শুনুন: সময়, নামাজ, রিমাইন্ডার আর বাছাই করা অ্যাপের নোটিফিকেশন, বাংলা, ফরাসি বা ইংরেজিতে। অ্যাপটা নিজে ইন্টারনেট ব্যবহার করে না।",
          "Écoutez sans prendre le téléphone : l'heure, les prières, les rappels et les notifications des applications choisies, en bengali, français ou anglais. L'application n'utilise pas internet.",
          "Hear it without picking up your phone: time, prayers, reminders and notifications from the apps you choose, in Bengali, French or English. The app itself uses no internet.");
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
        s("nr", "নোটিফিকেশন পড়ে শোনাও", "Lecture des notifications", "Read notifications aloud");
        s("nrd", "শুধু তোমার বেছে নেওয়া অ্যাপের নোটিফিকেশন পড়বে। ওপরের ঘড়ির দিন ও সময়ের ভেতরে, আর কল চলাকালে চুপ থাকবে।", "Seules les applications choisies sont lues, aux jours et heures de l'horloge. Silence pendant les appels.", "Only the apps you pick are read, within the clock's days and hours. Silent during calls.");
        s("nron", "পড়া চালু আছে — ছুঁয়ে বন্ধ করুন", "Lecture activée — touchez pour arrêter", "Reading on — tap to turn off");
        s("nroff", "পড়া বন্ধ আছে — ছুঁয়ে চালু করুন", "Lecture désactivée — touchez pour activer", "Reading off — tap to turn on");
        s("nracc", "অনুমতি দিন: নোটিফিকেশন অ্যাক্সেস", "Autoriser l'accès aux notifications", "Allow notification access");
        s("nrhelp", "যদি বোতামটা ঝাপসা থাকে বা \"Restricted setting\" লেখা আসে: নিচের \"অ্যাপ তথ্য\" খুলে ওপরের ⋮ চাপো, \"Allow restricted settings\" দাও, তারপর আবার অনুমতি দাও।", "Si l'accès est grisé : ouvrez les infos de l'appli, menu ⋮, « Autoriser les paramètres restreints », puis réessayez.", "If access is greyed out: open App info, tap ⋮, choose Allow restricted settings, then try again.");
        s("nrinfo", "অ্যাপ তথ্য", "Infos de l'application", "App info");
        s("nrapps", "কোন কোন অ্যাপ পড়বে", "Choisir les applications", "Choose apps");
        s("nrnone", "এখনো কোনো অ্যাপ বাছা হয়নি", "Aucune application choisie", "No apps chosen yet");
        s("nrbody", "মেসেজের ভেতরের লেখাও পড়বে (বন্ধ থাকলে শুধু কে পাঠিয়েছে বলবে)", "Lire aussi le texte (sinon seulement l'expéditeur)", "Read the message too (otherwise only the sender)");
        s("nrcode", "গোপন কোড (OTP/PIN) মুখে বলবে না", "Ne pas lire les codes secrets (OTP/PIN)", "Never read secret codes (OTP/PIN)");
        s("nrsil", "ফোন সাইলেন্টে থাকলেও পড়বে", "Lire même en mode silencieux", "Read even when the phone is silent");
        s("nrrep", "না দেখা পর্যন্ত কতক্ষণ পর পর আবার পড়বে", "Relire tant que non lue, toutes les", "Read again until seen, every");
        s("nr1", "একবারই", "Une fois", "Once");
        s("nrq", "কত মিনিট পর পর আবার পড়বে? (১ – ৭২০)", "Relire toutes les combien de minutes ? (1 – 720)", "Read again every how many minutes? (1 – 720)");
        s("nrrepn", "নোটিফিকেশন দেখে ফেললে বা সরিয়ে দিলে আর পড়বে না। ফোন অনেকক্ষণ স্ক্রিন বন্ধ থাকলে ১০ মিনিটের কম বিরতি একটু দেরি হতে পারে।", "La relecture s'arrête dès que la notification disparaît. Écran éteint longtemps, un intervalle court peut être retardé.", "Repeating stops once the notification is gone. With the screen off for long, short intervals may be delayed.");
        s("t0", "ঘড়ি", "Horloge", "Clock");
        s("t1", "নোটিফিকেশন", "Alertes", "Alerts");
        s("t2", "নামাজ", "Prière", "Prayer");
        s("t3", "রিমাইন্ডার", "Rappels", "Reminders");
        s("t4", "আরও", "Plus", "More");
        s("nrnight", "রাতে ঘুমের সময় কিছু পড়বে না", "Ne rien lire la nuit", "Read nothing at night");
        s("now", "▶  এখন পড়ো", "▶  Lire maintenant", "▶  Read now");
        s("nowh", "না দেখা নোটিফিকেশন ভেতরের লেখাসহ পড়বে। আবার চাপলে থামবে। ফোনের কুইক প্যানেলে ✎ চেপে \"এখন পড়ো\" বোতামটা যোগ করলে অ্যাপ না খুলেই চাপতে পারবে।", "Lit les notifications non lues avec leur texte ; un second appui arrête. Ajoutez aussi le bouton aux réglages rapides.", "Reads unread notifications with their text; press again to stop. You can also add the button to Quick Settings.");
        s("nrkinds", "কী কী জানাবে", "Quoi annoncer", "What to announce");
        s("k0", "মেসেজ (চ্যাট আর SMS)", "Messages (discussions et SMS)", "Messages (chats and SMS)");
        s("k1", "মিসড কল", "Appels manqués", "Missed calls");
        s("k2", "ইমেইল", "E-mails", "Emails");
        s("k3", "অন্য সব নোটিফিকেশন (অফার, পারচেজ ইত্যাদি)", "Toutes les autres notifications", "All other notifications");
        s("smart", "স্মার্ট ফিচার", "Fonctions intelligentes", "Smart features");
        s("vip", "⭐ জরুরি নাম বা শব্দ", "⭐ Noms ou mots importants", "⭐ Important names or words");
        s("viph", "কমা দিয়ে লেখো (যেমন: অর্ডার, commande)। এগুলো থাকলে \"জরুরি\" বলে পড়বে, ঘড়ির সময়ের বাইরে বা ফোন সাইলেন্ট থাকলেও। রাতের নীরবতা আর কলের সময় পড়বে না।", "Séparés par des virgules. Annoncés comme importants, même hors des heures ou en silencieux, mais jamais la nuit ni en appel.", "Separate with commas. Read as important even outside hours or on silent, but never at night or during a call.");
        s("nrhead", "হেডফোন/ব্লুটুথ না থাকলে লেখা পড়বে না, শুধু কে পাঠিয়েছে", "Sans casque, dire seulement l'expéditeur", "Without headphones, say only the sender");
        s("nrshake", "ফোন ঝাঁকালে পড়া থামবে", "Secouer pour arrêter", "Shake to stop reading");
        s("nrbatt", "ব্যাটারি ২০% হলে আর ফুল চার্জ হলে জানাবে", "Annoncer batterie faible (20 %) et pleine", "Say when battery is low (20%) or full");
        s("nrstop", "■  পড়া থামাও", "■  Arrêter la lecture", "■  Stop reading");
        s("pray", "নামাজের ওয়াক্ত", "Heures de prière", "Prayer times");
        s("prayd", "ওয়াক্ত শুরু হলে আর শেষ হওয়ার আগে মুখে জানিয়ে দেবে। ইন্টারনেট লাগে না।", "Annonce vocale au début de chaque prière et avant sa fin. Sans internet.", "Voice alerts when each prayer starts and before it ends. No internet needed.");
        s("pon", "নামাজের রিমাইন্ডার চালু — ছুঁয়ে বন্ধ করুন", "Rappels de prière activés — touchez pour arrêter", "Prayer alerts on — tap to turn off");
        s("poff", "নামাজের রিমাইন্ডার বন্ধ — ছুঁয়ে চালু করুন", "Rappels de prière désactivés — touchez pour activer", "Prayer alerts off — tap to turn on");
        s("pnow", "এখন চলছে:", "En cours :", "Now:");
        s("pleft", "বাকি", "reste", "left");
        s("pnext", "পরের ওয়াক্ত:", "Prochaine prière :", "Next prayer:");
        s("pwhich", "কোন কোন ওয়াক্তে জানাবে", "Quelles prières", "Which prayers");
        s("padhan", "ওয়াক্ত শুরুর আজানের সময় জানাবে (কতক্ষণ ওয়াক্ত আছে সহ)", "Annoncer le début de la prière (avec le temps restant)", "Announce when the prayer starts (with the time it lasts)");
        s("ppre", "শুরুর আগে জানাবে (কত মিনিট আগে)", "Prévenir avant le début (minutes)", "Warn before it starts (minutes)");
        s("pcp", "ওয়াক্ত শেষ হওয়ার কত মিনিট আগে জানাবে (একাধিক বাছতে পারো)", "Combien de minutes avant la fin (plusieurs choix)", "Minutes left to warn at (pick several)");
        s("prep", "ওয়াক্ত চলাকালে প্রতি কত মিনিট পর পর বাকি সময় জানাবে", "Pendant la prière, rappeler le temps restant toutes les (min)", "During the prayer, say the time left every (min)");
        s("poffs", "বন্ধ", "Non", "Off");
        s("pmeth", "সময় হিসাবের পদ্ধতি", "Méthode de calcul", "Calculation method");
        s("pm0", "করাচি", "Karachi", "Karachi");
        s("pm1", "মুসলিম ওয়ার্ল্ড লীগ", "Ligue islamique mondiale", "Muslim World League");
        s("pm2", "মিসরীয়", "Égyptienne", "Egyptian");
        s("pm3", "উম্মুল কুরা", "Oumm al-Qora", "Umm al-Qura");
        s("pasr", "আসরের পদ্ধতি", "Méthode pour l'Asr", "Asr method");
        s("pa1", "হানাফি", "Hanafite", "Hanafi");
        s("pa0", "শাফেয়ি/অন্যান্য", "Chaféite/autres", "Shafi'i/others");
        s("ploc", "জায়গা", "Lieu", "Location");
        s("plocd", "বুয়াকে (ডিফল্ট)", "Bouaké (par défaut)", "Bouaké (default)");
        s("plocg", "ফোনের জায়গা", "Position du téléphone", "Phone location");
        s("plocb", "📍  আমার এখনকার জায়গা ব্যবহার করুন", "📍  Utiliser ma position", "📍  Use my current location");
        s("plocr", "বুয়াকে-তে ফিরে যান", "Revenir à Bouaké", "Back to Bouaké");
        s("plocok", "জায়গা ঠিক হয়েছে", "Position enregistrée", "Location saved");
        s("plocno", "জায়গা পাওয়া যায়নি — ফোনের লোকেশন চালু করে আবার চেষ্টা করুন", "Position introuvable — activez la localisation et réessayez", "No location found — turn on phone location and try again");
        s("ptest", "▶  নামাজের ঘোষণা শুনুন", "▶  Écouter une annonce", "▶  Hear a prayer alert");
        s("pnote", "ওয়াক্ত শেষ হয়ে গেলে আর কিছু জানাবে না। ফজরের ওয়াক্ত সূর্যোদয় পর্যন্ত। সময় একটু এদিক-ওদিক হতে পারে, তাই মসজিদের সময়ের সাথে মিলিয়ে নিও।", "Plus aucune annonce une fois la prière passée. Le Fajr dure jusqu'au lever du soleil. Les heures peuvent différer un peu : comparez avec votre mosquée.", "Nothing is announced once a prayer time has passed. Fajr lasts until sunrise. Times can differ slightly, so compare with your mosque.");
    }

    TextView prayTv;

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
        Prayer.schedule(this);
        build();
        checkVoice();
    }

    @Override protected void onResume() { super.onResume(); if (clock != null) build(); h.post(tick); if (Clock.on(this)) Clock.schedule(this); Prayer.schedule(this); }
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

    int tab, shownTab;
    ScrollView page;
    ClockFace face;
    TextView dateTv;

    void build() {
        final int keep = page != null && shownTab == tab ? page.getScrollY() : 0;
        shownTab = tab;
        clock = null; nextTv = null; prayTv = null; face = null; dateTv = null;
        ScrollView sv = new ScrollView(this);
        page = sv;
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
            // One tap changes both the screen text and the spoken language.
            c.setOnClickListener(v -> { set("ui", u); set("voice", u); build(); checkVoice(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.leftMargin = dp(6);
            hd.addView(c, lp);
        }
        root.addView(text(t("sub"), 14, MUTE, false));

        if (tab == 0) {
        // Big clock + on/off
        LinearLayout c0 = card(root);
        GradientDrawable hero = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF1F7259, CARD});
        hero.setCornerRadius(dp(28));
        c0.setBackground(hero);
        face = new ClockFace(this);
        LinearLayout.LayoutParams fl = new LinearLayout.LayoutParams(dp(190), dp(190));
        fl.gravity = Gravity.CENTER_HORIZONTAL;
        c0.addView(face, fl);
        clock = text("", 44, INK, true);
        clock.setGravity(Gravity.CENTER);
        c0.addView(clock);
        dateTv = text("", 15, GOLD, false);
        dateTv.setGravity(Gravity.CENTER);
        c0.addView(dateTv);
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

        }

        if (tab == 1) notifyCard(root);
        if (tab == 2) prayerCard(root);

        if (tab == 3) {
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

        }

        if (tab == 4) {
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
        }

        LinearLayout frame = new LinearLayout(this);
        frame.setOrientation(LinearLayout.VERTICAL);
        frame.setBackgroundColor(BG);
        frame.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout nav = new LinearLayout(this);
        nav.setBackgroundColor(CARD);
        nav.setPadding(dp(4), dp(6), dp(4), dp(6));
        String[] icons = {"🕒", "📩", "🕌", "🔔", "⚙"};
        for (int i = 0; i < 5; i++) {
            final int k = i;
            TextView item = text(icons[i] + "\n" + t("t" + i), 11, i == tab ? DARK : INK, i == tab);
            item.setGravity(Gravity.CENTER);
            item.setPadding(0, dp(6), 0, dp(6));
            if (i == tab) item.setBackground(round(GOLD, 14));
            item.setOnClickListener(v -> { tab = k; build(); });
            nav.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
        }
        frame.addView(nav, new LinearLayout.LayoutParams(-1, -2));
        setContentView(frame);
        sv.post(() -> sv.scrollTo(0, keep));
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
        updatePray();
        if (clock == null) return;
        Calendar n = Calendar.getInstance();
        face.invalidate();
        dateTv.setText(when(n.getTimeInMillis()).split(" · ")[0]);
        clock.setText(Clock.display(Clock.ui(this), n.get(Calendar.HOUR_OF_DAY), n.get(Calendar.MINUTE)));
        if (Clock.on(this)) {
            Calendar k = Clock.nextSpoken(this);
            nextTv.setText(t("next") + " " + Clock.display(Clock.ui(this), k.get(Calendar.HOUR_OF_DAY), k.get(Calendar.MINUTE)));
        } else nextTv.setText("");
    }

    String hmMs(long ms) {
        Calendar k = Calendar.getInstance(); k.setTimeInMillis(ms);
        return hm(k.get(Calendar.HOUR_OF_DAY) * 60 + k.get(Calendar.MINUTE));
    }

    void updatePray() {
        if (prayTv == null) return;
        String ui = Clock.ui(this);
        String[] pn = Prayer.names(ui);
        long now = System.currentTimeMillis();
        long[] cur = Prayer.current(this);
        if (cur != null) {
            int left = (int) ((cur[2] - now + 59999) / 60000);
            prayTv.setText("🕌 " + t("pnow") + " " + pn[(int) cur[0]] + " · " + Prayer.dur(ui, left) + " " + t("pleft"));
        } else {
            long[] up = Prayer.upcoming(this);
            prayTv.setText(up == null ? "" : "🕌 " + t("pnext") + " " + pn[(int) up[0]] + " · " + hmMs(up[1]));
        }
    }

    void pset(String k, int v) { sp.edit().putInt(k, v).apply(); Prayer.schedule(this); build(); }

    void prayerCard(LinearLayout root) {
        String ui = Clock.ui(this);
        String[] pn = Prayer.names(ui);
        LinearLayout c = card(root);
        c.addView(text("🕌  " + t("pray"), 17, INK, true));
        c.addView(text(t("prayd"), 13, MUTE, false));
        final boolean pon = Prayer.on(this);
        button(c, pon ? t("pon") : t("poff"), pon ? GOLD : CARD2, pon ? DARK : INK, v -> {
            boolean n = !Prayer.on(this);
            sp.edit().putBoolean("pr_on", n).apply();
            Prayer.schedule(this);
            if (n) askNotify();
            build();
        });
        prayTv = text("", 14.5f, 0xFF8EE0B8, true);
        prayTv.setPadding(0, dp(10), 0, 0);
        c.addView(prayTv);

        // Today's times: start - end
        Calendar today = Calendar.getInstance();
        StringBuilder sb = new StringBuilder();
        for (int p = 0; p < 5; p++) {
            long[] w = Prayer.window(this, today, p);
            if (p > 0) sb.append("\n");
            sb.append(pn[p]).append("   ").append(hmMs(w[0])).append("  →  ").append(hmMs(w[1]));
        }
        TextView tl = text(sb.toString(), 14, INK, false);
        tl.setLineSpacing(0, 1.35f);
        tl.setPadding(0, dp(8), 0, 0);
        c.addView(tl);
        if (!pon) { updatePray(); return; }

        c.addView(label(t("pwhich")));
        LinearLayout rw = row(c);
        for (int p = 0; p < 5; p++) {
            final int bit = 1 << p;
            TextView ch = chip(rw, pn[p], Prayer.enabled(this, p), v -> pset("pr_mask", Prayer.mask(this) ^ bit));
            ch.setTextSize(13);
            ch.setPadding(0, dp(9), 0, dp(9));
        }
        CheckBox ad = check(c, t("padhan"), Prayer.adhan(this));
        ad.setOnCheckedChangeListener((b, x) -> { sp.edit().putBoolean("pr_adhan", x).apply(); Prayer.schedule(this); });

        c.addView(label(t("ppre")));
        LinearLayout rp = row(c);
        for (final int m : Prayer.PRE) chip(rp, m == 0 ? t("p0") : num(m), Prayer.pre(this) == m, v -> pset("pr_pre", m));

        c.addView(label(t("pcp")));
        LinearLayout rc1 = row(c), rc2 = row(c);
        for (int i = 0; i < Prayer.CP.length; i++) {
            final int bit = 1 << i;
            chip(i < 4 ? rc1 : rc2, num(Prayer.CP[i]), (Prayer.cpMask(this) & bit) != 0, v -> pset("pr_cp", Prayer.cpMask(this) ^ bit));
        }

        c.addView(label(t("prep")));
        LinearLayout rr = row(c);
        for (final int m : Prayer.REP) chip(rr, m == 0 ? t("poffs") : num(m), Prayer.rep(this) == m, v -> pset("pr_rep", m));

        c.addView(label(t("pmeth")));
        LinearLayout rm1 = row(c), rm2 = row(c);
        for (int i = 0; i < 4; i++) { final int k = i; chip(i < 2 ? rm1 : rm2, t("pm" + i), Prayer.method(this) == i, v -> pset("pr_m", k)); }
        c.addView(label(t("pasr")));
        LinearLayout ra = row(c);
        chip(ra, t("pa1"), Prayer.hanafi(this), v -> { sp.edit().putBoolean("pr_h", true).apply(); Prayer.schedule(this); build(); });
        chip(ra, t("pa0"), !Prayer.hanafi(this), v -> { sp.edit().putBoolean("pr_h", false).apply(); Prayer.schedule(this); build(); });

        c.addView(label(t("ploc") + ": " + (Prayer.gps(this) ? t("plocg") : t("plocd"))
                + String.format(java.util.Locale.US, " (%.2f, %.2f)", Prayer.lat(this), Prayer.lng(this))));
        button(c, t("plocb"), CARD2, INK, v -> useLocation());
        if (Prayer.gps(this)) button(c, t("plocr"), CARD2, INK, v -> {
            sp.edit().putBoolean("pr_gps", false).putFloat("pr_lat", (float) Prayer.BOUAKE_LAT).putFloat("pr_lng", (float) Prayer.BOUAKE_LNG).apply();
            Prayer.schedule(this); build();
        });
        button(c, t("ptest"), CARD2, INK, v -> testPrayer());
        TextView nt = text(t("pnote"), 12.5f, MUTE, false);
        nt.setPadding(0, dp(10), 0, 0);
        c.addView(nt);
        updatePray();
    }

    void notifyCard(LinearLayout root) {
        LinearLayout c = card(root);
        c.addView(text("📩  " + t("nr"), 17, INK, true));
        c.addView(text(t("nrd"), 13, MUTE, false));
        final boolean on = NotifyReader.on(this);
        button(c, on ? t("nron") : t("nroff"), on ? GOLD : CARD2, on ? DARK : INK, v -> {
            sp.edit().putBoolean("nr_on", !NotifyReader.on(this)).apply();
            if (NotifyReader.on(this)) askNotify(); else NotifyReader.hush();
            build();
        });
        if (!on) return;
        if (!NotifyReader.allowed(this)) {
            button(c, "🔓  " + t("nracc"), GOLD, DARK, v -> {
                try { startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")); } catch (Exception ignored) {}
            });
            TextView help = text(t("nrhelp"), 13, 0xFFFFC46B, false);
            help.setPadding(0, dp(8), 0, 0);
            c.addView(help);
            button(c, "ⓘ  " + t("nrinfo"), CARD2, INK, v -> {
                try { startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()))); } catch (Exception ignored) {}
            });
        }
        button(c, t("now"), GOLD, DARK, v -> { if (NotifyReader.live != null) NotifyReader.live.readNow(); });
        c.addView(text(t("nowh"), 12.5f, MUTE, false));
        int n = NotifyReader.apps(this).size();
        button(c, "📱  " + t("nrapps") + (n > 0 ? " (" + num(n) + ")" : ""), CARD2, INK, v -> pickApps());
        if (n == 0) c.addView(text(t("nrnone"), 13, 0xFFFFC46B, false));
        c.addView(label(t("nrkinds")));
        for (int i = 0; i < 4; i++) {
            final int k = i;
            CheckBox kb = check(c, t("k" + i), NotifyReader.reads(this, i));
            kb.setOnCheckedChangeListener((x, y) -> sp.edit().putBoolean(NotifyReader.KIND_KEY[k], y).apply());
        }
        CheckBox b = check(c, t("nrbody"), NotifyReader.body(this));
        b.setOnCheckedChangeListener((x, y) -> sp.edit().putBoolean("nr_text", y).apply());
        CheckBox k = check(c, t("nrcode"), NotifyReader.hideCodes(this));
        k.setOnCheckedChangeListener((x, y) -> sp.edit().putBoolean("nr_codes", y).apply());
        CheckBox s = check(c, t("nrsil"), NotifyReader.onSilent(this));
        s.setOnCheckedChangeListener((x, y) -> sp.edit().putBoolean("nr_silent", y).apply());
        CheckBox night = check(c, t("nrnight"), NotifyReader.night(this));
        night.setOnCheckedChangeListener((x, y) -> { sp.edit().putBoolean("nr_night", y).apply(); build(); });
        if (NotifyReader.night(this)) {
            LinearLayout nr = row(c);
            chip(nr, t("from") + "  " + hm(NotifyReader.nightFrom(this)), false, v -> pickTime("nr_nf"));
            chip(nr, t("to") + "  " + hm(NotifyReader.nightTo(this)), false, v -> pickTime("nr_nt"));
        }
        c.addView(label(t("nrrep")));
        int ev = NotifyReader.every(this);
        int[] presets = {0, 2, 5, 10, 15, 30, 60};
        LinearLayout p1 = row(c), p2 = row(c);
        boolean found = false;
        for (int i = 0; i < presets.length; i++) {
            final int m = presets[i];
            if (m == ev) found = true;
            chip(i < 4 ? p1 : p2, m == 0 ? t("nr1") : num(m) + " " + t("min"), m == ev, v -> setRepeat(m));
        }
        chip(p2, found ? t("own") : num(ev) + " " + t("min") + " ✎", !found, v -> {
            final EditText e = new EditText(this);
            e.setInputType(InputType.TYPE_CLASS_NUMBER);
            new AlertDialog.Builder(this).setTitle(t("nrq")).setView(e)
                    .setPositiveButton(t("ok"), (d, w) -> {
                        try { setRepeat(Math.max(1, Math.min(720, Integer.parseInt(e.getText().toString().trim())))); }
                        catch (Exception ignored) {}
                    })
                    .setNegativeButton(t("cancel"), null).show();
        });
        c.addView(text(t("nrrepn"), 12.5f, MUTE, false));
        TextView sh = text("✨ " + t("smart"), 15, GOLD, true);
        sh.setPadding(0, dp(14), 0, 0);
        c.addView(sh);
        String vip = NotifyReader.vip(this);
        button(c, t("vip") + (vip.isEmpty() ? "" : ": " + vip), CARD2, INK, v -> {
            final EditText e = new EditText(this);
            e.setText(NotifyReader.vip(this));
            new AlertDialog.Builder(this).setTitle(t("vip")).setMessage(t("viph")).setView(e)
                    .setPositiveButton(t("ok"), (d, w) -> { sp.edit().putString("nr_vip", e.getText().toString().trim()).apply(); build(); })
                    .setNegativeButton(t("cancel"), null).show();
        });
        CheckBox hp = check(c, t("nrhead"), NotifyReader.privateText(this));
        hp.setOnCheckedChangeListener((x, y) -> sp.edit().putBoolean("nr_head", y).apply());
        CheckBox sk = check(c, t("nrshake"), NotifyReader.shakeStops(this));
        sk.setOnCheckedChangeListener((x, y) -> sp.edit().putBoolean("nr_shake", y).apply());
        CheckBox bt = check(c, t("nrbatt"), NotifyReader.battery(this));
        bt.setOnCheckedChangeListener((x, y) -> sp.edit().putBoolean("nr_batt", y).apply());
        button(c, t("nrstop"), CARD2, INK, v -> NotifyReader.hush());
    }

    void setRepeat(int minutes) {
        sp.edit().putInt("nr_rep", minutes).apply();
        if (NotifyReader.live != null) { NotifyReader.live.cancelRepeat(); NotifyReader.live.plan(true); }
        build();
    }

    /** Checklist of launchable apps; chosen ones first. */
    void pickApps() {
        android.content.pm.PackageManager pm = getPackageManager();
        final java.util.Set<String> chosen = NotifyReader.apps(this);
        final Map<String, String> names = new HashMap<>();
        for (android.content.pm.ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
            String p = r.activityInfo.packageName;
            if (!p.equals(getPackageName())) names.put(p, r.activityInfo.applicationInfo.loadLabel(pm).toString());
        }
        final java.util.List<String> list = new java.util.ArrayList<>(names.keySet());
        java.util.Collections.sort(list, (a, b) -> chosen.contains(a) != chosen.contains(b)
                ? (chosen.contains(a) ? -1 : 1) : names.get(a).compareToIgnoreCase(names.get(b)));
        CharSequence[] items = new CharSequence[list.size()];
        boolean[] on = new boolean[list.size()];
        for (int i = 0; i < list.size(); i++) { items[i] = names.get(list.get(i)); on[i] = chosen.contains(list.get(i)); }
        new AlertDialog.Builder(this).setTitle(t("nrapps"))
                .setMultiChoiceItems(items, on, (d, i, x) -> { if (x) chosen.add(list.get(i)); else chosen.remove(list.get(i)); })
                .setPositiveButton(t("ok"), (d, w) -> { NotifyReader.setApps(this, chosen); build(); })
                .setNegativeButton(t("cancel"), null).show();
    }

    void testPrayer() {
        String v = Clock.voice(this);
        long now = System.currentTimeMillis();
        long[] cur = Prayer.current(this);
        String say;
        if (cur != null) say = Prayer.say(v, 1, (int) cur[0], (int) Math.max(1, (cur[2] - now + 30000) / 60000));
        else {
            long[] up = Prayer.upcoming(this);
            say = up == null ? "" : Prayer.say(v, 0, (int) up[0], (int) Math.max(1, (up[1] - now + 30000) / 60000));
        }
        if (say.isEmpty()) return;
        Intent s = new Intent(this, SpeakService.class).putExtra("pray", say);
        try {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(s); else startService(s);
        } catch (Exception ignored) {}
    }

    void useLocation() {
        if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION") != 0) {
            requestPermissions(new String[]{"android.permission.ACCESS_COARSE_LOCATION"}, 5);
            return;
        }
        fetchLocation();
    }

    void fetchLocation() {
        android.location.Location best = null;
        try {
            android.location.LocationManager lm = (android.location.LocationManager) getSystemService(LOCATION_SERVICE);
            if (lm != null) for (String pv : lm.getProviders(true)) {
                android.location.Location l = lm.getLastKnownLocation(pv);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
        } catch (Exception ignored) {}
        if (best == null) {
            android.widget.Toast.makeText(this, t("plocno"), android.widget.Toast.LENGTH_LONG).show();
            return;
        }
        sp.edit().putBoolean("pr_gps", true).putFloat("pr_lat", (float) best.getLatitude()).putFloat("pr_lng", (float) best.getLongitude()).apply();
        Prayer.schedule(this);
        android.widget.Toast.makeText(this, t("plocok"), android.widget.Toast.LENGTH_SHORT).show();
        build();
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] perms, int[] res) {
        super.onRequestPermissionsResult(req, perms, res);
        if (req == 5 && res.length > 0 && res[0] == 0) fetchLocation();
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
        int m = "nr_nf".equals(key) ? NotifyReader.nightFrom(this) : "nr_nt".equals(key) ? NotifyReader.nightTo(this)
                : "from".equals(key) ? Clock.from(this) : Clock.to(this);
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
