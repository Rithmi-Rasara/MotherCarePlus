package com.nibm.mothercare;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.Nullable;

/**
 * Clears the in-memory active session flag when the user explicitly closes the app from Recents.
 */
public class AppTaskTrackerService extends Service {

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        MyApplication.setSessionActiveInMemory(false);
        stopSelf();
        super.onTaskRemoved(rootIntent);
    }
}
