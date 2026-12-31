package app.garnet.muse.echobtn;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class BtnService extends Service {
    private WindowManager wm;
    private View bar;
    private View drawer;
    private WindowManager.LayoutParams lp;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;

    static final String NOVA = "com.teslacoilsw.launcher";
    static final String STOCK = "com.amazon.paladin";
    static final String NEWPIPE = "org.schabi.newpipe";

    private final Runnable fade = new Runnable() {
        @Override public void run() {
            if (bar != null) {
                bar.animate().alpha(prefs.getInt("idleAlpha", 35) / 100f)
                        .setDuration(600).start();
            }
        }
    };

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(1, buildNotification());
        if (bar == null && Settings.canDrawOverlays(this)) showBar();
        return START_STICKY;
    }

    private Notification buildNotification() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null && nm.getNotificationChannel("btn") == null) {
            nm.createNotificationChannel(new NotificationChannel(
                    "btn", "Echo Navi", NotificationManager.IMPORTANCE_MIN));
        }
        return new Notification.Builder(this, "btn")
                .setContentTitle("Echo Navi")
                .setContentText("○タップでホーム、○長押しでNova/標準切替")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build();
    }

    private void wake() {
        if (bar != null) bar.animate().alpha(1f).setDuration(150).start();
        handler.removeCallbacks(fade);
        handler.postDelayed(fade, prefs.getInt("idleSec", 8) * 1000L);
    }

    private void showBar() {
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        prefs = getSharedPreferences("btn", MODE_PRIVATE);
        int pct = prefs.getInt("sizePct", 100);
        final int W = 520 * pct / 100, H = 110 * pct / 100;

        bar = new View(this) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas c) {
                float w = getWidth(), h = getHeight();
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.argb(205, 20, 20, 28));
                c.drawRoundRect(new RectF(2, 2, w - 2, h - 2), h / 2f, h / 2f, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(h * 0.045f);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStrokeJoin(Paint.Join.ROUND);
                float cy = h / 2f;
                float r = h * 0.26f;
                p.setColor(Color.WHITE);
                float tx = w * 0.20f;
                Path tri = new Path();
                tri.moveTo(tx - r * 0.75f, cy);
                tri.lineTo(tx + r * 0.65f, cy - r);
                tri.lineTo(tx + r * 0.65f, cy + r);
                tri.close();
                c.drawPath(tri, p);
                p.setColor(Color.rgb(255, 183, 197));
                c.drawCircle(w * 0.50f, cy, r, p);
                p.setColor(Color.WHITE);
                float sx = w * 0.80f;
                c.drawRect(sx - r * 0.85f, cy - r * 0.85f, sx + r * 0.85f, cy + r * 0.85f, p);
            }
        };

        Point screen = new Point();
        wm.getDefaultDisplay().getRealSize(screen);
        lp = new WindowManager.LayoutParams(
                W, H,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = prefs.getInt("barX", (screen.x - W) / 2);
        lp.y = prefs.getInt("barY", screen.y - H - 24);

        bar.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY;
            int startX, startY;
            boolean moved, longFired;
            int zone;
            final Runnable longPress = new Runnable() {
                @Override public void run() {
                    longFired = true;
                    if (zone == 1) toggleLauncher();
                }
            };

            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        wake();
                        downX = e.getRawX(); downY = e.getRawY();
                        startX = lp.x; startY = lp.y;
                        moved = false; longFired = false;
                        float rel = e.getX() / v.getWidth();
                        zone = rel < 0.36f ? 0 : (rel < 0.64f ? 1 : 2);
                        handler.postDelayed(longPress, 500);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (e.getRawX() - downX);
                        int dy = (int) (e.getRawY() - downY);
                        if (Math.abs(dx) > 22 || Math.abs(dy) > 22) {
                            moved = true;
                            handler.removeCallbacks(longPress);
                            lp.x = startX + dx;
                            lp.y = startY + dy;
                            wm.updateViewLayout(bar, lp);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        handler.removeCallbacks(longPress);
                        wake();
                        if (moved) {
                            prefs.edit().putInt("barX", lp.x).putInt("barY", lp.y).apply();
                        } else if (!longFired) {
                            if (zone == 0) NavAccessibilityService.back();
                            else if (zone == 1) goHome();
                            else squareAction();
                        }
                        return true;
                }
                return false;
            }
        });

        wm.addView(bar, lp);
        wake();
    }

    private void squareAction() {
        int action = prefs.getInt("squareAction", 0);
        if (action == 1) {
            Intent launch = getPackageManager().getLaunchIntentForPackage(NEWPIPE);
            if (launch != null) {
                launch.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launch);
            } else {
                Toast.makeText(this, "NewPipeが見つかりません", Toast.LENGTH_SHORT).show();
            }
        } else if (action == 2) {
            if (!NavAccessibilityService.recents()) {
                Toast.makeText(this, "履歴が開けません", Toast.LENGTH_SHORT).show();
            }
        } else {
            toggleDrawer();
        }
    }

    private void toggleDrawer() {
        if (drawer != null) {
            wm.removeView(drawer);
            drawer = null;
            return;
        }
        PackageManager pm = getPackageManager();
        Intent main = new Intent(Intent.ACTION_MAIN);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = new ArrayList<>(pm.queryIntentActivities(main, 0));
        Collections.sort(apps, new Comparator<ResolveInfo>() {
            public int compare(ResolveInfo a, ResolveInfo b) {
                return a.loadLabel(pm).toString()
                        .compareToIgnoreCase(b.loadLabel(pm).toString());
            }
        });

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(5);
        grid.setPadding(36, 36, 36, 36);
        for (final ResolveInfo info : apps) {
            final String pkg = info.activityInfo.packageName;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(14, 14, 14, 14);
            ImageView icon = new ImageView(this);
            Drawable d = info.loadIcon(pm);
            icon.setImageDrawable(d);
            cell.addView(icon, new LinearLayout.LayoutParams(96, 96));
            TextView name = new TextView(this);
            name.setText(info.loadLabel(pm));
            name.setTextColor(Color.WHITE);
            name.setTextSize(13);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            cell.addView(name, new LinearLayout.LayoutParams(190,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            cell.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    toggleDrawer();
                    Intent launch = pm.getLaunchIntentForPackage(pkg);
                    if (launch != null) {
                        launch.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(launch);
                    }
                }
            });
            grid.addView(cell);
        }

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.argb(238, 18, 18, 26));
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(40, 18, 24, 6);
        TextView title = new TextView(this);
        title.setText("アプリ");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        header.addView(title, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = new TextView(this);
        close.setText("\u2715");
        close.setTextColor(Color.rgb(255, 183, 197));
        close.setTextSize(30);
        close.setPadding(28, 4, 28, 4);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleDrawer(); }
        });
        header.addView(close);
        panel.addView(header);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(grid);
        panel.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        drawer = panel;

        Point screen = new Point();
        wm.getDefaultDisplay().getRealSize(screen);
        WindowManager.LayoutParams dlp = new WindowManager.LayoutParams(
                screen.x * 3 / 4, screen.y * 3 / 4,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        dlp.gravity = Gravity.CENTER;
        wm.addView(drawer, dlp);
    }

    private void goHome() {
        if (drawer != null) toggleDrawer();
        Intent home = new Intent(Intent.ACTION_MAIN);
        home.addCategory(Intent.CATEGORY_HOME);
        home.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(home);
    }

    private void toggleLauncher() {
        boolean toNova = !prefs.getBoolean("novaMode", false);
        String target = toNova ? NOVA : STOCK;
        if (launchHomeOf(target)) {
            prefs.edit().putBoolean("novaMode", toNova).apply();
            Toast.makeText(this, toNova ? "Nova Launcher" : "標準ホーム",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                    toNova ? "Novaが見つかりません" : "標準ホームが見つかりません（無効化中？）",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private boolean launchHomeOf(String pkg) {
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_HOME);
        i.setPackage(pkg);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(i);
            return true;
        } catch (Exception ex) {
            Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch != null) {
                launch.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try { startActivity(launch); return true; }
                catch (Exception ignored) { return false; }
            }
            return false;
        }
    }

    @Override public void onDestroy() {
        handler.removeCallbacks(fade);
        if (drawer != null && wm != null) wm.removeView(drawer);
        if (bar != null && wm != null) wm.removeView(bar);
        drawer = null;
        bar = null;
        super.onDestroy();
    }
}
