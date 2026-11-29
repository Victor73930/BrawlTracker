
package victor.gamestats;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {

    private static final int CAPTURE_REQUEST = 100;
    private MediaProjectionManager projectionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        projectionManager = (MediaProjectionManager)
            getSystemService(MEDIA_PROJECTION_SERVICE);

        showLoading();

        new Handler(Looper.getMainLooper())
            .postDelayed(this::showMenu, 2500);
    }

    private void showLoading() {
        LinearLayout loading = new LinearLayout(this);
        loading.setOrientation(1);
        loading.setGravity(Gravity.CENTER);
        loading.setBackgroundColor(Color.rgb(20, 20, 30));

        TextView title = new TextView(this);
        title.setText("GAME STATS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);

        TextView creator = new TextView(this);
        creator.setText("Créé par Victor 🌸🌷😁");
        creator.setTextColor(Color.WHITE);
        creator.setTextSize(17);

        loading.addView(title);
        loading.addView(creator);

        setContentView(loading);
    }

    private void showMenu() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25, 25, 25, 25);
        layout.setBackgroundColor(Color.rgb(20, 20, 30));

        TextView title = new TextView(this);
        title.setText("GAME STATS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);

        Button overlay = new Button(this);
        overlay.setText("OVERLAY");

        Button pip = new Button(this);
        pip.setText("PICTURE-IN-PICTURE");

        Button detect = new Button(this);
        detect.setText("ACTIVER LA CAPTURE");

        layout.addView(title);
        layout.addView(overlay);
        layout.addView(pip);
        layout.addView(detect);

        overlay.setOnClickListener(v -> {
            Intent intent = new Intent(this, OverlayService.class);
            startService(intent);
        });

        pip.setOnClickListener(v -> {
            enterPictureInPictureMode();
        });

        detect.setOnClickListener(v -> {
            Intent captureIntent =
                projectionManager.createScreenCaptureIntent();

            startActivityForResult(captureIntent, CAPTURE_REQUEST);
        });

        setContentView(layout);
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CAPTURE_REQUEST && resultCode == RESULT_OK
                && data != null) {

            Intent service = new Intent(
                this, ScreenCaptureService.class);

            service.setAction(ScreenCaptureService.ACTION_START);
            service.putExtra("resultCode", resultCode);
            service.putExtra("data", data);

            if (android.os.Build.VERSION.SDK_INT >= 26) {
                startForegroundService(service);
            } else {
                startService(service);
            }
        }
    }
}
