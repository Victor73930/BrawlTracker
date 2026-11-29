
package victor.gamestats;

import android.app.Service;
import android.content.Intent;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.IBinder;

public class ScreenCaptureService extends Service {

    public static final String ACTION_START = "START_CAPTURE";
    public static final String ACTION_STOP = "STOP_CAPTURE";

    private MediaProjection projection;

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

        if (ACTION_START.equals(intent.getAction())) {
            startForeground(10, createNotification());

            int resultCode = intent.getIntExtra("resultCode", 0);
            Intent data = intent.getParcelableExtra("data");

            if (data == null) {
                stopSelf();
                return START_NOT_STICKY;
            }

            MediaProjectionManager manager =
                (MediaProjectionManager)
                getSystemService(MEDIA_PROJECTION_SERVICE);

            projection = manager.getMediaProjection(resultCode, data);

            if (projection == null) {
                stopSelf();
                return START_NOT_STICKY;
            }

            // La capture pourra être ajoutée ici.
        }

        return START_NOT_STICKY;
    }

    private Notification createNotification() {
        String channelId = "gamestats_capture";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                new NotificationChannel(
                    channelId,
                    "Game Stats",
                    NotificationManager.IMPORTANCE_LOW
                );

            NotificationManager notificationManager =
                getSystemService(NotificationManager.class);

            notificationManager.createNotificationChannel(channel);
        }

        return new Notification.Builder(this, channelId)
            .setContentTitle("Game Stats")
            .setContentText("Capture d'écran autorisée")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build();
    }

    private void stopCapture() {
        if (projection != null) {
            projection.stop();
            projection = null;
        }

        stopSelf();
    }

    @Override
    public void onDestroy() {
        stopCapture();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
              }
