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

## De dónde lee la música

La música **no** se sube a ningún sitio ni va en este repositorio: Sonora la lee directamente de una carpeta tuya.

- **PC (Chrome o Edge):** eliges la carpeta una vez. Si el navegador vuelve a pedir permiso, basta un clic.
- **Móvil (app de Android):** eliges una carpeta del móvil. Pide el permiso «Acceso a todos los archivos» para ver también carátulas y listas `.m3u`; solo lee, nunca escribe ni borra.
- Cada vez que abres la app mira si has añadido o quitado canciones y solo lee lo nuevo.
- Otros navegadores (Firefox, Safari) no pueden leer carpetas: ahí la música se copia dentro del navegador.

## Estructura

- `src/template.html`: la app (HTML, CSS y JavaScript en un solo archivo).
- `src/jsmediatags.min.js`: lector de etiquetas de audio.
- `scripts/build-web.py`: genera `www/` a partir de `src/`.
- `scripts/make-icon.py`: genera el icono y la pantalla de inicio.
- `android/`: proyecto Android generado con Capacitor (`MusicFolderPlugin.java` lee la carpeta del móvil).
- `.github/workflows/`: publica la web y compila el APK en cada cambio.

## Licencia

© 2026 avillar25. **Todos los derechos reservados.** El código está a la vista, pero no se permite copiarlo, redistribuirlo, publicarlo en tiendas ni venderlo sin permiso. Ver [LICENSE](LICENSE).
