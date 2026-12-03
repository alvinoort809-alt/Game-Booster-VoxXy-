package com.gamebooster.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.view.WindowManager;

public class OverlayService extends Service {
    private Panel panel;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            getSystemService(NotificationManager.class).notify(1, build());
            handler.postDelayed(this, 5000);
        }
    };

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        if ("stop".equals(action)) { stopSelf(); return START_NOT_STICKY; }
        if ("boost".equals(action)) Stats.clean(this);
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager.class).createNotificationChannel(
                    new NotificationChannel("gb", "Game Booster", NotificationManager.IMPORTANCE_LOW));
        }
        startForeground(1, build());
        handler.removeCallbacks(tick);
        handler.post(tick);
        if (panel == null && Settings.canDrawOverlays(this)) {
            int type = Build.VERSION.SDK_INT >= 26
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;
            panel = new Panel(this, type, this::stopSelf);
        }
        return START_STICKY;
    }

    // Notifikasi ini jadi cadangan di HP yang tidak mendukung panel melayang.
    private Notification build() {
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "gb") : new Notification.Builder(this);
        String s = Stats.read(this);
        return b.setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("Game Booster aktif")
                .setContentText(s.replace('\n', ' '))
                .setStyle(new Notification.BigTextStyle().bigText(s))
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "Boost", action("boost", 1)).build())
                .addAction(new Notification.Action.Builder(null, "Berhenti", action("stop", 2)).build())
                .build();
    }

    private PendingIntent action(String name, int code) {
        return PendingIntent.getService(this, code,
                new Intent(this, OverlayService.class).setAction(name), PendingIntent.FLAG_IMMUTABLE);
    }

    @Override public void onDestroy() {
        handler.removeCallbacks(tick);
        if (panel != null) panel.remove();
        panel = null;
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
    }
