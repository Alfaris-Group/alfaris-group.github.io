package com.alfarislabs.voiceclock;

import android.annotation.TargetApi;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

/** Quick Settings button: tap to hear the unread notifications, tap again to stop. */
@TargetApi(24)
public class ReadTile extends TileService {
    @Override
    public void onStartListening() {
        Tile t = getQsTile();
        if (t != null) { t.setState(Tile.STATE_INACTIVE); t.updateTile(); }
    }

    @Override
    public void onClick() {
        if (NotifyReader.live != null) NotifyReader.live.readNow();
        else Toast.makeText(this, R.string.need_access, Toast.LENGTH_LONG).show();
    }
}
