# Elite Music

**Elite Music** es un reproductor de música para Android gratuito y sin anuncios, desarrollado por **darwinsin** sobre [Mochy Music](https://github.com/realidkroo/mochy-music) de realidkroo, heredero de la base de ViviMusic y Metrolist. Todos los créditos originales del proyecto se conservan intactos al final de este documento.

## Descargar Elite

**[⬇️ Descargar Elite.apk (última versión)](https://github.com/darwinsin822/Elite-Music/releases/latest/download/Elite.apk)**

- [Todas las versiones y notas de cada publicación](https://github.com/darwinsin822/Elite-Music/releases)
- Arquitectura: **ARM64** (`arm64-v8a`), Android 8.0 o superior.
- Instala la nueva versión encima de la anterior: se conservan la biblioteca, los ajustes, los perfiles y las copias de seguridad. No hace falta desinstalar.

## Qué incluye Elite

- Reproductor principal con giro automático a pantalla horizontal al girar el móvil.
- Selector de temas junto al corazón: Original, Moderno, Vintage, Clásico, Vinilo Elite, Disco ilustrado, Póster y Discman.
- Descarga de canciones, álbumes, listas y playlists para escuchar sin conexión, incluido el procesamiento de listas grandes por lotes.
- Gestión de perfiles, edición del nombre y la foto, y acceso a YouTube Music desde el perfil.
- Paletas de Elite, portada adaptable, carátulas de alta calidad y ajustes traducidos al español.
- Kuro Mix, ecualizador, temporizador para dormir, importación y copia de seguridad compatibles con las versiones anteriores.

## Capturas de pantalla

<p align="center">
  <img src="docs/images/elite-inicio.jpg" alt="Inicio de Elite Music" width="260" />
  <img src="docs/images/elite-explorar.jpg" alt="Explorar en Elite Music" width="260" />
  <img src="docs/images/elite-biblioteca.jpg" alt="Biblioteca de Elite Music" width="260" />
</p>

<p align="center">
  <img src="docs/images/elite-reproductor.jpg" alt="Reproductor de Elite Music" width="260" />
  <img src="docs/images/elite-importar.jpg" alt="Importar música en Elite Music" width="260" />
  <img src="docs/images/elite-ajustes.jpg" alt="Ajustes de Elite Music" width="260" />
</p>

## Compilar desde el código fuente

Necesitas Android Studio (incluye JDK 21 y el Android SDK), Android SDK 36 y NDK `27.0.12077973`.

```bash
git clone https://github.com/darwinsin822/Elite-Music.git
cd Elite-Music
./build.sh --debug -i   # compila, instala y abre la app en tu teléfono
```

Otras opciones: `./build.sh --debug` genera solo el APK en `apk-generated/` y `./build.sh --release -cc` compila la versión release. Consulta `./build.sh --help` para ver todas las opciones.

Para comprobar un cambio:

```bash
./gradlew :app:compileArm64FossDebugKotlin
./gradlew testDebugUnitTest
```

## Contribuir

Los reportes de errores y las mejoras son bienvenidos en [issues](https://github.com/darwinsin822/Elite-Music/issues). Si envías un cambio, mantén los créditos originales y no agregues funciones de pago: Elite es y seguirá siendo gratuito.

## Aviso

Elite Music es un proyecto independiente, sin afiliación con YouTube, YouTube Music, Google, Spotify, Apple ni ningún otro servicio al que pueda conectarse. No aloja ni distribuye música: todo el contenido proviene de servicios de terceros. Se ofrece tal cual, sin garantía de ningún tipo.

## Créditos y licencia

Elite Music se distribuye bajo la licencia **GPL-3.0**. Está construido a partir de [Mochy Music](https://github.com/realidkroo/mochy-music) de realidkroo, que a su vez parte de ViviMusic y Metrolist. Los avisos de licencia están en [LICENSE](LICENSE) y [NOTICE](NOTICE).

<!-- mochy-credit:start · f208ad37 -->
## Forking Mochy

Forks are welcome, that's what open source is for! Just two asks:

- **Keep the credit.** If you rename it, please keep credits of this app, the other project that helped mochy possible.
- **Keep it free.** Mochy is not monetized and never will be. Please don't put features behind a paywall. A donation page is fine.

<!-- mochy-credit:end -->

### Proyectos que hicieron posible Elite

- **Mochy Music** de [realidkroo](https://github.com/realidkroo/mochy-music): Elite hereda su reproductor, su interfaz y su base Android.
- **ViviMusic** de [vivizzz007Z](https://github.com/vivizzz007Z) ([repo](https://github.com/vivizzz007/vivi-music)): la app base de la que parte Mochy.
- **Metrolist** de [Mostafa Alagamy](https://github.com/mostafaalagamy) ([repo](https://github.com/mostafaalagamy/Metrolist)): el framework base.
- **SimpMusic** de [maxrave-dev](https://github.com/maxrave-dev) ([repo](https://github.com/maxrave-dev/SimpMusic)): proveedor de la API de letras.
- **ArchiveTune** de [Rukamori](https://github.com/rukamori) ([repo](https://github.com/rukamori/ArchiveTune)): inspiración de diseño y arquitectura.
- **RiMusic / InnerTube** de [fast4x](https://github.com/fast4x) ([repo](https://github.com/fast4x/RiMusic)): envoltorio del servicio InnerTube de YouTube Music.
- **LRCLib** de [tranxuanthang](https://github.com/tranxuanthang) ([repo](https://github.com/tranxuanthang/lrclib) / [web](https://lrclib.net/)): proveedor de letras sincronizadas en formato LRC.
- **Monochrome Music** de [monochrome-music](https://github.com/monochrome-music) ([repo](https://github.com/monochrome-music/monochrome) / [web](https://monochrome.st)): streams FLAC.
- **AutoEq** ([web](https://autoeq.app)): base de datos del ecualizador.
- **lrc.red** ([web](https://lrc.red)): letras sincronizadas palabra por palabra.
- **InnerTubeX** de [nyxiereal](https://github.com/nyxiereal) ([repo](https://github.com/metrolistGroup/innertubex)): biblioteca de extracción de streams de YouTube.
- **Kurl** de [John Shields](https://github.com/johnshields) ([repo](https://github.com/johnshields/kurl)): resolvedor de enlaces para compartir en apps de streaming.
- **Redomi** de [acszo](https://github.com/acszo) ([repo](https://github.com/acszo/Redomi)): inspiración para buscar una canción en varios servicios.
- **LyricsPlus** de [Ibra Al Tabian](https://github.com/ibratabian17) ([repo](https://github.com/ibratabian17/LyricsPlus)).
- **Better Lyrics API** de [Boidushya](https://github.com/boidushya) ([repo](https://github.com/boidushya) / [api](https://github.com/better-lyrics/api)).
