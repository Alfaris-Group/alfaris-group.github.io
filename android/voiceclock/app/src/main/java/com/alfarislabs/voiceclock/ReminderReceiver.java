package com.alfarislabs.voiceclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        int id = intent.getIntExtra("id", 0);
        boolean pre = intent.getBooleanExtra("pre", false);
        Reminders.R r = Reminders.find(c, id);
        if (r == null) return;
        Intent s = new Intent(c, SpeakService.class)
                .putExtra("remId", id).putExtra("pre", pre)
                .putExtra("alarm", r.alarm && !pre);
        try {
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(s); else c.startService(s);
        } catch (Exception ignored) {}
        if (!pre && r.rep > 0) {
            Reminders.rollForward(c);
            Reminders.R n = Reminders.find(c, id);
            if (n != null) Reminders.schedule(c, n);
        }
    }
}
