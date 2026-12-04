package es.alexvillar.music;

import android.app.Notification;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;

/** Servicio en primer plano mientras hay música: mantiene la app viva con la pantalla apagada y muestra el reproductor del sistema */
public class MediaService extends Service {
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MediaHub.ensure(this);
        Notification n = MediaHub.build(this);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) startForeground(MediaHub.NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
            else startForeground(MediaHub.NOTIF_ID, n);
            MediaHub.running = true;
        } catch (Exception e) {
            MediaHub.running = false;
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        // Al cerrar la app desde recientes se quita el reproductor
        MediaHub.running = false;
        stopForeground(true);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        MediaHub.running = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
