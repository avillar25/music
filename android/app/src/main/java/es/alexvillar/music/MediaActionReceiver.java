package es.alexvillar.music;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Botones de la notificación del reproductor */
public class MediaActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String a = intent.getAction();
        if (MediaHub.A_PLAY.equals(a)) MediaHub.emit("play", -1);
        else if (MediaHub.A_PAUSE.equals(a)) MediaHub.emit("pause", -1);
        else if (MediaHub.A_NEXT.equals(a)) MediaHub.emit("next", -1);
        else if (MediaHub.A_PREV.equals(a)) MediaHub.emit("prev", -1);
        else if (MediaHub.A_REPEAT.equals(a)) MediaHub.emit("repeat", -1);
        else if (MediaHub.A_CLOSE.equals(a)) MediaHub.emit("close", -1);
    }
}
