
package Victor.Gamestats

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ProgressBar;

public class MainActivity extends Activity {

    private final int BACKGROUND = Color.rgb(20, 20, 30);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showLoadingScreen();

        new Handler().postDelayed(() -> {
            showMainScreen();
        }, 2500);
    }

    private void showLoadingScreen() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(BACKGROUND);

        TextView title = new TextView(this);
        title.setText("GAME STATS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);

        TextView creator = new TextView(this);
        creator.setText("Créé par Victor 🌸🌷😁");
        creator.setTextColor(Color.rgb(255, 170, 210));
        creator.setTextSize(17);
        creator.setGravity(Gravity.CENTER);

        ProgressBar progress = new ProgressBar(this);
        progress.setIndeterminate(true);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(100, 100);
        params.topMargin = 35;

        layout.addView(title);
        layout.addView(creator);
        layout.addView(progress, params);

        setContentView(layout);
    }

    private void showMainScreen() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(BACKGROUND);

        TextView title = new TextView(this);
        title.setText("GAME STATS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Créé par Victor 🤪😁😆");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);

        layout.addView(title);
        layout.addView(subtitle);

        setContentView(layout);
    }
                                               }
