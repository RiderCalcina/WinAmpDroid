# ⚡ WinAmpDroid

<p align="center">
  <img src="WinAmpDroid.png" alt="WinAmpDroid Logo" width="180">
</p>

<p align="center">
  <b>El legendario reproductor de música de los años 2000, ahora en tu teléfono Android.</b><br>
  <i>Fiel pixel a pixel a Winamp 2.91, con soporte completo de skins, ecualizador de 10 bandas y visualizador Milkdrop 3D.</i>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Plataforma-Android%208.0+-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android Version">
  <img src="https://img.shields.io/badge/Versi%C3%B3n-1.1.3-blue?style=for-the-badge" alt="Version">
  <img src="https://img.shields.io/badge/Lenguaje-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
</p>

---

## ✨ ¿Por qué WinAmpDroid?

**WinAmpDroid** no es una página web envuelta ni un clon moderno genérico. Es una aplicación **100% nativa para Android** construida con **Kotlin**, **Jetpack Compose** y el motor de audio **AndroidX Media3**. 

Recrea con exactitud milimétrica la interfaz, los sonidos y la mística del reproductor de audio más querido de la historia, adaptado a la comodidad de las pantallas táctiles actuales.

---

## 🚀 Características Principales

* 📻 **Diseño Retro Clásico de 3 Ventanas Permanentes:**
  * **MainWindow:** Panel frontal con botones de reproducción, marquesina de texto bitmap, contador de tiempo digital y analizador de espectro de 19 bandas.
  * **EqualizerWindow:** Ecualizador analógico de 10 bandas con curva spline reactiva y control de preamplificador (Preamp), acoplado de forma fija a tamaño completo.
  * **PlaylistWindow:** Lista de canciones interactiva con búsqueda rápida, barra de desplazamiento táctil, seguimiento automático de la canción que suena y barra inferior con contadores en tiempo real (`LIVE / total` y minireloj `MM:SS`), extendiéndose verticalmente por el resto de la pantalla.
  * *Diseño fijo a prueba de toques accidentales:* Las ventanas se mantienen acopladas y expandidas de manera continua sin botones de cierre o minimización que interrumpan tu experiencia.
  * *Respuesta táctil fiel:* Efecto de botón presionado en controles de transporte (`PREV`, `PLAY`, `PAUSE`, `STOP`, `NEXT`, `EJECT`), `SHUFFLE`, `REPEAT`, ecualizador (`ON`, `AUTO`, `PRESETS`) y barra inferior de la playlist.
* 🎨 **Skins Clásicas y +65,000 Skins Online:**
  * Compatible con cualquier skin original de PC en formato `.wsz`.
  * **Skins Guardadas (Locales + Museum):** Tanto las skins `.wsz` importadas desde el teléfono como las descargadas desde el **Skin Museum** se almacenan permanentemente para intercambiarlas con un solo toque (o eliminarlas cuando quieras).
  * Renderizado *pixel-perfect* (`FilterQuality.None`) que elimina líneas y artefactos entre mosaicos en skins personalizadas.
* 🌌 **Visualizador MilkDrop 2 Real (Butterchurn WebGL 2):**
  * Motor auténtico de **MilkDrop 2** empaquetado 100% offline con presets clásicos y alimentación directa de la onda PCM real (`AndroidBridge`).
  * Modo pantalla completa inmersivo en vertical y horizontal con cambio automático o manual de presets (gesto swipe, toque o icono **`↻`**).
  * Optimización GPU móvil (resolución adaptativa hasta `800px`, malla `24×18`, recuperación automática ante `webglcontextlost`).
* 📊 **Analizador de Espectro FFT Real:**
  * 19 barras dinámicas sincronizadas exactamente con los altavoces de tu teléfono. Puedes alternar con un toque entre las **barras de frecuencia** y el **osciloscopio**.
* 🎚️ **13 Predefinidos Oficiales de Ecualización:**
  * Incluye los preajustes legendarios: *Rock, Techno, Full Bass, Pop, Classical, Club, Dance, Full Treble, Reggae, Ska, Soft, Vocal y Flat*.
  * Guarda tus propias curvas personalizadas con tu nombre favorito.
* 🎧 **Reproducción en Segundo Plano y Pantalla de Bloqueo:**
  * Tu música no se detiene al apagar la pantalla o cambiar de aplicación.
  * Notificación multimedia moderna con controles interactivos (Play, Pausa, Siguiente, Anterior).
* 🔄 **Modo Paisaje (Horizontal) Automático:**
  * Gira tu teléfono en horizontal para ver MilkDrop 2 panorámico ocupando toda la pantalla: los controles se muestran por **3 segundos** y se ocultan automáticamente (vuelven a aparecer al tocar la pantalla).
* 🔍 **Lupa Táctil Retro (Touch Loupe):**
  * Mantén presionado cualquier botón pequeño para ver una lente de aumento retro con el atajo de teclado original de PC.

---

## 🆕 Novedades de la versión 1.1.3

* **Efecto de botón presionado mejorado:** Feedback táctil con sprites originales y retención visual mínima en los controles principales, ecualizador y barra inferior de la playlist.
* **Centro de Control más claro:** Mayor contraste y legibilidad en las pestañas **PLAYLIST** y **SKINS**, iconos corregidos y menú de playlist simplificado (ordenar por título/artista, invertir orden, añadir canciones desde almacenamiento, restablecer lista y vaciar lista).
* **Barra inferior de la Playlist corregida:** Visor superior (`LIVE / total`) alineado sin recortes y minireloj inferior derecho sincronizado con el tiempo de reproducción (`MM:SS`).
* **Skins sin líneas ni artefactos:** Renderizado con `FilterQuality.None` en todos los sprites y recorte proporcional de bordes en `PLEDIT.BMP`.
* **Persistencia de skins locales `.wsz`:** Las skins cargadas desde el teléfono ahora se guardan automáticamente en la lista **SKINS GUARDADAS (LOCALES / MUSEUM)** sin duplicados (MD5).
* **Ventana Acerca de:** Versión dinámica (`v1.1.3`) debajo del nombre y frase en una sola fila.
* **MilkDrop 2 real (Butterchurn WebGL 2):** Reemplazo de los shaders fijos por presets auténticos de MilkDrop 2 offline (`butterchurn.min.js` + `butterchurnPresets.min.js`) conectados al flujo PCM real desde Kotlin.
* **Modo horizontal mejorado:** Corrección de carga de assets en paisaje, mayor altura útil de visualización (insets independientes superior/inferior), icono minimalista **`↻`** sin borde y auto-ocultado de controles a los 3 segundos.

---

## 📥 Cómo Instalar en tu Celular

1. Dirígete a la pestaña de **[Releases](../../releases)** de este repositorio (o toma el archivo `WinAmpDroid-v1.1.3.apk` generado en tu compilación local).
2. Descarga o transfiere el archivo **`WinAmpDroid-v1.1.3.apk`** a tu celular.
3. En tu teléfono Android, abre el archivo descargado y presiona **Instalar**. *(Si tu teléfono lo solicita, permite la instalación de fuentes desconocidas)*.
4. ¡Abre **WinAmpDroid**, carga tu música y disfruta del clásico sonido retro!

---

## 🎮 Gestos y Atajos Útiles

| Gesto / Acción | ¿Qué hace? |
| :--- | :--- |
| **Doble toque en el reloj digital (`00:00`) o en las barras** | Abre el visualizador **Milkdrop a pantalla completa**. |
| **Doble toque en una canción de la Playlist** | Inicia la reproducción inmediata del tema seleccionado. |
| **Toque sobre el Rayo de Winamp** | Abre la ventana de créditos y Acerca de. |
| **Girar el celular a horizontal** | Activa la pantalla panorámica Milkdrop. |
| **Pila de Ventanas Fijas** | MainWindow, Equalizer y Playlist están ancladas de forma continua a pantalla completa para evitar minimizaciones accidentales. |

---

## 📱 Requisitos del Sistema

* **Sistema Operativo:** Android 8.0 (Oreo) o superior (compatible con Android 9, 10, 11, 12, 13, 14, 15 y 16).
* **Formatos de Audio:** MP3, AAC, FLAC, WAV, OGG, M4A y emisiones de radio online (Icecast / Shoutcast).
* **Permisos requeridos:** Acceso a audio para leer tu biblioteca musical local y notificación para control en pantalla de bloqueo. **No requiere conexión obligatoria ni cuenta de usuario.**

---

## 🛠️ Para Desarrolladores

Si deseas compilar la aplicación por tu cuenta o contribuir al código:

1. Clona el repositorio:
   ```bash
   git clone https://github.com/RiderCalcina/WinAmpDroid.git
   ```
2. Ábrelo en **Android Studio Ladybug (o superior)** con **JDK 21**.
3. Compila el APK de prueba:
   ```bash
   ./gradlew assembleDebug
   ```

4. Genera el APK Release:
   ```bash
   ./gradlew assembleRelease
   ```

---

## 🙏 Créditos y Repositorios Utilizados

WinAmpDroid es posible gracias al trabajo de la comunidad de código abierto y a los siguientes proyectos:

* **[Butterchurn](https://github.com/jberg/butterchurn)** (`v2.6.7`) — Motor real de **MilkDrop 2** en JavaScript / WebGL 2 integrado de forma offline para las visualizaciones psicodélicas.
* **[Butterchurn Presets](https://github.com/jberg/butterchurn-presets)** (`v2.4.7`) — Colección clásica de presets `.milk` convertidos para MilkDrop 2.
* **[Webamp & Winamp Skin Museum](https://github.com/captbaritone/webamp)** — Especificaciones clásicas de skins `.wsz` y catálogo online de +65,000 skins en [skins.webamp.org](https://skins.webamp.org).
* **[AndroidX Media3 (ExoPlayer & Session)](https://github.com/androidx/media)** — Motor de reproducción de audio, streaming Icecast/Shoutcast y controles multimedia en segundo plano.
* **[AndroidX / Jetpack Compose & Material 3](https://github.com/androidx/androidx)** — Framework de interfaz nativa moderna para Android.
* **[Coil](https://github.com/coil-kt/coil)** — Carga eficiente de capturas de pantalla en el explorador del Winamp Skin Museum.
* **[Gson](https://github.com/google/gson)** — Persistencia en JSON de playlists, presets personalizados y skins guardadas.
* **[Kotlin Coroutines](https://github.com/Kotlin/kotlinx.coroutines)** — Procesamiento asíncrono de audio, escaneo de archivos y descarga de skins.

---

<p align="center">
  <i>WinAmpDroid es un proyecto tributo desarrollado con pasión por y para los amantes de la era dorada de la música digital.</i><br>
  <b>It really whips the llama's ass! 🦙⚡</b>
</p>
