
package victor.gamestats;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {

    private WindowManager manager;
    private LinearLayout panel;
    private WindowManager.LayoutParams params;

    @Override
    public void onCreate() {
        super.onCreate();

        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }

        manager = (WindowManager) getSystemService(WINDOW_SERVICE);

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(18, 18, 18, 18);
        panel.setBackgroundColor(Color.rgb(30, 30, 45));

        TextView title = new TextView(this);
        title.setText("GAME STATS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);
        panel.addView(title);

        addStat("🎯 Éliminations : 0");
        addStat("☠️ Morts : 0");
        addStat("💥 Dégâts : 0");
        addStat("♥️ Soins : 0");
        addStat("📊 K/D : 0.00");

        TextView close = new TextView(this);
        close.setText("FERMER ✖");
        close.setTextColor(Color.WHITE);
        close.setTextSize(15);
        close.setGravity(Gravity.CENTER);
        close.setPadding(8, 15, 8, 8);
        close.setOnClickListener(v -> stopSelf());
        panel.addView(close);

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.END;
        params.x = 15;
        params.y = 150;

        panel.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX -
                            (int)(event.getRawX() - initialTouchX);
                        params.y = initialY +
                            (int)(event.getRawY() - initialTouchY);
                        manager.updateViewLayout(panel, params);
                        return true;
                }
                return false;
            }
        });

        manager.addView(panel, params);
    }

    private void addStat(String text) {
        TextView item = new TextView(this);
        item.setText(text);
        item.setTextColor(Color.WHITE);
        item.setTextSize(16);
        item.setPadding(5, 8, 5, 8);
        panel.addView(item);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (panel != null && panel.isAttachedToWindow()) {
            manager.removeView(panel);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
