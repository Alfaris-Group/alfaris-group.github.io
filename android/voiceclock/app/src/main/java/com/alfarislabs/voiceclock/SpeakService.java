package com.alfarislabs.voiceclock;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.Calendar;

/** Short-lived service: chime or alarm tone, speak, then stop. */
public class SpeakService extends Service {
    static final String CH = "speak", CH_REM = "remind", STOP = "com.alfarislabs.voiceclock.STOP";
    TextToSpeech tts;
    final Handler h = new Handler(Looper.getMainLooper());
    PowerManager.WakeLock wl;
    Ringtone ring;
    boolean done, busy;

    @Override public IBinder onBind(Intent i) { return null; }

    static boolean inCall(Context c) {
        AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        if (am == null) return false;
        int m = am.getMode();
        return m == AudioManager.MODE_IN_CALL || m == AudioManager.MODE_IN_COMMUNICATION || m == AudioManager.MODE_RINGTONE;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && STOP.equals(intent.getAction())) {
            goForeground(null, false);
            finish();
            return START_NOT_STICKY;
        }
        if (busy) { // already speaking: ignore overlapping request but keep foreground contract
            goForeground(null, false);
            return START_NOT_STICKY;
        }
        busy = true;
        final boolean loud = Clock.loud(this);
        String v = Clock.voice(this);
        String text;
        boolean alarm = false;
        Reminders.R rem = null;
        int remId = intent != null ? intent.getIntExtra("remId", 0) : 0;
        if (remId != 0) {
            rem = Reminders.find(this, remId);
            boolean pre = intent.getBooleanExtra("pre", false);
            alarm = intent.getBooleanExtra("alarm", false);
            text = rem != null ? Reminders.say(v, rem, pre) : "";
            goForeground(rem != null ? (pre ? "⏳ " : "🔔 ") + rem.title : null, alarm);
            if (rem != null && !pre && rem.rep == 0) Reminders.remove(this, remId);
        } else if (intent != null && intent.getStringExtra("pray") != null) {
            goForeground(null, false);
            if (inCall(this)) { finish(); return START_NOT_STICKY; }
            text = intent.getStringExtra("pray");
        } else {
            goForeground(null, false);
            if (inCall(this)) { finish(); return START_NOT_STICKY; }
            Calendar now = Calendar.getInstance();
            int hh = intent != null ? intent.getIntExtra("h", now.get(Calendar.HOUR_OF_DAY)) : now.get(Calendar.HOUR_OF_DAY);
            int mm = intent != null ? intent.getIntExtra("m", now.get(Calendar.MINUTE)) : now.get(Calendar.MINUTE);
            text = Clock.sentence(v, hh, mm);
            if (Clock.sayDate(this) && mm == 0) text += Clock.date(v, now);
        }
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm != null) { wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "voiceclock:speak"); wl.acquire(alarm ? 90000 : 30000); }
        if (text.isEmpty()) { finish(); return START_NOT_STICKY; }

        long delay = 0;
        final String say = text;
        if (alarm) {
            try {
                String tn = Clock.tone(this);
                Uri u = tn.isEmpty() ? RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) : Uri.parse(tn);
                if (u == null) u = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                ring = RingtoneManager.getRingtone(this, u);
                if (ring != null) {
                    ring.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
                    ring.play();
                    delay = 12000;
                    h.postDelayed(() -> { if (ring != null) ring.stop(); }, delay);
                }
            } catch (Exception ignored) {}
            final boolean ld = true;
            h.postDelayed(() -> speak(say + " " + say, ld), delay + 400);
            h.postDelayed(this::finish, 80000);
        } else {
            if (Clock.chime(this) || remId != 0) {
                try {
                    final ToneGenerator tg = new ToneGenerator(loud ? AudioManager.STREAM_ALARM : AudioManager.STREAM_MUSIC, 70);
                    tg.startTone(remId != 0 ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_BEEP2, 400);
                    h.postDelayed(tg::release, 800);
                    delay = 800;
                } catch (Exception ignored) {}
            }
            h.postDelayed(() -> speak(remId != 0 ? say + " " + say : say, loud || remId != 0), delay);
            h.postDelayed(this::finish, 30000);
        }
        return START_NOT_STICKY;
    }

    void speak(final String text, final boolean loud) {
        if (done) return;
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.SUCCESS || done) { finish(); return; }
            String v = Clock.voice(this);
            String say = text;
            int r = tts.setLanguage(Clock.locale(v));
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) tts.setLanguage(Locale_US());
            tts.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(loud ? AudioAttributes.USAGE_ALARM : AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            tts.setSpeechRate(Clock.rate(this));
            tts.setPitch(Clock.pitch(this));
            String vn = Clock.voiceName(this);
            if (!vn.isEmpty() && r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED) {
                try {
                    for (android.speech.tts.Voice vo : tts.getVoices()) if (vn.equals(vo.getName())) { tts.setVoice(vo); break; }
                } catch (Exception ignored) {}
            }
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) {}
                @Override public void onDone(String id) { h.post(SpeakService.this::finish); }
                @Override public void onError(String id) { h.post(SpeakService.this::finish); }
            });
            Bundle b = new Bundle();
            if (loud) b.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM);
            b.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, Clock.volume(this));
            tts.speak(say, TextToSpeech.QUEUE_FLUSH, b, "t");
        });
    }

    static java.util.Locale Locale_US() { return java.util.Locale.US; }

    void finish() {
        if (done) return;
        done = true;
        h.removeCallbacksAndMessages(null);
        if (ring != null) { try { ring.stop(); } catch (Exception ignored) {} }
        if (tts != null) { try { tts.stop(); tts.shutdown(); } catch (Exception ignored) {} }
        if (wl != null && wl.isHeld()) wl.release();
        if (Build.VERSION.SDK_INT >= 24) stopForeground(STOP_FOREGROUND_DETACH); else stopForeground(false);
        stopSelf();
    }

    void channels(NotificationManager nm) {
        if (Build.VERSION.SDK_INT < 26 || nm == null) return;
        if (nm.getNotificationChannel(CH) == null) {
            NotificationChannel ch = new NotificationChannel(CH, "সময় বলা / Annonce de l'heure", NotificationManager.IMPORTANCE_MIN);
            ch.setShowBadge(false); ch.setSound(null, null);
            nm.createNotificationChannel(ch);
        }
        if (nm.getNotificationChannel(CH_REM) == null) {
            NotificationChannel ch = new NotificationChannel(CH_REM, "রিমাইন্ডার / Rappels", NotificationManager.IMPORTANCE_HIGH);
            ch.setSound(null, null);
            nm.createNotificationChannel(ch);
        }
    }

    /** title == null: quiet clock notice that disappears; otherwise a reminder notice that stays. */
    void goForeground(String title, boolean alarm) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        channels(nm);
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        String ch = title == null ? CH : CH_REM;
        Notification.Builder nb = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, ch) : new Notification.Builder(this);
        nb.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title == null ? getString(R.string.app_name) : title)
                .setContentIntent(open)
                .setAutoCancel(true);
        if (title != null) {
            nb.setContentText(getString(R.string.app_name));
            PendingIntent stop = PendingIntent.getService(this, 9, new Intent(this, SpeakService.class).setAction(STOP), PendingIntent.FLAG_IMMUTABLE);
            nb.addAction(new Notification.Action.Builder(null, "■  বন্ধ / Stop", stop).build());
            if (Build.VERSION.SDK_INT < 26) nb.setPriority(Notification.PRIORITY_HIGH);
        }
        Notification n = nb.build();
        int id = title == null ? 7 : (int) (System.currentTimeMillis() % 100000) + 100;
        if (Build.VERSION.SDK_INT >= 29) startForeground(id, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        else startForeground(id, n);
    }

    @Override
    public void onDestroy() {
        if (!done) {
            done = true;
            if (ring != null) try { ring.stop(); } catch (Exception ignored) {}
            if (tts != null) try { tts.shutdown(); } catch (Exception ignored) {}
        }
        if (wl != null && wl.isHeld()) wl.release();
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.cancel(7);
        super.onDestroy();
    }
}
