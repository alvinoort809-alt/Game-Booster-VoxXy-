package com.gamebooster.app;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Panel {
    private final WindowManager wm;
    private final LinearLayout root;
    private final WindowManager.LayoutParams lp;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick;

    Panel(final Context c, int type, final Runnable onClose) {
        wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
        root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.argb(210, 15, 15, 25));
        root.setPadding(16, 16, 16, 16);

        final TextView title = new TextView(c);
        title.setText("GB");
        title.setTextColor(Color.GREEN);
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);
        title.setMinWidth(90);

        final LinearLayout body = new LinearLayout(c);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setVisibility(View.GONE);
        final TextView info = new TextView(c);
        info.setTextColor(Color.WHITE);
        Button clean = new Button(c);
        clean.setText("Boost");
        clean.setOnClickListener(v -> { Stats.clean(c); info.setText(Stats.read(c)); });
        Button close = new Button(c);
        close.setText("Tutup");
        close.setOnClickListener(v -> onClose.run());
        body.addView(info);
        body.addView(clean);
        body.addView(close);
        root.addView(title);
        root.addView(body);

        lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.y = 200;

        // Geser tombol GB untuk memindahkan, ketuk untuk buka atau tutup menu.
        title.setOnTouchListener(new View.OnTouchListener() {
            int startX, startY;
            float downX, downY;
            boolean moved;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = lp.x; startY = lp.y;
                    downX = e.getRawX(); downY = e.getRawY();
                    moved = false;
                } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                    if (Math.abs(dx) > 15 || Math.abs(dy) > 15) moved = true;
                    if (moved) {
                        lp.x = startX + (int) dx; lp.y = startY + (int) dy;
                        wm.updateViewLayout(root, lp);
                    }
                } else if (e.getAction() == MotionEvent.ACTION_UP && !moved) {
                    body.setVisibility(body.getVisibility() == View.GONE ? View.VISIBLE : View.GONE);
                }
                return true;
            }
        });

        tick = new Runnable() {
            @Override public void run() {
                info.setText(Stats.read(c));
                handler.postDelayed(this, 2000);
            }
        };
        wm.addView(root, lp);
        handler.post(tick);
    }

    void remove() {
        handler.removeCallbacks(tick);
        if (root.isAttachedToWindow() || root.getParent() != null) wm.removeView(root);
    }
          }
