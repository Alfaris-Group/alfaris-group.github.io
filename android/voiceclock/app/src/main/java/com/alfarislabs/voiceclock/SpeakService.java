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
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.Calendar;

/** Short-lived service: plays a chime, speaks the time, then stops. */
public class SpeakService extends Service {
    static final String CH = "speak";
    TextToSpeech tts;
    final Handler h = new Handler(Looper.getMainLooper());
    PowerManager.WakeLock wl;
    boolean done;

    @Override
    public IBinder onBind(Intent i) { return null; }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        goForeground();
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm != null) {
            wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "voiceclock:speak");
            wl.acquire(30000);
        }
        Calendar now = Calendar.getInstance();
        final int hh = intent != null ? intent.getIntExtra("h", now.get(Calendar.HOUR_OF_DAY)) : now.get(Calendar.HOUR_OF_DAY);
        final int mm = intent != null ? intent.getIntExtra("m", now.get(Calendar.MINUTE)) : now.get(Calendar.MINUTE);
        final boolean loud = Clock.loud(this);
        long delay = 0;
        if (Clock.chime(this)) {
            try {
                final ToneGenerator tg = new ToneGenerator(loud ? AudioManager.STREAM_ALARM : AudioManager.STREAM_MUSIC, 70);
                tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 300);
                h.postDelayed(tg::release, 700);
                delay = 700;
            } catch (Exception ignored) {
            }
        }
        h.postDelayed(() -> speak(hh, mm, loud), delay);
        h.postDelayed(this::finish, 25000);
        return START_NOT_STICKY;
    }

    void speak(int hh, int mm, boolean loud) {
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.SUCCESS) { finish(); return; }
            String v = Clock.voice(this);
            int r = tts.setLanguage(Clock.locale(v));
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                // No voice for this language on the phone: fall back to English so the time is still heard.
                v = "en";
                tts.setLanguage(Clock.locale(v));
            }
            tts.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(loud ? AudioAttributes.USAGE_ALARM : AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            tts.setSpeechRate(0.95f);
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) {}
                @Override public void onDone(String id) { h.post(SpeakService.this::finish); }
                @Override public void onError(String id) { h.post(SpeakService.this::finish); }
            });
            Bundle b = new Bundle();
            if (loud) b.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM);
            tts.speak(Clock.sentence(v, hh, mm), TextToSpeech.QUEUE_FLUSH, b, "t");
        });
    }

    void finish() {
        if (done) return;
        done = true;
        h.removeCallbacksAndMessages(null);
        if (tts != null) { try { tts.shutdown(); } catch (Exception ignored) {} }
        if (wl != null && wl.isHeld()) wl.release();
        stopForeground(true);
        stopSelf();
    }

    void goForeground() {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && nm != null && nm.getNotificationChannel(CH) == null) {
            NotificationChannel ch = new NotificationChannel(CH, "সময় বলা / Annonce de l'heure", NotificationManager.IMPORTANCE_MIN);
            ch.setShowBadge(false);
            ch.setSound(null, null);
            nm.createNotificationChannel(ch);
        }
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder nb = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CH) : new Notification.Builder(this);
        Notification n = nb.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(getString(R.string.app_name))
                .setContentIntent(open)
                .setOngoing(true)
                .build();
        if (Build.VERSION.SDK_INT >= 29) startForeground(7, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        else startForeground(7, n);
    }

    @Override
    public void onDestroy() {
        if (!done) { done = true; if (tts != null) try { tts.shutdown(); } catch (Exception ignored) {} }
        if (wl != null && wl.isHeld()) wl.release();
        super.onDestroy();
    }
}
