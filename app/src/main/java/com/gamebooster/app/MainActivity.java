package com.gamebooster.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private LinearLayout box;
    private TextView info;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 96, 48, 48);
        info = new TextView(this);
        info.setTextSize(18);
        box.addView(info);

        add("1. Izinkan tampil di atas aplikasi lain", () -> open(new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))));
        add("2. Mulai Game Booster", () -> {
            Intent i = new Intent(this, OverlayService.class);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
            if (!Settings.canDrawOverlays(this)) toast("Izin overlay belum aktif, memakai notifikasi");
        });
        add("Cara cadangan: panel lewat Aksesibilitas",
                () -> open(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        add("Boost sekarang", () -> { Stats.clean(this); info.setText(Stats.read(this)); });
        add("Berhenti", () -> stopService(new Intent(this, OverlayService.class)));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        setContentView(scroll);
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        info.setText(Stats.read(this));
    }

    private void add(String label, Runnable r) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(v -> r.run());
        box.addView(b);
    }

    private void open(Intent i) {
        try { startActivity(i); }
        catch (ActivityNotFoundException | SecurityException e) { toast("Menu ini tidak tersedia di HP kamu"); }
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
  }
