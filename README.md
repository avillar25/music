# Sonora

Reproductor de música propio, al estilo de Spotify o Jellyfin: web en GitHub Pages y app de Android.

- **Álbumes** y **Playlists** separados: se detectan solos a partir de las carpetas `Albumes` y `Playlists` que subas.
- **Perfil de cada artista**: sus álbumes, canciones populares, todas sus canciones, en qué álbumes aparece y en qué playlists está.
- Carátulas, artista, álbum, año y número de pista sacados de las etiquetas de cada canción (o de los nombres de carpeta si faltan). Usa también `cover.jpg` / `folder.jpg` de las carpetas.
- Playlists como carpeta de canciones o como archivo `.m3u` / `.m3u8`.
- Buscador, Me gusta, cola, aleatorio, repetir, controles en la pantalla de bloqueo y continúa donde lo dejaste.

## Cómo organizar la música

```
Música/
├── Albumes/
│   └── Artista/
│       └── Álbum/            ← 01 Canción.mp3, cover.jpg
└── Playlists/
    ├── Para correr/          ← canciones sueltas
    └── Verano.m3u            ← o listas .m3u
```

Formatos: mp3, m4a/aac, flac, ogg/opus y wav.

## Dónde se guarda la música

La música **no** va en este repositorio. De momento se guarda en el navegador de cada dispositivo (para probar).
Está preparada para conectar un almacén en la nube (Cloudflare R2, OneDrive o Google Drive) y que la web y el móvil lean la misma música al momento.

## Estructura

- `src/template.html`: la app (HTML, CSS y JavaScript en un solo archivo).
- `src/jsmediatags.min.js`: lector de etiquetas de audio.
- `scripts/build-web.py`: genera `www/` a partir de `src/`.
- `scripts/make-icon.py`: genera el icono y la pantalla de inicio.
- `android/`: proyecto Android generado con Capacitor.
- `.github/workflows/`: publica la web y compila el APK en cada cambio.

## Licencia

© 2026 avillar25. **Todos los derechos reservados.** El código está a la vista, pero no se permite copiarlo, redistribuirlo, publicarlo en tiendas ni venderlo sin permiso. Ver [LICENSE](LICENSE).
