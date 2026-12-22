package es.alexvillar.music;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.core.content.FileProvider;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Actualizaciones de la app desde GitHub Releases:
 * - check: mira la última versión publicada y el enlace de la APK
 * - install: descarga la APK y abre el instalador de Android (solo hay que pulsar «Actualizar»)
 */
@CapacitorPlugin(name = "Updater")
public class UpdaterPlugin extends Plugin {
    private static final String LATEST = "https://api.github.com/repos/avillar25/music/releases/latest";
    private final OkHttpClient http = new OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build();
    private final ExecutorService pool = Executors.newSingleThreadExecutor();

    @PluginMethod
    public void check(PluginCall call) {
        pool.execute(() -> {
            try {
                Request req = new Request.Builder().url(LATEST).header("Accept", "application/vnd.github+json").header("User-Agent", "Music-app").build();
                try (Response r = http.newCall(req).execute()) {
                    if (!r.isSuccessful()) { call.reject("GitHub respondió con el código " + r.code()); return; }
                    JSONObject j = new JSONObject(r.body().string());
                    String url = null;
                    JSONArray as = j.optJSONArray("assets");
                    if (as != null) for (int i = 0; i < as.length(); i++) {
                        JSONObject a = as.getJSONObject(i);
                        if (a.optString("name").endsWith(".apk")) { url = a.optString("browser_download_url"); break; }
                    }
                    JSObject o = new JSObject();
                    o.put("tag", j.optString("tag_name"));
                    o.put("notes", j.optString("body"));
                    if (url != null) o.put("url", url);
                    call.resolve(o);
                }
            } catch (Exception e) {
                call.reject("No se pudo comprobar si hay versión nueva: " + e.getMessage());
            }
        });
    }

    @PluginMethod
    public void install(PluginCall call) {
        final String url = call.getString("url", "");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !getContext().getPackageManager().canRequestPackageInstalls()) {
            // Android pide permitir "Instalar apps desconocidas" para esta app (solo la primera vez)
            Intent i = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getContext().getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
            JSObject o = new JSObject(); o.put("needPermission", true); call.resolve(o);
            return;
        }
        pool.execute(() -> {
            try {
                File dir = new File(getContext().getCacheDir(), "update"); dir.mkdirs();
                File apk = new File(dir, "music.apk");
                Request req = new Request.Builder().url(url).header("User-Agent", "Music-app").build();
                try (Response r = http.newCall(req).execute()) {
                    if (!r.isSuccessful()) { call.reject("No se pudo descargar la actualización (código " + r.code() + ")"); return; }
                    long total = r.body().contentLength(), done = 0; int last = -1;
                    try (InputStream in = r.body().byteStream(); OutputStream out = new FileOutputStream(apk)) {
                        byte[] buf = new byte[65536]; int n;
                        while ((n = in.read(buf)) > 0) {
                            out.write(buf, 0, n); done += n;
                            if (total > 0) { int p = (int) (done * 100 / total); if (p != last) { last = p; JSObject e = new JSObject(); e.put("pct", p); notifyListeners("progress", e); } }
                        }
                    }
                }
                Uri uri = FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".fileprovider", apk);
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setDataAndType(uri, "application/vnd.android.package-archive");
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                getContext().startActivity(i);
                JSObject o = new JSObject(); o.put("started", true); call.resolve(o);
            } catch (Exception e) {
                call.reject("No se pudo instalar la actualización: " + e.getMessage());
            }
        });
    }

    /** Comparte una imagen (PNG en base64) con el menú de compartir de Android: WhatsApp, Instagram, Galería… */
    @PluginMethod
    public void shareImage(PluginCall call) {
        String data = call.getString("data", "");
        String name = call.getString("name", "music.png").replaceAll("[^A-Za-z0-9._-]", "_");
        String text = call.getString("text", "");
        pool.execute(() -> {
            try {
                byte[] bytes = android.util.Base64.decode(data.contains(",") ? data.substring(data.indexOf(',') + 1) : data, android.util.Base64.DEFAULT);
                File dir = new File(getContext().getCacheDir(), "share");
                if (!dir.exists()) dir.mkdirs();
                File f = new File(dir, name);
                try (OutputStream o = new FileOutputStream(f)) { o.write(bytes); }
                Uri uri = FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".fileprovider", f);
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("image/png");
                send.putExtra(Intent.EXTRA_STREAM, uri);
                if (!text.isEmpty()) send.putExtra(Intent.EXTRA_TEXT, text);
                send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                Intent chooser = Intent.createChooser(send, "Compartir");
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                getContext().startActivity(chooser);
                call.resolve();
            } catch (Exception e) {
                call.reject("No se pudo compartir: " + e.getMessage());
            }
        });
    }
}
