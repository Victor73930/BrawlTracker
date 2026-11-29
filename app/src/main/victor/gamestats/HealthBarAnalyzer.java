
package victor.gamestats;

import android.graphics.Bitmap;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.List;

public class HealthBarAnalyzer {

    public static class HealthBar {
        public final int x;
        public final int y;
        public final int width;
        public final int height;
        public final float fillRatio;

        public HealthBar(int x, int y, int width,
                         int height, float fillRatio) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.fillRatio = fillRatio;
        }
    }

    public List<HealthBar> analyze(Bitmap bitmap) {
        List<HealthBar> bars = new ArrayList<>();

        if (bitmap == null) return bars;

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        for (int y = 0; y < height; y += 3) {
            int start = -1;
            int end = -1;

            for (int x = 0; x < width; x += 2) {
                int pixel = bitmap.getPixel(x, y);

                if (isHealthColor(pixel)) {
                    if (start == -1) start = x;
                    end = x;
                } else if (start != -1) {
                    int barWidth = end - start;

                    if (barWidth >= 25) {
                        bars.add(new HealthBar(
                            start, y, barWidth, 3, 1.0f
                        ));
                    }

                    start = -1;
                }
            }
        }

        return bars;
    }

    private boolean isHealthColor(int pixel) {
        float[] hsv = new float[3];
        Color.colorToHSV(pixel, hsv);

        float hue = hsv[0];
        float saturation = hsv[1];
        float value = hsv[2];

        boolean red = (hue < 15 || hue > 345);
        boolean green = (hue > 75 && hue < 165);

        return saturation > 0.45f
            && value > 0.35f
            && (red || green);
    }
          }
