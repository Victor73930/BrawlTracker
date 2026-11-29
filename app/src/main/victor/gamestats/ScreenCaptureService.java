
package victor.gamestats;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import java.nio.ByteBuffer;

public class ScreenCaptureService extends Service {

    public static final String ACTION_START = "START_CAPTURE";
    public static final String ACTION_STOP = "STOP_CAPTURE";

    private MediaProjection projection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private HandlerThread captureThread;
    private Handler captureHandler;

    private final HealthBarAnalyzer analyzer =
        new HealthBarAnalyzer();

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        if (ACTION_STOP.equals(intent.getAction())) {
            stopCapture();
            return START_NOT_STICKY;
        }

        if (!ACTION_START.equals(intent.getAction())) {
            return START_NOT_STICKY;
        }

        startNotification();

        int resultCode = intent.getIntExtra("resultCode", 0);
        Intent data;

        if (Build.VERSION.SDK_INT >= 33) {
            data = intent.getParcelableExtra("data", Intent.class);
        } else {
            data = intent.getParcelableExtra("data");
        }

        if (data == null) {
            stopCapture();
            return START_NOT_STICKY;
        }

        MediaProjectionManager manager =
            (MediaProjectionManager)
            getSystemService(MEDIA_PROJECTION_SERVICE);

        projection = manager.getMediaProjection(resultCode, data);

        if (projection == null) {
            stopCapture();
            return START_NOT_STICKY;
        }

        projection.registerCallback(
            new MediaProjection.Callback() {
                @Override
                public void onStop() {
                    stopCapture();
                }
            },
            new Handler(getMainLooper())
        );

        startScreenCapture();
        return START_NOT_STICKY;
    }

    private void startNotification() {
        String channelId = "gamestats_capture";

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel =
                new NotificationChannel(
                    channelId,
                    "Game Stats",
                    NotificationManager.IMPORTANCE_LOW
                );

            getSystemService(NotificationManager.class)
                .createNotificationChannel(channel);
        }

        Notification notification =
            new Notification.Builder(this, channelId)
                .setContentTitle("Game Stats")
                .setContentText("Analyse de l'écran active")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .build();

        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(
                10,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            );
        } else {
            startForeground(10, notification);
        }
    }

    private void startScreenCapture() {
        DisplayMetrics metrics = new DisplayMetrics();

        WindowManager wm =
            (WindowManager) getSystemService(WINDOW_SERVICE);

        wm.getDefaultDisplay().getRealMetrics(metrics);

        int width = metrics.widthPixels;
        int height = metrics.heightPixels;
        int density = metrics.densityDpi;

        captureThread = new HandlerThread("GameStatsCapture");
        captureThread.start();
        captureHandler = new Handler(captureThread.getLooper());

        imageReader = ImageReader.newInstance(
            width,
            height,
            PixelFormat.RGBA_8888,
            2
        );

        imageReader.setOnImageAvailableListener(reader -> {
            Image image = null;

            try {
                image = reader.acquireLatestImage();

                if (image != null) {
                    Image.Plane plane = image.getPlanes()[0];

                    ByteBuffer buffer = plane.getBuffer();
                    int pixelStride = plane.getPixelStride();
                    int rowStride = plane.getRowStride();

                    int rowPadding =
                        rowStride - pixelStride * width;

                    int paddedWidth =
                        width + rowPadding / pixelStride;

                    Bitmap paddedBitmap = Bitmap.createBitmap(
                        paddedWidth,
                        height,
                        Bitmap.Config.ARGB_8888
                    );

                    buffer.rewind();
                    paddedBitmap.copyPixelsFromBuffer(buffer);

                    Bitmap bitmap = Bitmap.createBitmap(
                        paddedBitmap, 0, 0, width, height
                    );

                    paddedBitmap.recycle();

                    // Analyse les barres visibles dans l'image.
                    analyzer.analyze(bitmap);

                    bitmap.recycle();
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (image != null) {
                    image.close();
                }
            }
        }, captureHandler);

        virtualDisplay = projection.createVirtualDisplay(
            "GameStatsScreen",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader.getSurface(),
            null,
            captureHandler
        );
    }

    private void stopCapture() {
        if (virtualDisplay != null) {
            virtualDisplay.release();
            virtualDisplay = null;
        }

        if (imageReader != null) {
            imageReader.close();
            imageReader = null;
        }

        if (projection != null) {
            MediaProjection old = projection;
            projection = null;
            old.stop();
        }

        if (captureThread != null) {
            captureThread.quitSafely();
            captureThread = null;
        }

        stopForeground(true);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        if (projection != null || imageReader != null
                || virtualDisplay != null) {
            stopCapture();
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
