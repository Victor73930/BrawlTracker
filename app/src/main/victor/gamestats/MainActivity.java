
package victor.gamestats;

import android.app.Activity;
import android.app.PictureInPictureParams;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Rational;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {

    private LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        showLoading();

        layout.postDelayed(this::showMenu, 2500);
    }

    private void showLoading() {
        LinearLayout loading = new LinearLayout(this);
        loading.setOrientation(1);
        loading.setGravity(Gravity.CENTER);
        loading.setBackgroundColor(Color.rgb(20,20,30));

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
        layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25,25,25,25);
        layout.setBackgroundColor(Color.rgb(20,20,30));

        TextView title = new TextView(this);
        title.setText("GAME STATS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);

        TextView description = new TextView(this);
        description.setText("Choisis ton mode d'affichage");
        description.setTextColor(Color.LTGRAY);
        description.setTextSize(17);

        Button overlay = new Button(this);
        overlay.setText("OVERLAY");

        Button pip = new Button(this);
        pip.setText("PICTURE-IN-PICTURE");

        layout.addView(title);
        layout.addView(description);
        layout.addView(overlay);
        layout.addView(pip);

        overlay.setOnClickListener(v -> startOverlay());

        pip.setOnClickListener(v -> startPip());

        setContentView(layout);
    }

    private void startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
            return;
        }

        startService(new Intent(this, OverlayService.class));
        finish();
    }

    private void startPip() {
        PictureInPictureParams params =
            new PictureInPictureParams.Builder()
                .setAspectRatio(new Rational(9, 16))
                .build();

        enterPictureInPictureMode(params);
    }
}
