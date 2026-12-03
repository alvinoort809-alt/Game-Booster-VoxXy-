package com.gamebooster.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

public class AccessService extends AccessibilityService {
    private Panel panel;

    @Override protected void onServiceConnected() {
        if (panel == null) {
            panel = new Panel(this, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    () -> { remove(); if (android.os.Build.VERSION.SDK_INT >= 24) disableSelf(); });
        }
    }

    private void remove() {
        if (panel != null) panel.remove();
        panel = null;
    }

    @Override public boolean onUnbind(Intent intent) { remove(); return false; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }
}
