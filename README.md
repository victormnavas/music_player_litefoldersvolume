<div align="center">

<img src="assets/icon.png" width="112" alt="">

# Music Player Lite

**A small, fast music player for the songs on your phone.**<br>
No ads. No account. Under 2 MB.

[![Release](https://img.shields.io/github/v/release/victormnavas/music_player_litefoldersvolume?style=flat-square&color=E91E63&label=fork%20release)](https://github.com/victormnavas/music_player_litefoldersvolume/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/victormnavas/music_player_litefoldersvolume/total?style=flat-square&color=E91E63)](https://github.com/victormnavas/music_player_litefoldersvolume/releases)
![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-E91E63?style=flat-square)
[![License](https://img.shields.io/github/license/AP-Atul/music_player_lite?style=flat-square&color=E91E63)](LICENSE)

<br>

<img src="assets/banner.webp" width="100%" alt="Albums, songs and the player in Music Player Lite, in light and dark mode">

<br><br>

<a href="https://play.google.com/store/apps/details?id=com.atul.musicplayer"><img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" alt="Get it on Google Play" height="80"></a>
<a href="https://f-droid.org/packages/com.atul.musicplayer/"><img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" alt="Get it on F-Droid" height="80"></a>
<a href="https://apt.izzysoft.de/fdroid/index/apk/com.atul.musicplayer"><img src="assets/IzzyOnDroid.png" alt="Get it on IzzyOnDroid" height="80"></a>

or download the APK from the [latest release](https://github.com/victormnavas/music_player_litefoldersvolume/releases/latest)

</div>

## MEJORAS DEL FORK — VERSIÓN 0.19

<p align="center">
<img src="docs/images/music-player-lite-update.svg" width="100%" alt="Nuevas mejoras: carpetas, cola interactiva y volumen conservado">
</p>

- **NUEVA PESTAÑA CARPETAS:** encuentra tus canciones por directorio.
- **REPRODUCCIÓN RECURSIVA:** reproduce una carpeta completa, incluidas sus subcarpetas.
- **MENÚ DE ACCIONES:** reproduce, añade a la cola o consulta las canciones de cada carpeta.
- **COLA INTERACTIVA:** toca una canción para comenzar su reproducción; conserva el reordenamiento y la eliminación.
- **VOLUMEN CONSERVADO:** se mantiene el control deslizante aprobado, sin cambios.
- **PESO PRÁCTICAMENTE INTACTO:** la compilación de validación aumentó solo 4.265 bytes (0,22 %) frente a la base anterior. Se conservaron las optimizaciones y no se añadieron bibliotecas externas.

### CAPTURAS REALES DE LA VERSIÓN 0.19

<p align="center">
<img src="docs/screenshots/01-library-real.png" width="32%" alt="Biblioteca musical">
<img src="docs/screenshots/02-folders-real.png" width="32%" alt="Nueva pestaña Carpetas">
<img src="docs/screenshots/03-folder-actions-real.png" width="32%" alt="Acciones de carpeta">
<img src="docs/screenshots/04-playing-folder-real.png" width="32%" alt="Reproducción de carpeta">
<img src="docs/screenshots/05-queue-real.png" width="32%" alt="Cola de reproducción">
<img src="docs/screenshots/06-queue-song-tap-real.png" width="32%" alt="Reproducción al tocar una canción de la cola">
<img src="docs/screenshots/07-volume-control-real.png" width="32%" alt="Control de volumen">
</p>

## Features

<table>
<tr>
<td width="50%" valign="top">

**🎧 Listen**

- Queue you can reorder, with shuffle and repeat
- Lock screen, notification and headset controls
- Sleep timer

</td>
<td width="50%" valign="top">

**🔎 Browse**

- Songs, artists and albums
- Search, and sorting that is remembered
- Fast scrollbar for large libraries

</td>
</tr>
<tr>
<td width="50%" valign="top">

**🎨 Make it yours**

- Light and dark mode
- 38 accent colors
- Hide the folders you don't want to see

</td>
<td width="50%" valign="top">

**🔒 Private**

- No ads
- No internet permission
- No data collected, see the [privacy policy](PRIVACY_POLICY.md)

</td>
</tr>
</table>

## Screenshots

<p align="center">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="32%" alt="Song list">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="32%" alt="Player with seek bar and controls">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="32%" alt="Album grid">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="32%" alt="Song list in dark mode">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" width="32%" alt="Play queue">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" width="32%" alt="Sort options for albums">
</p>

<p align="center"><sub>The songs, artists and covers in these images are made up.</sub></p>

## Build it yourself

Open the `src` folder in Android Studio, or build from the command line with a JDK and the Android SDK installed:

```sh
git clone https://github.com/AP-Atul/music_player_lite.git
cd music_player_lite/src
./gradlew assembleDebug
```

The APK ends up in `app/build/outputs/apk/debug/`.

## Contributing

Found a bug or have an idea? [Open an issue](https://github.com/AP-Atul/music_player_lite/issues). Pull requests are welcome too.

## Credits

Inspired by [Music Player GO](https://github.com/enricocid/Music-Player-GO).

Released into the public domain under the [Unlicense](LICENSE).
