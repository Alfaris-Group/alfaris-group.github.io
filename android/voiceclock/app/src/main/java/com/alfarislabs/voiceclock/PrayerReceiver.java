package com.alfarislabs.voiceclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class PrayerReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        if (!Prayer.on(c)) return;
        long due = intent.getLongExtra("t", 0), end = intent.getLongExtra("end", 0);
        int kind = intent.getIntExtra("kind", 1), p = intent.getIntExtra("p", 0), arg = intent.getIntExtra("arg", 0);
        Prayer.schedule(c); // line up the next alert first
        long now = System.currentTimeMillis();
        if (due == 0 || end == 0) return;
        // Phone was off or asleep for long: the moment has gone, and a finished waqt is never announced.
        if (now - due > 5 * 60000L || now >= end) return;
        if (!Prayer.enabled(c, p)) return;
        int m = kind == 0 ? arg : Math.max(1, Math.round((end - now) / 60000f));
        String text = Prayer.say(Clock.voice(c), kind, p, m);
        Intent s = new Intent(c, SpeakService.class).putExtra("pray", text);
        try {
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(s);
            else c.startService(s);
        } catch (Exception ignored) {
        }
    }
}
