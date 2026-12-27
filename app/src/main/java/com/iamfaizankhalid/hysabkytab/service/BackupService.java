package com.iamfaizankhalid.hysabkytab.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

/** Local backup is handled in-app; the legacy cloud upload service is disabled. */
public class BackupService extends Service {
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int startValue, int startId) {
        stopSelf();
        return START_NOT_STICKY;
    }
}
