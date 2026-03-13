package com.example.distributed_android_filesystem.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

import com.example.distributed_android_filesystem.R;
import com.example.distributed_android_filesystem.discovery.DiscoveryManager;

public class DiscoveryService extends Service {
    private DiscoveryManager discoveryManager;

    @Override
    public void onCreate() {
        super.onCreate();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "dafs_channel",
                    "DAFS Discovery",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager =
                    getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }

        discoveryManager = new DiscoveryManager(this);
        startForegroundService();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        discoveryManager.start();

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        discoveryManager.stop();

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void startForegroundService() {
        Notification notification = new NotificationCompat.Builder(this, "dafs_channel")
                .setContentTitle("DAFS running")
                .setContentText("Discovering devices on LAN")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .build();

        startForeground(1, notification);
    }
}
