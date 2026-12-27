package com.iamfaizankhalid.hysabkytab.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.iamfaizankhalid.hysabkytab.helper.UpdateManager;

/** Handles the Later and Skip buttons on the update-ready notification. */
public class UpdateActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) {
            return;
        }
        String version = intent.getStringExtra(UpdateManager.EXTRA_VERSION);
        if (version == null) {
            return;
        }
        String action = intent.getAction();
        if (UpdateManager.ACTION_UPDATE_LATER.equals(action)) {
            UpdateManager.postponeUpdate(context, version);
        } else if (UpdateManager.ACTION_UPDATE_SKIP.equals(action)) {
            UpdateManager.skipVersion(context, version);
        }
    }
}
