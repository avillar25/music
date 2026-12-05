package es.alexvillar.music;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Build;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;

import androidx.core.app.NotificationCompat;

/** Estado compartido del reproductor del sistema: notificación, pantalla de bloqueo, auriculares y la cápsula de la cámara (ColorOS) */
final class MediaHub {
    static final String CHANNEL = "playback";
    static final int NOTIF_ID = 7;
    static final String A_PLAY = "es.alexvillar.music.PLAY", A_PAUSE = "es.alexvillar.music.PAUSE",
            A_NEXT = "es.alexvillar.music.NEXT", A_PREV = "es.alexvillar.music.PREV",
            A_REPEAT = "es.alexvillar.music.REPEAT", A_CLOSE = "es.alexvillar.music.CLOSE";

    static MediaSessionCompat session;
    static MediaPlugin plugin;
    static volatile boolean running = false;
    static String title = "", artist = "", album = "";
    static Bitmap art;
    static boolean playing = false;
    static long pos = 0, dur = 0;
    static String repeat = "off"; // off | all | one

    private MediaHub() {}

    static synchronized void ensure(Context c) {
        if (session != null) return;
        session = new MediaSessionCompat(c.getApplicationContext(), "Music");
        session.setCallback(new MediaSessionCompat.Callback() {
            @Override public void onPlay() { emit("play", -1); }
            @Override public void onPause() { emit("pause", -1); }
            @Override public void onSkipToNext() { emit("next", -1); }
            @Override public void onSkipToPrevious() { emit("prev", -1); }
            @Override public void onSeekTo(long p) { emit("seek", p); }
            @Override public void onStop() { emit("close", -1); }
            @Override public void onSetRepeatMode(int mode) { emit("repeat", -1); }
            @Override public void onCustomAction(String action, android.os.Bundle extras) {
                if ("repeat".equals(action)) emit("repeat", -1);
                else if ("close".equals(action)) emit("close", -1);
            }
        });
        session.setActive(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Reproducción", NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            ch.setDescription("Canción que está sonando y sus controles");
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    static void emit(String action, long p) {
        MediaPlugin pl = plugin;
        if (pl != null) pl.emit(action, p);
    }

    static void apply() {
        if (session == null) return;
        MediaMetadataCompat.Builder m = new MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title)
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, artist)
                .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, album)
                .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, dur);
        if (art != null) m.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, art);
        session.setMetadata(m.build());
        session.setPlaybackState(new PlaybackStateCompat.Builder()
                .setActions(PlaybackStateCompat.ACTION_PLAY | PlaybackStateCompat.ACTION_PAUSE | PlaybackStateCompat.ACTION_PLAY_PAUSE
                        | PlaybackStateCompat.ACTION_SKIP_TO_NEXT | PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS | PlaybackStateCompat.ACTION_SEEK_TO)
                .setState(playing ? PlaybackStateCompat.STATE_PLAYING : PlaybackStateCompat.STATE_PAUSED, pos, playing ? 1f : 0f)
                // Botones propios: repetir (cambia off → álbum → canción) y cerrar
                .addCustomAction(new PlaybackStateCompat.CustomAction.Builder("repeat", repeatLabel(), repeatIcon()).build())
                .addCustomAction(new PlaybackStateCompat.CustomAction.Builder("close", "Cerrar", R.drawable.ic_act_close).build())
                .build());
        session.setRepeatMode("one".equals(repeat) ? PlaybackStateCompat.REPEAT_MODE_ONE : "all".equals(repeat) ? PlaybackStateCompat.REPEAT_MODE_ALL : PlaybackStateCompat.REPEAT_MODE_NONE);
    }

    static int repeatIcon() { return "one".equals(repeat) ? R.drawable.ic_act_repeat_one : "all".equals(repeat) ? R.drawable.ic_act_repeat : R.drawable.ic_act_repeat_off; }
    static String repeatLabel() { return "one".equals(repeat) ? "Repetir canción" : "all".equals(repeat) ? "Repetir lista" : "Sin repetir"; }

    private static PendingIntent action(Context c, String a, int req) {
        Intent i = new Intent(c, MediaActionReceiver.class).setAction(a);
        return PendingIntent.getBroadcast(c, req, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static Notification build(Context c) {
        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent content = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_music)
                .setContentTitle(title)
                .setContentText(artist)
                .setSubText(album)
                .setLargeIcon(art)
                .setContentIntent(content)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setOngoing(playing)
                .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .addAction(android.R.drawable.ic_media_previous, "Anterior", action(c, A_PREV, 1))
                .addAction(playing ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play, playing ? "Pausa" : "Reproducir", action(c, playing ? A_PAUSE : A_PLAY, 2))
                .addAction(android.R.drawable.ic_media_next, "Siguiente", action(c, A_NEXT, 3))
                .addAction(repeatIcon(), repeatLabel(), action(c, A_REPEAT, 4))
                .addAction(R.drawable.ic_act_close, "Cerrar", action(c, A_CLOSE, 5))
                .setDeleteIntent(action(c, A_CLOSE, 6))
                .setStyle(new androidx.media.app.NotificationCompat.MediaStyle()
                        .setMediaSession(session.getSessionToken())
                        .setShowActionsInCompactView(0, 1, 2));
        return b.build();
    }
}
