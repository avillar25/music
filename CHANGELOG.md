# Cambios

## v2.29.1
- En la pestaña Playlists, los mixes pasan al final de la página, debajo de las playlists de tu carpeta.

## v2.29.0
- Importar Likes de Jellyfin (en Ajustes): eliges el archivo favoritos.json y la app busca cada canción por su ruta o, si no coincide, por título y artista.
- Antes de añadir nada enseña las encontradas, las dudosas (mismo título y artista, pero otro álbum) y las que no están en tu música.
- Solo añade: los Likes que ya tenías no se tocan. Se sincronizan entre el PC y el móvil.

## v2.28.0
- Mixes automáticos en Inicio: «Redescubre» (Likes que llevas más de 3 meses sin escuchar), un «Mix de…» por cada uno de tus 5 artistas favoritos, con artistas parecidos, y «Nunca escuchadas».
- Los mixes cambian cada día y se pueden guardar como playlist propia.
- Playlists inteligentes: se llenan solas con reglas de artista, título, álbum, género, año, Like, superlike, reproducciones, cuándo la escuchaste o cuándo la añadiste.
- Las playlists inteligentes tienen orden y máximo de canciones, ideas para empezar, y se sincronizan entre el PC y el móvil.
- Wrapped del año en historias a pantalla completa: minutos, artista, canción y álbum del año, tops, tu mes más musical, tu forma de escuchar, géneros, la canción que pusiste en bucle y tu superlike más escuchado.
- El Wrapped termina con una imagen-resumen para compartir (en el móvil, con el menú de compartir de Android) y un botón para crear la playlist «Lo más escuchado» del año.
- El Wrapped sale en Inicio en diciembre y enero, y siempre desde Estadísticas.
- Mini reproductor flotante en el PC (Chrome y Edge): una ventanita siempre encima de las demás, con carátula, barra de progreso, Like, superlike y controles.

## v2.27.3
- Arreglado: al cambiar de canción con la letra abierta, a veces salía «No hay letra» aunque la hubiera.
- LRCLIB: solo se usa la letra sincronizada si dura lo mismo que tu archivo (±3 s). Así no se cuela la de otra versión, que va descuadrada.
- Botones «Adelantar» y «Retrasar» de medio en medio segundo para cuadrar la letra a mano. El ajuste se guarda para esa canción.
- «Otras versiones»: lista de letras de LRCLIB con su duración; la que dura lo mismo que tu canción sale marcada.

## v2.27.2
- Aleatorio sin repeticiones: no se repite ninguna canción hasta que han sonado todas las del álbum o la lista.
- Si activas el aleatorio a mitad de un álbum, las canciones que ya han sonado no vuelven a entrar en la mezcla.
- En aleatorio, tocar otra canción de la misma lista ya no vuelve a mezclarlo todo: lo escuchado no se repite.
- Con «repetir todo», cada vuelta nueva se mezcla otra vez y nunca empieza por la canción que acaba de sonar.

## v2.27.1
- Letras tipo karaoke: la línea que suena se va pintando de izquierda a derecha a medida que avanza.
- La letra baja sola y deja la línea actual un poco por encima del centro, con las siguientes a la vista.
- Las letras sin sincronizar también avanzan solas, con un cálculo aproximado según la duración de la canción.
- Si mueves la letra con el dedo o la rueda, deja de bajar sola durante 4 segundos.

## v2.27.0
- Letras de las canciones: en el reproductor a pantalla completa, botón «Letra» debajo de los controles.
- La letra se busca primero dentro del archivo (MP3, M4A, FLAC, Opus/Ogg), después en un .lrc o .txt con el mismo nombre al lado de la canción y, si no hay, en LRCLIB.
- Las letras sincronizadas resaltan la línea que suena y van bajando solas; al tocar una línea, la canción salta a ese momento.
- Las letras se guardan en el dispositivo para no volver a buscarlas; si no se encuentra, se reintenta a la semana o con «Buscar otra vez».

## v2.26.1
- Arreglado el error «Cannot access 'rel' before initialization», que desde la v2.24.0 impedía sincronizar con Music-datos.json.
- Lo que cambiaste en cada dispositivo mientras fallaba se junta en la primera sincronización.

## v2.26.0
- «Me gusta» pasa a llamarse «Like»: la playlist es ahora «Likes».
- El superlike tiene un icono nuevo de doble corazón con degradado rosa y naranja.

## v2.25.0
- Nuevo botón de superlike (★) al lado del corazón, en las canciones y en el reproductor.
- Nueva playlist «Superlikes» que se llena sola con las canciones marcadas con ★; está en Playlists, en Buscar y en el menú lateral.
- Un superlike también añade la canción a Me gusta; si le quitas el Me gusta, también pierde el superlike.
- Opción «Superlike» en el menú «…» de cada canción.
- Los superlikes se sincronizan entre el PC y el móvil.

## v2.24.1
- Aleatorio: ya no se queda puesto. Al abrir la app vuelve a estar en orden, y al poner otro álbum, playlist o artista con el botón de reproducir suena en orden; solo va en aleatorio si pulsas el botón de aleatorio.

## v2.24.0
- Inicio: «Álbumes más recientes» se ordena por la fecha de salida del álbum (no por cuándo lo añadiste) y muestra esa fecha.
- La fecha de salida sale de la etiqueta si trae la fecha completa y, si no, de Deezer, en segundo plano. Se comparte entre el PC y el móvil.
- Pestaña Álbumes: nuevo orden «Fecha de salida».

## v2.23.5
- Búsqueda: si la misma canción está en el álbum y en varias playlists, sale una sola vez (la del álbum). Las versiones con distinta duración (extendidas, remixes…) se siguen mostrando por separado.
- Escuchado recientemente: un álbum solo aparece si has escuchado al menos 3 de sus canciones en las últimas dos semanas (o todas, si tiene menos de 3).

## v2.23.4
- Revisar títulos: ya no propone «cambios» que dejan el título igual (pasaba con títulos con espacios o caracteres invisibles al principio o al final) ni atribuye mal el motivo.

## v2.23.3
- Álbumes recién agregados: la fecha de un álbum es la de su canción más antigua, así que editar alguna de sus canciones ya no lo sube a la lista.
- Botón «Quitar…» en Álbumes recién agregados: aparece una ✕ en cada álbum para sacarlo de la lista (se aplica también en el otro dispositivo).

## v2.23.2
- Recién agregadas: botón «Quitar estas» en Inicio para sacar de la lista las que se ven, y opción «Quitar de recién agregadas» en el menú ⋯ de cada canción. Se aplica también en el otro dispositivo.

## v2.23.1
- Recién agregadas: las canciones editadas (desde Music o con mp3tag) ya no aparecen como nuevas. La app recuerda la primera fecha en que vio cada archivo y la comparte entre el PC y el móvil.
- Las canciones que ya habías editado antes de esta versión toman la fecha de las demás canciones de su carpeta.

## v2.23.0
- PC: las correcciones de título, artistas y demás datos se pueden guardar dentro de los archivos Opus, Ogg, M4A y FLAC (antes solo MP3). Solo se cambian las etiquetas: el audio y la carátula no se tocan.
- Seguridad al escribir: antes de cambiar un archivo se guarda el original en la carpeta Music-originales; el archivo nuevo se prepara aparte y solo se sustituye si el audio es idéntico byte a byte y se puede reproducir con la misma duración. Si algo no cuadra, no se toca.
- La biblioteca no lee las carpetas Music-originales ni Music-copias, así que no aparecen canciones duplicadas.
- Biblioteca → Originales guardados: deshacer los cambios de un archivo o de todos.

## v2.22.1
- Revisar títulos: detecta y quita el nombre del álbum y de los artistas estén donde estén (entre paréntesis, con guion, con dos puntos o pegados al principio o al final). Si la canción se llama igual que el álbum, no se toca.
- Los invitados («feat.», «ft.») y remezcladores se quitan del título y se añaden al campo Artistas; los remixes quedan como «(Remix)». También se quita «(Prod. …)».

## v2.22.0
- Revisar títulos (en Biblioteca): propone dejar solo el título quitando «(Video Oficial)», «[Official Audio]», «Lyric Video», «| nombre del álbum», el artista o el álbum pegados con guion… Respeta feat., remixes, versiones y directos. Puedes retocar cada sugerencia antes de aplicarla; en el PC se puede guardar también en el MP3.
- Revisar artistas: ahora salen también las canciones sin ningún artista. Si el título es «Artista - Canción» se sugiere ese artista; si no, puedes escribirlo tú.

## v2.21.0
- Seguir en el otro dispositivo: si estabas escuchando en el móvil y abres el PC (o al revés), aparece un aviso con la canción, el minuto y lo que queda en la cola, y con «Seguir aquí» continúas justo donde lo dejaste, con la misma cola.
- Cada dispositivo deja apuntado qué suena al cambiar de canción, al pausar y al salir de la app; el aviso se ofrece durante 24 horas.

## v2.20.2
- Cola: junto al número de canciones que quedan se muestra cuánto duran en total (por ejemplo «12 canciones · 45 min»).

## v2.20.1
- Igualar el volumen: ahora solo hay «Automático» o «Desactivado». En automático, si escuchas un álbum en orden se respetan los cambios de volumen del disco, y en aleatorio, playlists, Me gusta o radio se iguala cada canción.

## v2.20.0
- Igualar el volumen (Ajustes → Sonido): por canción, por álbum o desactivado. Las canciones que suenan más fuerte se bajan para que todas suenen parecido (objetivo -14 LUFS, como Spotify).
- Cada canción se mide sola la primera vez que suena, y la siguiente de la cola se mide antes de que empiece. También se usan las etiquetas ReplayGain si el archivo las tiene.
- Las medidas se guardan y se comparten entre el PC y el móvil; la barra de volumen sigue mostrando tu volumen.

## v2.19.0
- Inicio: «Canciones recién agregadas» (las 6 últimas, con «Ver todas» para las 200 más recientes) y «Álbumes recién agregados», con cuándo llegaron (hoy, ayer, hace 3 días…).
- La fecha es la del archivo en tu carpeta, no la de cuando la app lo leyó; las canciones de los álbumes recién agregados no se repiten en la lista de canciones.

## v2.18.3
- Las duraciones se comparten entre el PC y el móvil en Music-datos.json: lo que mide un dispositivo lo recibe el otro sin tener que volver a medirlo.
- Las canciones que no se pudieron medir se vuelven a intentar a los 3 días, en vez de darlas por perdidas.

## v2.18.2
- Duraciones: al abrir un álbum o una playlist sin duraciones, se calculan las suyas al momento, antes que el resto de la biblioteca (que sigue en segundo plano).

## v2.18.1
- Móvil: las listas de canciones muestran la duración de cada canción (antes se ocultaba para ahorrar espacio).
- PC con la carpeta del Synology: las canciones que no se pudieron medir al leer la carpeta (como el álbum Apocalipto) calculan su duración en segundo plano.
- Duraciones también para archivos WAV; los álbumes muy cortos muestran segundos en vez de «0 min».

## v2.18.0
- Álbumes: corazón en la esquina de la carátula según tus Me gusta: lleno si todas las canciones lo tienen, a medias si solo algunas, y nada si ninguna. Al dejar el dedo encima dice cuántas de cuántas.

## v2.17.1
- Synology: las duraciones de canciones, álbumes y playlists se calculan solas en segundo plano leyendo solo unos pocos bytes de cada archivo (MP3, FLAC, M4A, Opus y Ogg), sin tener que reproducirlas.

## v2.17.0
- Reproductor del sistema en el móvil (notificaciones, bloqueo y cápsula de la cámara): botón de repetir (sin repetir → repetir lista → repetir canción) y botón para cerrar y dejar de reproducir.
- Al deslizar la notificación del reproductor para quitarla, también se cierra la reproducción.

## v2.16.1
- Reproductor del sistema en el móvil: ahora sí recibe la duración y la posición de la canción (la app las enviaba, pero se perdían por el camino), así que se ven el tiempo y la barra de progreso.
- Móvil: los botones de álbumes, playlists y artistas ya no se aprietan; «Descargar» queda como icono y todo cabe en una fila.

## v2.16.0
- Cola: arrastra las canciones (≡) para cambiar el orden, quítalas con ✕, vacía lo que queda o guarda la cola como playlist.
- Álbumes, playlists y artistas: botones «Reproducir a continuación» y «Añadir a la cola» para la lista entera.
- Novedades (en Biblioteca e Inicio): lanzamientos de los últimos 3 meses de tus artistas y los álbumes suyos que te faltan, según Deezer. En cada artista también salen sus novedades y los álbumes que no tienes.
- Móvil: opción para descargar automáticamente los Me gusta y escucharlos sin conexión (solo con Wi‑Fi o también con datos). Al quitar el ♥ se borra la descarga.
- Copias de seguridad diarias de tus datos en la carpeta Music-copias (una por día de la semana y otras semanales). Se pueden restaurar desde Ajustes → Sincronizar PC y móvil → Copias de seguridad.
- Reproductor del sistema en el móvil: ya muestra la duración y la barra de progreso de la canción.

## v2.15.1
- Logo nuevo: altavoz blanco soltando notas musicales sobre el rosa con halo. Cambia el icono del móvil, la pantalla de inicio, el favicon y el logo de la barra lateral.

## v2.15.0
- Logo nuevo «Halo»: doble corchea blanca sobre rosa con círculos de luz. Cambia el icono de la app del móvil (también el adaptable de Android), la pantalla de inicio, el favicon de la web y el logo de la barra lateral.

## v2.14.2
- Revisar artistas y Sin carátula: al tocar el nombre de una canción te lleva a su álbum (o a la playlist donde está) y la resalta.

## v2.14.1
- Perfil de artista: ya no se muestran los fans en Deezer ni los álbumes publicados.

## v2.14.0
- Perfil de artista: «Todas sus canciones» muestra el total y va de 10 en 10 con flechas ‹ ›, o todas a la vez con «Ver todas».
- Perfil de artista: se quita «Populares» y «Lo más popular en Deezer» pasa arriba del todo.

## v2.13.0
- Comparar canciones (Ajustes → Sincronizar PC y móvil): muestra qué canciones ve un dispositivo y el otro no, con su carpeta, y avisa si el nombre del archivo no es válido en Windows.
- Cada dispositivo guarda su lista de canciones en Music-canciones-pc.json / Music-canciones-movil.json, junto a Music-datos.json.

## v2.12.0
- Las carátulas y fotos de artista se guardan también en la carpeta del Synology desde el móvil (cover.jpg y folder.jpg), igual que ya hacía el PC. Así se ven en todos los dispositivos.
- Sin carátula: botón «Guardar en las carpetas las de este dispositivo» para pasar a las carpetas las carátulas que solo estaban guardadas en un dispositivo (las elegidas antes de la v2.5.0 o subidas a mano).
- PC: al elegir una carátula de internet se pide permiso de escritura para guardarla en la carpeta; antes, sin permiso, se quedaba solo en el navegador.

## v2.11.0
- Sin carátula (en Biblioteca): lista de los álbumes y canciones de playlists que no tienen carátula, con un botón «Elegir» en cada uno para buscarla o subirla.
- Se puede elegir a mano la portada de una canción suelta de una playlist (Deezer, Apple Music o imagen propia) y editar su información desde la misma lista.

## v2.10.0
- Revisar artistas (en Biblioteca): sugiere los artistas que le faltan a cada canción, sacados del título (feat., remix…) y de Deezer (artistas principales, invitados y remezcladores).
- Cada sugerencia se aplica o se ignora por separado, o todas a la vez. En el PC se puede guardar también en el archivo MP3; si no, se guarda en la app y se sincroniza.
- La comprobación con Deezer va en segundo plano, se puede parar y seguir otro día.

## v2.9.0
- Móvil: reproductor del sistema con carátula, título y botones en las notificaciones y en la pantalla de bloqueo. Funciona también con los botones de los auriculares y, en móviles que lo admiten (como ColorOS de Oppo), en la cápsula junto a la cámara.
- Móvil: la música sigue sonando con la pantalla apagada o con la app en segundo plano.
- Móvil: sin hueco a la derecha en las listas de canciones; el botón ⋯ queda pegado al borde.

## v2.8.0
- Portadas de canciones de playlists: busca en Deezer y Apple Music las de las canciones que no tienen carátula propia ni están en un álbum de tu biblioteca. Botón en cada playlist («Buscar portadas») y en Biblioteca.
- Las canciones del mismo álbum se buscan una sola vez, y las portadas encontradas se sincronizan entre el PC y el móvil.

## v2.7.0
- Móvil: se quita «Carpeta del móvil» y el permiso de acceso a todos los archivos, para que Play Protect no la marque como peligrosa. La música se lee del Synology; las descargas y la caché siguen funcionando igual.

## v2.6.0
- Actualizar desde la propia app: al abrirla comprueba si hay versión nueva y sale un aviso con el botón «Actualizar» (también en Ajustes → Actualizaciones).
- Biblioteca: «Tu carpeta de música» es un desplegable; cerrado muestra de dónde lee y cuántas canciones hay.
- Biblioteca: acceso directo a Estadísticas y a Ajustes.

## v2.5.1
- Móvil: tocar cualquier parte de la barra del reproductor (también el nombre del artista) lo abre en grande; los botones siguen funcionando igual.
- Synology: si una canción no suena por streaming, se descarga entera y suena desde el móvil.
- Si una canción no se puede reproducir, se avisa con el motivo en vez de quedarse en silencio.

## v2.5.0
- Sincronización entre el PC y el móvil: me gusta, playlists y carpetas propias, ediciones, carátulas y fotos de internet y estadísticas se guardan en Music-datos.json, junto a Albumes y Playlists.
- Se sincroniza sola al abrir la app, al volver a ella y unos segundos después de cada cambio; también con «Sincronizar ahora» en Ajustes.
- Si cambias cosas distintas en cada dispositivo se juntan; las escuchas de los dos se suman.
- El móvil puede guardar archivos en el Synology (el usuario necesita lectura y escritura).

## v2.4.0
- Synology: las canciones suenan al momento, en streaming (como Jellyfin), en vez de esperar a descargarse enteras.
- La caché automática solo se llena con Wi-Fi (con datos móviles solo streaming, para no gastar el doble).
- «Descargar» en álbumes, playlists, carpetas y Me gusta: quedan guardadas en el móvil y suenan sin conexión ni VPN. Se marcan con una flecha y se pueden quitar.

## v2.3.0
- Móvil: nuevo modo «Synology (WebDAV)» en Biblioteca. Lee la música directamente del NAS (con la VPN si estás fuera), sin copiarla al móvil. Cada canción se descarga al ponerla y la siguiente por adelantado; se guardan en una caché de hasta 3 GB, así lo último escuchado suena sin conexión.
- En el PC, la carpeta del Synology se puede usar conectándola como unidad de red y eligiéndola en Biblioteca.

## v2.2.1
- Los estilos ya no tocan las carátulas: en Terminal y Pixel art se ven con sus colores y resolución originales.

## v2.2.0
- Dos estilos nuevos en Ajustes:
  - Terminal: negro y verde tipo Matrix, letra de terminal, cursor parpadeante y carátulas en verde.
  - Pixel art: colores de videojuego de 8 bits, letra pixelada y carátulas en cuadraditos.

## v2.1.0
- Nuevo botón Ajustes (en el menú del PC y como ruedecita arriba a la derecha en el móvil).
- Cinco estilos para elegir al momento: Neón, Clásico, Claro, Color del disco (se tiñe con la carátula que suena) y Casete retro.

## v2.0.0
- Nuevo estilo Neón: noche morada con rosa y cian, brillos en carátulas, botones y la canción que suena.
- Biblioteca → Estilo: elige Neón o Clásico (el de antes) cuando quieras.
- Móvil: en los álbumes ya no se cortan los títulos de las canciones.

## v1.9.2
- Opus y Ogg: ahora se leen sus etiquetas (título, artista, álbum, nº de pista y disco, año, género) y la carátula que llevan dentro. Antes salían sin número de pista y se iban al principio del álbum.
- Al abrir la app se vuelven a leer una vez los Opus/Ogg.

## v1.9.1
- Arreglado el orden de las pistas en los álbumes:
  - FLAC: ahora se leen el nº de disco, el artista del álbum y el año (antes se mezclaban los discos).
  - M4A/AAC: se lee bien el nº de pista.
  - Subcarpetas CD1, CD2… cuentan como disco 1, 2… si no hay etiqueta de disco.
  - Sin etiqueta de pista, se usa el número del nombre del archivo (también «Artista - 03 - Título»).
- Álbumes de varios discos: separador «Disco 1 / Disco 2».
- Al abrir la app se vuelven a leer una vez los FLAC y M4A para corregirlos.

## v1.9.0
- Estadísticas tipo Wrapped (menú Estadísticas, tarjeta en Inicio y en Buscar): minutos escuchados, reproducciones, tu artista nº 1, top de artistas, canciones, álbumes y géneros, días escuchando y tu hora favorita. Este mes, mes pasado, este año o siempre. Cuenta una canción al escucharla 30 s o la mitad (empieza a contar desde esta versión).
- Radio: botón «Radio» en cada artista (mezcla con artistas parecidos de tu biblioteca, según Deezer, colaboraciones y género) y «Radios por género» en Buscar.
- Carpetas para tus playlists: crea carpetas (también dentro de otras), mueve playlists y carpetas, crea playlists directamente dentro.
- Página de artista: fans en Deezer, «Lo más popular en Deezer» marcando cuáles tienes, y biografía de Wikipedia.

## v1.8.2
- Arreglado: las ventanas de editar información, elegir carátula o crear playlist se cerraban al seleccionar texto con el ratón y soltar fuera de la ventana.

## v1.8.1
- Biblioteca: lista de artistas sin foto; al pulsar uno vas a su página para ponerle la foto.

## v1.8.0
- Índice A-Z a la derecha en Álbumes y Artistas: pulsa una letra para saltar a los que empiezan por ella.
- «Subir imagen…» en Elegir carátula / Elegir foto: usa una imagen tuya. En el PC se guarda también como cover.jpg en la carpeta del álbum o folder.jpg en la del artista (la ven Jellyfin y el móvil).
- La tecla Esc cierra las ventanas aunque estés escribiendo en ellas.

## v1.7.0
- Álbumes agrupados por carpeta, como Jellyfin: todo lo que está en Albumes/Artista/Álbum (con o sin CD1, CD2…) es un solo álbum aunque las etiquetas de sus canciones no coincidan. Arregla álbumes duplicados por colaboraciones sin «Artista del álbum» o nombres de álbum distintos.
- Cada álbum muestra en qué carpeta de tu equipo está (y avisa si está en varias).
- Biblioteca: lista de posibles duplicados con sus carpetas.

## v1.6.0
- Carátulas de internet: en Biblioteca, «Buscar carátulas que faltan» las busca en Deezer y, si no están, en Apple Music. En el PC se pueden guardar también como cover.jpg en la carpeta de cada álbum (para Jellyfin y el móvil).
- Fotos de artistas: «Buscar fotos de artistas» las trae de Deezer.
- En cada álbum y cada artista, botón para elegir la imagen a mano entre varios resultados, o quitar la de internet.

## v1.5.0
- Carpetas de playlists: la sección Playlists respeta la estructura de tu carpeta Playlists. Una carpeta con subcarpetas (p. ej. Tiraeras) se ve como carpeta y dentro están sus playlists, a cualquier profundidad. Las carpetas se pueden reproducir enteras o en aleatorio.
- Orden natural de los nombres (2019, 2020… y 2 antes que 10).

## v1.4.0
- Guardar en el archivo: en el PC, al editar canciones o álbumes MP3 se escriben las etiquetas del propio archivo (como Mp3tag). Solo cambian los campos editados; carátula, letras y demás se conservan.
- Releer del archivo: en el ⋯ de cada canción y en «Editar álbum», para recoger cambios hechos con Mp3tag. En Biblioteca, «Releer todos los metadatos» vuelve a leer toda la música.
- Al cerrar el reproductor en el PC desaparece la barra entera.

## v1.3.0
- Editar información: desde el ⋯ de cualquier canción puedes cambiar título, artistas, álbum, nº de pista, año… y desde el lápiz de un álbum, el nombre, artista, año y género de todo el álbum. Se guarda en la app (el archivo no se toca) y se puede restaurar el original.
- Botón para cerrar el reproductor (para la música y vacía la cola).
- Álbumes, Playlists y Artistas muestran cuántos hay.

## v1.2.0
- Botón «♥ Solo Me gusta» en álbumes, playlists y perfiles de artista: muestra y reproduce (también en aleatorio) solo las canciones que tienes en Me gusta.

## v1.1.0
- Playlists propias: crea las tuyas y añade cualquier canción a una o varias desde su botón ⋯ → «Añadir a playlist». Puedes quitar canciones, cambiar el nombre o eliminarlas.
- Artistas: los que vienen juntos («Aitana, Myke Towers», «A & B», «A x B») se separan, cada uno con su perfil. Si tienes una carpeta de artista con ese nombre (p. ej. «Simon & Garfunkel»), se respeta.
- Álbumes ordenados alfabéticamente por defecto.
- Móvil: lee la carátula entera aunque sea muy grande (antes se cortaba en las de más de 2 MB). Las canciones que se quedaron sin carátula se vuelven a leer una vez.
- Biblioteca: lista de los álbumes que siguen sin carátula.

## v1.0.0
- Primera versión de Music: Álbumes y Playlists separados, detectados solos a partir de las carpetas Albumes y Playlists.
- Perfil de cada artista: populares, álbumes, todas sus canciones, en qué álbumes aparece y en qué playlists está.
- La música se lee directamente de una carpeta tuya, sin subir ni copiar nada: en el PC (Chrome o Edge) y en la app del móvil, cada uno con su carpeta. Al abrir la app detecta canciones añadidas o quitadas.
- Carátulas y datos sacados de las etiquetas de cada canción (o de cover.jpg / folder.jpg y los nombres de carpeta).
- Buscador, Me gusta, cola, aleatorio, repetir, controles en la pantalla de bloqueo y continúa donde lo dejaste.
