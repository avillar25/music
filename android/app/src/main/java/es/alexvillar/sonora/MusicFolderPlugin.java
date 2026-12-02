package es.alexvillar.sonora;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.util.Arrays;

/**
 * Lee la carpeta de música del propio móvil (no copia ni sube nada).
 * Necesita el permiso "Acceso a todos los archivos" para ver también carátulas (.jpg) y listas (.m3u).
 * Solo lee: nunca escribe ni borra en la carpeta de música.
 */
@CapacitorPlugin(name = "MusicFolder")
public class MusicFolderPlugin extends Plugin {

    private File storageRoot() { return Environment.getExternalStorageDirectory(); }

    private boolean granted() {
        if (Build.VERSION.SDK_INT >= 30) return Environment.isExternalStorageManager();
        return getContext().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    @PluginMethod
    public void check(PluginCall call) {
        JSObject r = new JSObject();
        r.put("granted", granted());
        r.put("root", storageRoot().getAbsolutePath());
        call.resolve(r);
    }

    @PluginMethod
    public void request(PluginCall call) {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:" + getContext().getPackageName()));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                getContext().startActivity(i);
            } catch (Exception e) {
                Intent i = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                getContext().startActivity(i);
            }
        } else if (getActivity() != null) {
            getActivity().requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 4711);
        }
        call.resolve();
    }

    /** Subcarpetas de una carpeta (para elegir la carpeta de música). path es relativo al almacenamiento del móvil. */
    @PluginMethod
    public void dirs(PluginCall call) {
        File dir = new File(storageRoot(), call.getString("path", ""));
        File[] fs = dir.listFiles();
        JSArray arr = new JSArray();
        if (fs != null) {
            Arrays.sort(fs, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
            for (File f : fs) if (f.isDirectory() && !f.getName().startsWith(".")) arr.put(f.getName());
        }
        JSObject r = new JSObject();
        r.put("dirs", arr);
        r.put("exists", dir.isDirectory());
        call.resolve(r);
    }

    /** Todos los archivos de la carpeta de música (con subcarpetas): ruta relativa, tamaño y fecha. */
    @PluginMethod
    public void list(PluginCall call) {
        final File root = new File(storageRoot(), call.getString("path", ""));
        if (!root.isDirectory()) { call.reject("No existe la carpeta " + root.getAbsolutePath()); return; }
        new Thread(() -> {
            JSArray out = new JSArray();
            walk(root, "", out, 0);
            JSObject r = new JSObject();
            r.put("files", out);
            r.put("base", root.getAbsolutePath());
            call.resolve(r);
        }).start();
    }

    private void walk(File dir, String rel, JSArray out, int depth) {
        if (depth > 12) return;
        File[] fs = dir.listFiles();
        if (fs == null) return;
        for (File f : fs) {
            String n = f.getName();
            if (n.startsWith(".")) continue;
            String r = rel.isEmpty() ? n : rel + "/" + n;
            if (f.isDirectory()) walk(f, r, out, depth + 1);
            else {
                JSObject o = new JSObject();
                o.put("rel", r);
                o.put("size", f.length());
                o.put("mtime", f.lastModified());
                out.put(o);
            }
        }
    }
}
