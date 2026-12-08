package com.alfarislabs.voiceclock;

import android.annotation.TargetApi;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import java.util.Calendar;

/** Quick Settings button: tap to hear the time. */
@TargetApi(24)
public class TimeTile extends TileService {
    @Override
    public void onStartListening() {
        Tile t = getQsTile();
        if (t != null) { t.setState(Tile.STATE_INACTIVE); t.updateTile(); }
    }

    @Override
    public void onClick() {
        Calendar n = Calendar.getInstance();
        Intent s = new Intent(this, SpeakService.class)
                .putExtra("h", n.get(Calendar.HOUR_OF_DAY)).putExtra("m", n.get(Calendar.MINUTE));
        try {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(s); else startService(s);
        } catch (Exception ignored) {}
    }
}
