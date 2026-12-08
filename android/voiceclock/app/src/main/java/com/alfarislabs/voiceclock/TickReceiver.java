package com.alfarislabs.voiceclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

public class TickReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        if (!Clock.on(c)) return;
        Clock.schedule(c);
        Calendar now = Calendar.getInstance();
        // The alarm can arrive a few seconds early or late; round to the nearest minute.
        if (now.get(Calendar.SECOND) >= 30) now.add(Calendar.MINUTE, 1);
        int m = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        if (!Clock.active(c, m) || !Clock.dayOk(c, now) || Clock.muted(c)) return;
        Intent s = new Intent(c, SpeakService.class)
                .putExtra("h", now.get(Calendar.HOUR_OF_DAY))
                .putExtra("m", now.get(Calendar.MINUTE));
        try {
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(s);
            else c.startService(s);
        } catch (Exception ignored) {
        }
    }
}
