package com.castify.shared.utils;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

public class AppService extends Service {
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY; // Don't restart if the app is killed
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        // App task was removed (user swiped it away)
        stopSelf(); // Stop the service
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}