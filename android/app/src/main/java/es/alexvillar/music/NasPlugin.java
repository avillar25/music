package es.alexvillar.music;

import android.util.Base64;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import okhttp3.Credentials;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

/**
 * Lee la música del Synology por WebDAV (solo lectura).
 * - list: recorre la carpeta y devuelve los archivos (ruta, tamaño, fecha).
 * - range: lee un trozo de un archivo (para las etiquetas y la carátula).
 * - cache: descarga la canción a la caché del móvil (máx. 3 GB, se borran las más antiguas) y devuelve su ruta.
 */
@CapacitorPlugin(name = "Nas")
public class NasPlugin extends Plugin {
    private static final long CACHE_LIMIT = 3L * 1024 * 1024 * 1024;
    private final OkHttpClient http = new OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS).readTimeout(90, TimeUnit.SECONDS).build();
    private final ExecutorService pool = Executors.newFixedThreadPool(3);
    private final ConcurrentHashMap<String, Object> locks = new ConcurrentHashMap<>();

    private static class Cfg { String base, auth, root; }

    private Cfg cfg(PluginCall c) {
        Cfg k = new Cfg();
        String b = c.getString("base", "").trim();
        while (b.endsWith("/")) b = b.substring(0, b.length() - 1);
        k.base = b;
        k.auth = Credentials.basic(c.getString("user", ""), c.getString("pass", ""), StandardCharsets.UTF_8);
        String r = c.getString("path", "/").trim();
        if (!r.startsWith("/")) r = "/" + r;
        if (!r.endsWith("/")) r = r + "/";
        k.root = r;
        return k;
    }

    private static String enc(String path) throws Exception {
        String[] segs = path.split("/", -1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < segs.length; i++) {
            if (i > 0) sb.append('/');
            sb.append(URLEncoder.encode(segs[i], "UTF-8").replace("+", "%20"));
        }
        return sb.toString();
    }

    private static long parseDate(String s) {
        if (s == null) return 0;
        try { return new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US).parse(s).getTime(); } catch (Exception e) { return 0; }
    }

    private static final String PROPFIND_BODY = "<?xml version=\"1.0\" encoding=\"utf-8\"?><d:propfind xmlns:d=\"DAV:\"><d:prop><d:resourcetype/><d:getcontentlength/><d:getlastmodified/></d:prop></d:propfind>";

    @PluginMethod
    public void list(PluginCall call) {
        final Cfg k = cfg(call);
        pool.execute(() -> {
            try {
                JSArray out = new JSArray();
                ArrayDeque<String> q = new ArrayDeque<>();
                q.add(k.root);
                int n = 0;
                while (!q.isEmpty() && n < 20000) {
                    String dir = q.poll(); n++;
                    Request req = new Request.Builder().url(k.base + enc(dir))
                            .header("Authorization", k.auth).header("Depth", "1")
                            .method("PROPFIND", RequestBody.create(PROPFIND_BODY, MediaType.parse("application/xml; charset=utf-8")))
                            .build();
                    try (Response r = http.newCall(req).execute()) {
                        if (r.code() == 401 || r.code() == 403) { call.reject("Usuario o contraseña incorrectos, o sin permiso en esa carpeta"); return; }
                        if (r.code() == 404) { if (dir.equals(k.root)) { call.reject("No existe la carpeta " + dir + " en el NAS"); return; } continue; }
                        if (!r.isSuccessful()) { call.reject("El NAS respondió con el código " + r.code()); return; }
                        parse(r.body().string(), dir, k.root, q, out);
                    }
                }
                JSObject res = new JSObject();
                res.put("files", out);
                call.resolve(res);
            } catch (Exception e) {
                call.reject("No se pudo conectar con el NAS (¿VPN conectada?): " + e.getMessage());
            }
        });
    }

    private void parse(String xml, String dir, String root, ArrayDeque<String> q, JSArray out) throws Exception {
        XmlPullParserFactory f = XmlPullParserFactory.newInstance();
        f.setNamespaceAware(true);
        XmlPullParser p = f.newPullParser();
        p.setInput(new StringReader(xml));
        String href = null, mod = null, text = "";
        boolean coll = false;
        long len = 0;
        for (int ev = p.getEventType(); ev != XmlPullParser.END_DOCUMENT; ev = p.next()) {
            if (ev == XmlPullParser.START_TAG) {
                String name = p.getName();
                if ("response".equals(name)) { href = null; mod = null; coll = false; len = 0; }
                else if ("collection".equals(name)) coll = true;
                text = "";
            } else if (ev == XmlPullParser.TEXT) {
                text = p.getText();
            } else if (ev == XmlPullParser.END_TAG) {
                String name = p.getName();
                if ("href".equals(name)) href = text.trim();
                else if ("getcontentlength".equals(name)) { try { len = Long.parseLong(text.trim()); } catch (Exception ignored) { } }
                else if ("getlastmodified".equals(name)) mod = text.trim();
                else if ("response".equals(name) && href != null) {
                    String h = href;
                    if (h.startsWith("http://") || h.startsWith("https://")) h = new java.net.URL(h).getPath();
                    String path = URLDecoder.decode(h.replace("+", "%2B"), "UTF-8");
                    if (!path.startsWith(root) && !(path + "/").equals(root)) continue;
                    String norm = path.endsWith("/") ? path : path + "/";
                    if (norm.equals(dir)) continue; // la propia carpeta
                    String rel = path.substring(Math.min(root.length(), path.length()));
                    if (rel.endsWith("/")) rel = rel.substring(0, rel.length() - 1);
                    if (rel.isEmpty()) continue;
                    String base = rel.substring(rel.lastIndexOf('/') + 1);
                    if (base.startsWith(".") || base.startsWith("@") || base.startsWith("#")) continue; // @eaDir, #recycle…
                    if (coll) q.add(norm);
                    else {
                        JSObject o = new JSObject();
                        o.put("rel", rel);
                        o.put("size", len);
                        o.put("mtime", parseDate(mod));
                        out.put(o);
                    }
                }
            }
        }
    }

    @PluginMethod
    public void range(PluginCall call) {
        final Cfg k = cfg(call);
        final String rel = call.getString("rel", "");
        final long start = call.getLong("start", 0L);
        final long end = call.getLong("end", -1L);
        pool.execute(() -> {
            try {
                Request.Builder b = new Request.Builder().url(k.base + enc(k.root + rel)).header("Authorization", k.auth);
                if (end >= 0) b.header("Range", "bytes=" + start + "-" + end);
                try (Response r = http.newCall(b.build()).execute()) {
                    if (!r.isSuccessful()) { call.reject("El NAS respondió con el código " + r.code()); return; }
                    byte[] data = r.body().bytes();
                    JSObject o = new JSObject();
                    o.put("data", Base64.encodeToString(data, Base64.NO_WRAP));
                    o.put("length", data.length);
                    call.resolve(o);
                }
            } catch (Exception e) {
                call.reject("No se pudo leer del NAS: " + e.getMessage());
            }
        });
    }

    private File cacheDir() { File d = new File(getContext().getCacheDir(), "nas"); d.mkdirs(); return d; }

    private static String sha1(String s) throws Exception {
        byte[] h = MessageDigest.getInstance("SHA-1").digest(s.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte x : h) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    @PluginMethod
    public void cache(PluginCall call) {
        final Cfg k = cfg(call);
        final String rel = call.getString("rel", "");
        final long size = call.getLong("size", 0L);
        pool.execute(() -> {
            try {
                String ext = rel.contains(".") ? rel.substring(rel.lastIndexOf('.')).toLowerCase(Locale.ROOT) : "";
                if (ext.length() > 6) ext = "";
                String name = sha1(k.base + k.root + rel) + ext;
                Object lock = locks.computeIfAbsent(name, x -> new Object());
                File f;
                synchronized (lock) {
                    f = new File(cacheDir(), name);
                    if (!(f.exists() && (size <= 0 || f.length() == size))) {
                        File tmp = new File(cacheDir(), name + ".part");
                        Request req = new Request.Builder().url(k.base + enc(k.root + rel)).header("Authorization", k.auth).build();
                        try (Response r = http.newCall(req).execute()) {
                            if (!r.isSuccessful()) { call.reject("El NAS respondió con el código " + r.code()); return; }
                            try (InputStream in = r.body().byteStream(); OutputStream os = new FileOutputStream(tmp)) {
                                byte[] buf = new byte[65536]; int n;
                                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
                            }
                        }
                        if (f.exists()) f.delete();
                        if (!tmp.renameTo(f)) { call.reject("No se pudo guardar en la caché"); return; }
                        trim();
                    }
                    f.setLastModified(System.currentTimeMillis());
                }
                JSObject o = new JSObject();
                o.put("path", f.getAbsolutePath());
                call.resolve(o);
            } catch (Exception e) {
                call.reject("No se pudo descargar la canción del NAS (¿VPN conectada?): " + e.getMessage());
            }
        });
    }

    /** Si la caché pasa de 3 GB, se borran las canciones escuchadas hace más tiempo */
    private synchronized void trim() {
        File[] fs = cacheDir().listFiles();
        if (fs == null) return;
        long total = 0;
        for (File x : fs) total += x.length();
        if (total <= CACHE_LIMIT) return;
        Arrays.sort(fs, (a, b) -> Long.compare(a.lastModified(), b.lastModified()));
        for (File x : fs) {
            if (total <= CACHE_LIMIT * 9 / 10) break;
            if (x.getName().endsWith(".part")) continue;
            total -= x.length();
            x.delete();
        }
    }

    @PluginMethod
    public void cacheInfo(PluginCall call) {
        File[] fs = cacheDir().listFiles();
        long total = 0; int count = 0;
        if (fs != null) for (File x : fs) { if (!x.getName().endsWith(".part")) { total += x.length(); count++; } }
        JSObject o = new JSObject();
        o.put("bytes", total);
        o.put("count", count);
        o.put("limit", CACHE_LIMIT);
        call.resolve(o);
    }

    @PluginMethod
    public void clearCache(PluginCall call) {
        File[] fs = cacheDir().listFiles();
        if (fs != null) for (File x : fs) x.delete();
        call.resolve();
    }
}
