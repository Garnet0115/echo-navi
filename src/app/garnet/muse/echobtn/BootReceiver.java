package app.garnet.muse.echobtn;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (Settings.canDrawOverlays(c)) {
            c.startService(new Intent(c, BtnService.class));
        }
    }
}
