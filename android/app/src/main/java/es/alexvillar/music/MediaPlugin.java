package es.alexvillar.music;

import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.util.Base64;

import androidx.core.content.ContextCompat;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Puente entre el reproductor de la app y el del sistema (notificación, bloqueo, auriculares, cápsula de la cámara) */
@CapacitorPlugin(name = "MediaNotif")
public class MediaPlugin extends Plugin {
    @Override
    public void load() { MediaHub.plugin = this; }

    void emit(String action, long pos) {
        JSObject o = new JSObject();
        o.put("action", action);
        if (pos >= 0) o.put("pos", pos);
        notifyListeners("action", o);
    }

    @PluginMethod
    public void update(PluginCall call) {
        Context c = getContext();
        try {
            MediaHub.ensure(c);
            if (!MediaHub.session.isActive()) MediaHub.session.setActive(true);
            if (call.hasOption("title")) MediaHub.title = call.getString("title", "");
            if (call.hasOption("artist")) MediaHub.artist = call.getString("artist", "");
            if (call.hasOption("album")) MediaHub.album = call.getString("album", "");
            if (call.hasOption("art")) {
                String a = call.getString("art", "");
                if (a == null || a.isEmpty()) MediaHub.art = null;
                else { byte[] b = Base64.decode(a, Base64.DEFAULT); MediaHub.art = BitmapFactory.decodeByteArray(b, 0, b.length); }
            }
            if (call.getData().has("playing")) MediaHub.playing = call.getData().optBoolean("playing", MediaHub.playing);
            // getLong de Capacitor no lee los números pequeños (llegan como Integer): se leen con optLong
            if (call.getData().has("pos")) MediaHub.pos = call.getData().optLong("pos", MediaHub.pos);
            if (call.getData().has("dur")) MediaHub.dur = call.getData().optLong("dur", MediaHub.dur);
            if (call.getData().has("repeat")) MediaHub.repeat = call.getData().optString("repeat", MediaHub.repeat);
            MediaHub.apply();
            if (!MediaHub.running) {
                if (MediaHub.playing) ContextCompat.startForegroundService(c, new Intent(c, MediaService.class));
            } else {
                NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) nm.notify(MediaHub.NOTIF_ID, MediaHub.build(c));
            }
            call.resolve();
        } catch (Exception e) {
            call.reject("No se pudo actualizar el reproductor del sistema: " + e.getMessage());
        }
    }

    @PluginMethod
    public void stop(PluginCall call) {
        Context c = getContext();
        c.stopService(new Intent(c, MediaService.class));
        MediaHub.running = false;
        MediaHub.playing = false;
        MediaHub.apply();
        if (MediaHub.session != null) MediaHub.session.setActive(false); // así desaparece también de la cápsula de la cámara
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.cancel(MediaHub.NOTIF_ID);
        call.resolve();
    }
}
