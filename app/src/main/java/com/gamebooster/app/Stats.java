package com.gamebooster.app;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ResolveInfo;
import android.os.BatteryManager;

final class Stats {
    static String read(Context c) {
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(m);
        Intent b = c.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = b == null ? 0 : b.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
        int temp = b == null ? 0 : b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
        return "RAM kosong: " + (m.availMem / 1048576) + " MB\nBaterai: " + level
                + "%  Suhu: " + (temp / 10f) + " C";
    }

    // Android 14 ke atas membatasi fitur ini, hasilnya bisa tidak berubah.
    static void clean(Context c) {
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo r : c.getPackageManager().queryIntentActivities(i, 0)) {
            String p = r.activityInfo.packageName;
            if (!p.equals(c.getPackageName())) am.killBackgroundProcesses(p);
        }
    }
             }
