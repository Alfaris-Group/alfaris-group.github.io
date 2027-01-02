package com.alfarislabs.voiceclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class RepeatReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        if (NotifyReader.live != null) NotifyReader.live.repeat();
    }
}
