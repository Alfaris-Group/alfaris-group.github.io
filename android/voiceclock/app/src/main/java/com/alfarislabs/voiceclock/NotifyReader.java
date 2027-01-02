package com.alfarislabs.voiceclock;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.IntentFilter;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioDeviceInfo;
import android.os.BatteryManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.provider.Telephony;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.telecom.TelecomManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Reads aloud the notifications of the apps the user picked. Nothing is stored or sent anywhere. */
public class NotifyReader extends NotificationListenerService {
    static NotifyReader live;

    final Handler h = new Handler(Looper.getMainLooper());
    TextToSpeech tts;
    boolean ready;
    final List<String[]> waiting = new ArrayList<>();
    final Map<String, Long> seen = new LinkedHashMap<>();
    int seq, last;
    long planned;
    boolean loud, speaking;
    AudioFocusRequest focus;

    // ---- settings ----
    static boolean on(Context c) { return Clock.sp(c).getBoolean("nr_on", false); }
    static boolean body(Context c) { return Clock.sp(c).getBoolean("nr_text", false); }
    static boolean hideCodes(Context c) { return Clock.sp(c).getBoolean("nr_codes", true); }
    static boolean onSilent(Context c) { return Clock.sp(c).getBoolean("nr_silent", false); }
    /** Minutes between repeats while the notification is still unread; 0 = read once. */
    static int every(Context c) { return Clock.sp(c).getInt("nr_rep", 0); }
    static boolean night(Context c) { return Clock.sp(c).getBoolean("nr_night", true); }
    static int nightFrom(Context c) { return Clock.sp(c).getInt("nr_nf", 0); }
    static int nightTo(Context c) { return Clock.sp(c).getInt("nr_nt", 5 * 60); }
    static String vip(Context c) { return Clock.sp(c).getString("nr_vip", ""); }
    static boolean privateText(Context c) { return Clock.sp(c).getBoolean("nr_head", false); }
    static boolean shakeStops(Context c) { return Clock.sp(c).getBoolean("nr_shake", true); }
    static boolean battery(Context c) { return Clock.sp(c).getBoolean("nr_batt", false); }
    static final int CHAT = 0, CALL = 1, MAIL = 2, OTHER = 3;
    static final String[] KIND_KEY = {"nr_chat", "nr_call", "nr_mail", "nr_other"};
    static boolean reads(Context c, int kind) { return Clock.sp(c).getBoolean(KIND_KEY[kind], kind <= CALL); }
    static Set<String> apps(Context c) { return new HashSet<>(Clock.sp(c).getStringSet("nr_apps", new HashSet<String>())); }
    static void setApps(Context c, Set<String> s) { Clock.sp(c).edit().putStringSet("nr_apps", s).apply(); }

    /** True when the user has granted "Notification access" to this app. */
    static boolean allowed(Context c) {
        String flat = Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
        if (flat == null) return false;
        for (String s : flat.split(":")) {
            ComponentName n = ComponentName.unflattenFromString(s);
            if (n != null && n.getPackageName().equals(c.getPackageName())) return true;
        }
        return false;
    }

    static void hush() {
        NotifyReader r = live;
        if (r == null) return;
        r.cancelRepeat();
        r.silence();
    }

    @Override public void onListenerConnected() { live = this; plan(false); watchPower(); }

    @Override public void onListenerDisconnected() {
        shut();
        if (Build.VERSION.SDK_INT >= 24) requestRebind(new ComponentName(this, NotifyReader.class));
    }

    @Override public void onDestroy() { shut(); super.onDestroy(); }

    void shut() {
        live = null;
        if (watching) { unregisterReceiver(power); watching = false; }
        cancelRepeat();
        h.removeCallbacksAndMessages(null);
        if (tts != null) { try { tts.shutdown(); } catch (Exception ignored) {} tts = null; }
        ready = false;
        release();
    }

    boolean quiet() { return quiet(false); }

    boolean quiet(boolean urgent) {
        if (!on(this) || Clock.muted(this) || SpeakService.inCall(this)) return true;
        Calendar n = Calendar.getInstance();
        if (night(this) && Speech.between(n.get(Calendar.HOUR_OF_DAY) * 60 + n.get(Calendar.MINUTE), nightFrom(this), nightTo(this))) return true;
        if (urgent) return false;
        if (!Clock.dayOk(this, n) || !Clock.active(this, n.get(Calendar.HOUR_OF_DAY) * 60 + n.get(Calendar.MINUTE))) return true;
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        return !onSilent(this) && am != null && am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL;
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (!wanted(sbn)) return;
        String[] m = message(sbn);
        if (quiet(!m[3].isEmpty())) { plan(false); return; }
        // Apps often post the same message again; do not repeat it at once.
        long now = System.currentTimeMillis();
        String key = sbn.getKey() + '|' + m[0] + '|' + str(sbn.getNotification().extras.getCharSequence(Notification.EXTRA_TEXT))
                + '|' + sbn.getNotification().when / 60000;
        Long before = seen.get(key);
        seen.put(key, now);
        if (seen.size() > 60) seen.remove(seen.keySet().iterator().next());
        if (before != null && now - before < 600000) return;
        add(m);
        start();
        plan(false);
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        if (unread().isEmpty()) cancelRepeat();
    }

    boolean wanted(StatusBarNotification sbn) { return on(this) && chosen(sbn); }

    boolean chosen(StatusBarNotification sbn) {
        if (sbn == null || sbn.getPackageName().equals(getPackageName())) return false;
        Notification n = sbn.getNotification();
        if (n == null || sbn.isOngoing() || (n.flags & (Notification.FLAG_GROUP_SUMMARY | Notification.FLAG_FOREGROUND_SERVICE)) != 0) return false;
        if (Notification.CATEGORY_CALL.equals(n.category) || Notification.CATEGORY_PROGRESS.equals(n.category)) return false;
        Bundle x = n.extras;
        if (x == null) return false;
        int k = kind(sbn);
        if (!reads(this, k) || !(apps(this).contains(sbn.getPackageName()) || (k == CALL && phoneApp(sbn.getPackageName())))) return false;
        return !(str(x.getCharSequence(Notification.EXTRA_TITLE)).isEmpty() && str(x.getCharSequence(Notification.EXTRA_TEXT)).isEmpty());
    }

    /** Chat or SMS, missed call, e-mail, or anything else. */
    int kind(StatusBarNotification sbn) {
        Notification n = sbn.getNotification();
        Bundle x = n.extras;
        String pkg = sbn.getPackageName();
        if ("missed_call".equals(n.category)) return CALL;
        if (Notification.CATEGORY_MESSAGE.equals(n.category) || x.containsKey(Notification.EXTRA_MESSAGES)) return CHAT;
        if (Speech.missedCall(str(x.getCharSequence(Notification.EXTRA_TITLE)) + " " + str(x.getCharSequence(Notification.EXTRA_TEXT)))) return CALL;
        if (Notification.CATEGORY_EMAIL.equals(n.category) || pkg.equals("com.google.android.gm")
                || pkg.equals("com.samsung.android.email.provider") || pkg.equals("com.microsoft.office.outlook")) return MAIL;
        // Some SMS apps do not label their notifications.
        if (n.category == null && pkg.equals(Telephony.Sms.getDefaultSmsPackage(this))) return CHAT;
        return OTHER;
    }

    /** The phone's own missed-call notice; some phones post it from a hidden system app, so it needs no ticking. */
    boolean phoneApp(String pkg) {
        if (pkg.equals("com.android.server.telecom")) return true;
        TelecomManager tm = (TelecomManager) getSystemService(Context.TELECOM_SERVICE);
        return tm != null && pkg.equals(tm.getDefaultDialerPackage());
    }

    /** {heading, message, message language} in the chosen privacy settings. */
    String[] message(StatusBarNotification sbn) { return message(sbn, false); }

    /** asked = the user pressed "read now", so the text itself is read. */
    String[] message(StatusBarNotification sbn, boolean asked) {
        Bundle x = sbn.getNotification().extras;
        String title = str(x.getCharSequence(Notification.EXTRA_TITLE));
        String text = str(x.getCharSequence(Notification.EXTRA_TEXT));
        String app = sbn.getPackageName();
        try {
            PackageManager pm = getPackageManager();
            app = pm.getApplicationLabel(pm.getApplicationInfo(sbn.getPackageName(), 0)).toString();
        } catch (Exception ignored) {}
        String v = Clock.voice(this);
        boolean code = hideCodes(this) && Speech.secret(title + " " + text);
        boolean urgent = Speech.important(title + " " + text, vip(this));
        boolean show = asked || (body(this) && (!privateText(this) || headphones()));
        String msg = !show ? "" : code ? Speech.secretNote(v) : Speech.clean(text);
        int k = kind(sbn);
        String from = Speech.secret(title) ? "" : Speech.sender(title);
        if (k == CALL) {
            // Phones put "Missed call" in the title and the caller in the text; chat apps do the opposite.
            if (Speech.missedCall(title)) from = Speech.missedCall(text) ? "" : Speech.sender(text);
            msg = "";
        }
        String head = (urgent ? Speech.urgent(v) : "") + (k == CHAT ? Speech.messageHead(v, app, from)
                : k == CALL ? Speech.callHead(v, app, from) : k == MAIL ? Speech.mailHead(v, app, from) : Speech.head(v, app, from));
        return new String[]{head, msg, code ? v : Speech.language(msg, v), urgent || asked ? "1" : ""};
    }

    void add(String[] m) {
        if (waiting.size() >= 10) waiting.remove(0);
        waiting.add(m);
    }

    /** Selected notifications that are still in the shade, i.e. not yet seen. */
    List<StatusBarNotification> unread() {
        List<StatusBarNotification> out = new ArrayList<>();
        try {
            StatusBarNotification[] all = getActiveNotifications();
            if (all != null) for (StatusBarNotification s : all) if (wanted(s)) out.add(s);
        } catch (Exception ignored) {}
        return out;
    }

    /** "Read now": the unread notifications with their text, whatever the hour. A second press stops. */
    void readNow() {
        if (speaking) { silence(); return; }
        if (SpeakService.inCall(this)) return;
        List<StatusBarNotification> left = new ArrayList<>();
        try {
            StatusBarNotification[] all = getActiveNotifications();
            if (all != null) for (StatusBarNotification s : all) if (chosen(s)) left.add(s);
        } catch (Exception ignored) {}
        java.util.Collections.sort(left, (p, q) -> Long.compare(q.getPostTime(), p.getPostTime()));
        wake();
        waiting.clear();
        if (left.isEmpty()) add(new String[]{Speech.nothing(Clock.voice(this)), "", Clock.voice(this), "1"});
        // Newest first, ten at most.
        for (StatusBarNotification s : left.subList(0, Math.min(10, left.size()))) add(message(s, true));
        speaking = true;
        start();
    }

    void silence() {
        waiting.clear();
        if (tts != null) tts.stop();
        release();
    }

    PendingIntent alarm() {
        return PendingIntent.getBroadcast(this, 4, new Intent(this, RepeatReceiver.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    void cancelRepeat() {
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(alarm());
        planned = 0;
    }

    /** Sets the next repeat. A new arrival does not push an already planned repeat further away. */
    void plan(boolean restart) {
        int min = every(this);
        if (min <= 0 || !on(this) || unread().isEmpty()) { cancelRepeat(); return; }
        long now = System.currentTimeMillis();
        if (!restart && planned > now) return;
        planned = now + min * 60000L;
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, planned, alarm());
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, planned, alarm());
        }
    }

    /** Called by the alarm: read again whatever is still unread. */
    void repeat() {
        planned = 0;
        List<StatusBarNotification> left = unread();
        if (left.isEmpty()) return;
        java.util.Collections.sort(left, (p, q) -> Long.compare(p.getPostTime(), q.getPostTime()));
        // Only the five newest, so a busy morning does not turn into a long speech.
        List<String[]> again = new ArrayList<>();
        for (StatusBarNotification s : left.subList(Math.max(0, left.size() - 5), left.size())) {
            String[] m = message(s);
            if (!quiet(!m[3].isEmpty())) again.add(m);
        }
        if (!again.isEmpty()) {
            wake();
            waiting.clear();
            if (left.size() > 1) add(new String[]{Speech.count(Clock.voice(this), left.size()), "", Clock.voice(this), ""});
            for (String[] m : again) add(m);
            start();
        }
        plan(true);
    }

    static String str(CharSequence s) { return s == null ? "" : s.toString().trim(); }

    void start() {
        if (tts != null) { if (ready) drain(); return; }
        tts = new TextToSpeech(this, st -> h.post(() -> {
            if (st != TextToSpeech.SUCCESS || tts == null) { shut(); live = this; watchPower(); return; }
            ready = true;
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) {}
                @Override public void onDone(String id) { finished(id); }
                @Override public void onError(String id) { finished(id); }
            });
            drain();
        }));
    }

    void finished(String id) {
        h.post(() -> { if (id.equals("n" + last)) release(); });
    }

    void drain() {
        if (waiting.isEmpty()) return;
        loud = onSilent(this);
        AudioManager mode = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        for (String[] m : waiting) if (!m[3].isEmpty() && mode != null && mode.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) loud = true;
        speaking = true;
        listenShake();
        AudioAttributes aa = new AudioAttributes.Builder().setUsage(loud ? AudioAttributes.USAGE_ALARM : AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();
        tts.setAudioAttributes(aa);
        tts.setSpeechRate(Clock.rate(this));
        tts.setPitch(Clock.pitch(this));
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && am != null && focus == null) {
            focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK).setAudioAttributes(aa).build();
            am.requestAudioFocus(focus);
        }
        for (String[] m : waiting) {
            say(m[0], Clock.voice(this));
            if (!m[1].isEmpty()) say(m[1], m[2]);
        }
        waiting.clear();
    }

    void say(String s, String lang) {
        int r = tts.setLanguage(Clock.locale(lang));
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) tts.setLanguage(Locale.US);
        Bundle b = new Bundle();
        if (loud) b.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM);
        b.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, Clock.volume(this));
        last = ++seq;
        tts.speak(s, TextToSpeech.QUEUE_ADD, b, "n" + last);
    }

    void release() {
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && am != null && focus != null) am.abandonAudioFocusRequest(focus);
        focus = null;
        speaking = false;
        SensorManager sm = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sm != null) sm.unregisterListener(shake);
    }

    void wake() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm != null) pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "voiceclock:notify").acquire(30000);
    }

    boolean headphones() {
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (am == null) return false;
        for (AudioDeviceInfo d : am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
            int t = d.getType();
            if (t == AudioDeviceInfo.TYPE_WIRED_HEADSET || t == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                    || t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                    || t == 22 /* USB headset */ || t == 26 /* BLE headset */) return true;
        }
        return false;
    }

    // ---- shake the phone to stop the voice ----
    final SensorEventListener shake = new SensorEventListener() {
        long firstJolt;
        @Override public void onSensorChanged(SensorEvent e) {
            float x = e.values[0], y = e.values[1], z = e.values[2];
            if (x * x + y * y + z * z < 26f * 26f) return;
            long now = System.currentTimeMillis(), gap = now - firstJolt;
            if (gap > 150 && gap < 1000) {
                firstJolt = 0;
                silence();
            } else if (gap >= 1000) firstJolt = now;
        }
        @Override public void onAccuracyChanged(Sensor s, int a) {}
    };

    void listenShake() {
        SensorManager sm = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sm == null || !shakeStops(this)) return;
        sm.unregisterListener(shake);
        Sensor a = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (a != null) sm.registerListener(shake, a, SensorManager.SENSOR_DELAY_UI, h);
    }

    // ---- battery warnings ----
    boolean saidLow, saidFull, watching;

    final BroadcastReceiver power = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1), scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            if (level < 0 || scale <= 0) return;
            int pct = level * 100 / scale;
            boolean plugged = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
            if (plugged || pct > 25) saidLow = false;
            if (!plugged) saidFull = false;
            if (!battery(c) || quiet()) return;
            boolean full = plugged && pct >= 100;
            if (full ? saidFull : (saidLow || plugged || pct > 20)) return;
            if (full) saidFull = true; else saidLow = true;
            String v = Clock.voice(c);
            wake();
            add(new String[]{Speech.battery(v, pct, full), "", v, ""});
            start();
        }
    };

    void watchPower() {
        if (watching) return;
        registerReceiver(power, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        watching = true;
    }
}
