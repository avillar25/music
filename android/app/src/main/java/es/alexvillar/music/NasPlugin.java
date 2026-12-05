package es.alexvillar.music;

import android.content.Context;
import android.net.ConnectivityManager;
import android.util.Base64;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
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
 *          Con pin=true la guarda en «descargas» (para escuchar sin conexión), que no se borran solas.
 * - streamUrl: dirección local para escuchar al momento (streaming): un mini servidor en el propio móvil
 *          pide al NAS los trozos que necesita el reproductor, añadiendo el usuario y la contraseña.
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
    private File offlineDir() { File d = new File(getContext().getFilesDir(), "offline"); d.mkdirs(); return d; }

    private static String extOf(String rel) {
        String ext = rel.contains(".") ? rel.substring(rel.lastIndexOf('.')).toLowerCase(Locale.ROOT) : "";
        return ext.length() > 6 ? "" : ext;
    }

    /** Busca la canción ya guardada: primero en descargas y después en la caché */
    private File findLocal(Cfg k, String rel, long size) throws Exception {
        String name = sha1(k.root + rel) + extOf(rel);
        File o = new File(offlineDir(), name);
        if (o.exists() && (size <= 0 || o.length() == size)) return o;
        File c = new File(cacheDir(), name);
        if (c.exists() && (size <= 0 || c.length() == size)) return c;
        return null;
    }

    private boolean onWifi() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm != null && !cm.isActiveNetworkMetered();
        } catch (Exception e) { return false; }
    }

    @PluginMethod
    public void cached(PluginCall call) {
        final Cfg k = cfg(call);
        final String rel = call.getString("rel", "");
        final long size = call.getLong("size", 0L);
        try {
            File f = findLocal(k, rel, size);
            JSObject o = new JSObject();
            if (f != null) o.put("path", f.getAbsolutePath());
            o.put("offline", f != null && f.getParentFile().equals(offlineDir()));
            o.put("wifi", onWifi());
            if (f != null) f.setLastModified(System.currentTimeMillis());
            call.resolve(o);
        } catch (Exception e) { call.reject(e.getMessage()); }
    }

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
        final boolean pin = Boolean.TRUE.equals(call.getBoolean("pin", false));
        final boolean wifiOnly = Boolean.TRUE.equals(call.getBoolean("wifiOnly", false));
        pool.execute(() -> {
            try {
                String name = sha1(k.root + rel) + extOf(rel);
                Object lock = locks.computeIfAbsent(name, x -> new Object());
                File f;
                synchronized (lock) {
                    File dir = pin ? offlineDir() : cacheDir();
                    f = new File(dir, name);
                    File other = new File(pin ? cacheDir() : offlineDir(), name);
                    if (!pin && other.exists() && (size <= 0 || other.length() == size)) f = other; // ya está en descargas
                    else if (pin && other.exists() && (size <= 0 || other.length() == size) && !(f.exists() && (size <= 0 || f.length() == size))) {
                        // estaba en la caché: se mueve a descargas sin volver a bajarla
                        if (!other.renameTo(f)) {
                            try (InputStream ci = new java.io.FileInputStream(other); OutputStream co = new FileOutputStream(f)) { byte[] buf = new byte[65536]; int n; while ((n = ci.read(buf)) > 0) co.write(buf, 0, n); }
                            other.delete();
                        }
                    }
                    if (!(f.exists() && (size <= 0 || f.length() == size))) {
                        if (wifiOnly && !onWifi()) { JSObject o = new JSObject(); o.put("skipped", true); call.resolve(o); return; }
                        File tmp = new File(dir, name + ".part");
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
                        if (!pin) trim();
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

    /** Crea una carpeta en el NAS (si ya existe, no pasa nada) */
    @PluginMethod
    public void mkdir(PluginCall call) {
        final Cfg k = cfg(call);
        final String rel = call.getString("rel", "");
        pool.execute(() -> {
            try {
                String u = k.base + enc(k.root + rel); if (!u.endsWith("/")) u += "/";
                Request req = new Request.Builder().url(u).header("Authorization", k.auth).method("MKCOL", null).build();
                try (Response r = http.newCall(req).execute()) {
                    if (r.code() == 401 || r.code() == 403) { call.reject("Sin permiso de escritura en el NAS"); return; }
                    if (!r.isSuccessful() && r.code() != 405) { call.reject("El NAS respondió con el código " + r.code()); return; }
                }
                call.resolve();
            } catch (Exception e) {
                call.reject("No se pudo crear la carpeta: " + e.getMessage());
            }
        });
    }

    /** Guarda un archivo pequeño en el NAS (Music-datos.json, para sincronizar PC y móvil) */
    @PluginMethod
    public void put(PluginCall call) {
        final Cfg k = cfg(call);
        final String rel = call.getString("rel", "");
        final String data = call.getString("data", "");
        final String type = call.getString("type", "application/json; charset=utf-8");
        pool.execute(() -> {
            try {
                byte[] bytes = Base64.decode(data, Base64.DEFAULT);
                Request req = new Request.Builder().url(k.base + enc(k.root + rel)).header("Authorization", k.auth)
                        .put(RequestBody.create(bytes, MediaType.parse(type))).build();
                try (Response r = http.newCall(req).execute()) {
                    if (r.code() == 401 || r.code() == 403) { call.reject("Sin permiso de escritura en el NAS (el usuario necesita lectura y escritura)"); return; }
                    if (!r.isSuccessful()) { call.reject("El NAS respondió con el código " + r.code()); return; }
                }
                call.resolve();
            } catch (Exception e) {
                call.reject("No se pudo guardar en el NAS: " + e.getMessage());
            }
        });
    }

    @PluginMethod
    public void removeOffline(PluginCall call) {
        final Cfg k = cfg(call);
        JSArray rels = call.getArray("rels");
        int n = 0;
        try {
            for (int i = 0; rels != null && i < rels.length(); i++) {
                File f = new File(offlineDir(), sha1(k.root + rels.getString(i)) + extOf(rels.getString(i)));
                if (f.exists() && f.delete()) n++;
            }
        } catch (Exception e) { call.reject(e.getMessage()); return; }
        JSObject o = new JSObject(); o.put("removed", n); call.resolve(o);
    }

    @PluginMethod
    public void offlineInfo(PluginCall call) {
        File[] fs = offlineDir().listFiles();
        long total = 0; int count = 0;
        if (fs != null) for (File x : fs) { if (!x.getName().endsWith(".part")) { total += x.length(); count++; } }
        JSObject o = new JSObject(); o.put("bytes", total); o.put("count", count); call.resolve(o);
    }

    /* ---------- Streaming: mini servidor local ---------- */
    private ServerSocket server;
    private String token;
    private volatile Cfg streamCfg;
    private final ExecutorService streamPool = Executors.newCachedThreadPool();

    private synchronized int ensureServer() throws Exception {
        if (server != null && !server.isClosed()) return server.getLocalPort();
        byte[] t = new byte[16]; new SecureRandom().nextBytes(t);
        StringBuilder sb = new StringBuilder(); for (byte x : t) sb.append(String.format("%02x", x)); token = sb.toString();
        server = new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"));
        Thread th = new Thread(() -> {
            while (server != null && !server.isClosed()) {
                try { Socket s = server.accept(); streamPool.execute(() -> serve(s)); } catch (Exception e) { break; }
            }
        }, "music-stream");
        th.setDaemon(true); th.start();
        return server.getLocalPort();
    }

    @PluginMethod
    public void streamUrl(PluginCall call) {
        try {
            streamCfg = cfg(call);
            String rel = call.getString("rel", "");
            int port = ensureServer();
            String id = Base64.encodeToString(rel.getBytes(StandardCharsets.UTF_8), Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
            JSObject o = new JSObject();
            o.put("url", "http://127.0.0.1:" + port + "/" + token + "/" + id + extOf(rel));
            call.resolve(o);
        } catch (Exception e) { call.reject("No se pudo preparar la reproducción: " + e.getMessage()); }
    }

    private static String mime(String rel) {
        String e = extOf(rel);
        switch (e) {
            case ".mp3": return "audio/mpeg";
            case ".m4a": case ".m4b": case ".mp4": case ".aac": case ".alac": return "audio/mp4";
            case ".flac": return "audio/flac";
            case ".ogg": case ".oga": case ".opus": return "audio/ogg";
            case ".wav": return "audio/wav";
            default: return "application/octet-stream";
        }
    }

    private static String readLine(InputStream in) throws Exception {
        StringBuilder sb = new StringBuilder(); int c;
        while ((c = in.read()) != -1) { if (c == '\n') break; if (c != '\r') sb.append((char) c); }
        return sb.toString();
    }

    private void serve(Socket s) {
        try (Socket sock = s) {
            InputStream in = new BufferedInputStream(sock.getInputStream());
            OutputStream out = sock.getOutputStream();
            String first = readLine(in);
            String range = null, line;
            while (!(line = readLine(in)).isEmpty()) { int i = line.indexOf(':'); if (i > 0 && line.substring(0, i).trim().equalsIgnoreCase("range")) range = line.substring(i + 1).trim(); }
            String[] parts = first.split(" ");
            Cfg k = streamCfg;
            if (parts.length < 2 || k == null) { out.write("HTTP/1.1 400 Bad Request\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1)); return; }
            String method = parts[0];
            String[] seg = parts[1].split("/");
            if (seg.length < 3 || !seg[1].equals(token)) { out.write("HTTP/1.1 403 Forbidden\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1)); return; }
            String id = seg[2]; int dot = id.indexOf('.'); if (dot > 0) id = id.substring(0, dot);
            String rel = new String(Base64.decode(id, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING), StandardCharsets.UTF_8);
            Request.Builder b = new Request.Builder().url(k.base + enc(k.root + rel)).header("Authorization", k.auth).header("Accept-Encoding", "identity");
            if (range != null) b.header("Range", range);
            if ("HEAD".equals(method)) b.head();
            try (Response r = http.newCall(b.build()).execute()) {
                StringBuilder h = new StringBuilder();
                h.append("HTTP/1.1 ").append(r.code()).append(r.code() == 206 ? " Partial Content" : r.isSuccessful() ? " OK" : " Error").append("\r\n");
                h.append("Content-Type: ").append(mime(rel)).append("\r\n");
                String cl = r.header("Content-Length"); if (cl != null) h.append("Content-Length: ").append(cl).append("\r\n");
                String cr = r.header("Content-Range"); if (cr != null) h.append("Content-Range: ").append(cr).append("\r\n");
                h.append("Accept-Ranges: bytes\r\nAccess-Control-Allow-Origin: *\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n");
                out.write(h.toString().getBytes(StandardCharsets.ISO_8859_1));
                if (!"HEAD".equals(method) && r.body() != null) {
                    try (InputStream body = r.body().byteStream()) { byte[] buf = new byte[65536]; int n; while ((n = body.read(buf)) > 0) out.write(buf, 0, n); }
                }
                out.flush();
            }
        } catch (Exception ignored) { /* el reproductor cerró la conexión (salto, pausa…) */ }
    }

    @PluginMethod
    public void clearCache(PluginCall call) {
        File[] fs = cacheDir().listFiles();
        if (fs != null) for (File x : fs) x.delete();
        call.resolve();
    }
}
