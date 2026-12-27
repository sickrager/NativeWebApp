
# CHANGELOG (español)

Este documento contiene las novedades del release actual en español. Historia completa (inglés): changelog.md

## Version 1.17.8

- Corrección: cuando la prueba nativa de pulsación devuelve UNKNOWN_TYPE, se añade un mecanismo DOM alternativo limitado para la pulsación larga de imágenes; solo se consideran el elemento alcanzado visualmente y sus imágenes descendientes con un rectángulo visible que contiene el punto táctil, y solo se aceptan URL HTTP(S); la detección nativa de imágenes y las descargas de PDF y blob: existentes no cambian, y el efecto real aún debe confirmarse en el dispositivo (refs #389)

## Version 1.17.7

- Cambio: se amplía el diagnóstico DOM para la opción «Guardar imagen» que falta con la pila de elementos, la URL de la página y una medición adicional al iniciar el toque; el resultado inicial se almacena temporalmente hasta que se abre el menú, el comportamiento del menú y de las descargas no cambia y la causa real en el dispositivo aún debe confirmarse (refs #389)

## Version 1.17.6

- Cambio: se añade diagnóstico DOM para la opción «Guardar imagen» que falta; la posición táctil, la cadena de elementos y los candidatos de imagen se registran en el registro de diagnóstico opcional sin cambiar el comportamiento del menú ni de las descargas; la causa real en el dispositivo aún debe confirmarse (refs #389)

## Version 1.17.5

- Cambio: se añade diagnóstico para la opción «Guardar imagen» que falta y se rechazan las URL de imagen vacías; la causa real en el dispositivo aún debe confirmarse con los datos HitTest registrados (refs #389)
- Cambio: se añade diagnóstico del viewport y se evita aplicar dos veces los insets de ventana ya procesados; la causa y el efecto reales en el dispositivo todavía deben confirmarse (refs #390)

## Version 1.17.4

- Novedad: Los ajustes del bloqueador de anuncios ahora ofrecen el botón «Actualizar lista de filtros». Descarga de inmediato todas las listas de filtros configuradas, muestra el progreso, el éxito o el error y se desactiva durante la actualización (refs #385)

## Version 1.17.3

- Corrección: El registro de cambios integrado ahora acepta ambos prefijos de viñeta utilizados en los archivos de idiomas; las secciones 1.17.1 y 1.17.2 vuelven a mostrar sus entradas y el historial anterior sigue siendo legible (refs #381)

## Version 1.17.2

- Nuevo: los ajustes globales de las apps web ahora ofrecen una sandbox predeterminada para las apps web nuevas. El valor se aplica una sola vez al crearlas; las apps web existentes no se modifican y los interruptores por app y de la barra de herramientas conservan su comportamiento (refs #377)

## Version 1.17.1

- Nuevo: el interruptor de sandbox vuelve a estar disponible por web app y de forma global en la barra de herramientas. Las web apps aisladas conservan su propio perfil de WebView; al desactivar el aislamiento con confirmación se utiliza el perfil predeterminado compartido sin eliminar los datos de perfil existentes (refs #360, refs #372)
- Corrección: los titulares de las noticias ahora usan tamaños de fuente adaptables y división manual de palabras, lo que evita saltos dentro de las palabras sin un guion visible; también se corrige la errata alemana del texto del EULA (refs #367)

## Version 1.17.0

* Cambio: las web apps ahora usan perfiles de WebView separados mediante AndroidX Multi-Profile en lugar de la sandbox de procesos anterior. Como esta actualización inicia cada web app con un perfil nuevo, las cookies y los datos de los sitios deben reconstruirse una sola vez, por lo que puede que tenga que iniciar sesión de nuevo. Los ajustes de sus web apps se conservan (refs #246)

## Version 1.16.7

* Corrección: al restaurar aplicaciones web desde una copia de seguridad completa ahora se conserva el estado de sandbox; las aplicaciones con sandbox reciben un ID de contenedor nuevo en lugar de reutilizar el importado, y las aplicaciones sin sandbox reciben NO_CONTAINER (refs #357)
* Cambio: se han eliminado el gesto experimental con tres dedos, su interruptor y todas las rutas de código asociadas; la navegación horizontal con dos dedos y el deslizar hacia abajo con un dedo para actualizar permanecen sin cambios (refs #355)

## Version 1.16.6

* Corrección: WebView ahora recibe el flujo táctil completo; los ID estables de puntero, la dominancia de dirección y la supresión de pellizco evitan navegaciones hacia atrás erróneas y acciones de gestos duplicadas, mientras se mantiene la navegación horizontal con dos y tres dedos (refs #351)
* Cambio: la recarga vertical con dos dedos se sustituye por deslizar hacia abajo con un dedo en la parte superior de la página mediante el ajuste de recarga existente; los botones de zoom visibles se ocultan y el indicador de actualización termina al completar la página, ante errores del marco principal y al llegar al 100 % (refs #351)

## Version 1.16.5

* Corrección: la distribución persistente de toques sigue instalada cuando se sustituye el listener táctil externo de WebView, por lo que la navegación y la recarga con dos dedos también funcionan con los controles de zoom visibles; los umbrales, direcciones, decisiones de consumo, navegación, recarga y displayZoomControls no cambian (refs #343)

## Version 1.16.4

* Cambio: versión de diagnóstico para seguir los eventos táctiles desde el procesamiento de la actividad a través de contenedores, WebViews, listener y auxiliar de gestos hasta la ejecución de acciones y la carga de páginas; los ID de gesto, números de secuencia, datos de punteros y resúmenes limitados de movimientos se registran por proceso sin cambiar el comportamiento de los gestos (refs #339, refs #331, refs #341)

## Version 1.16.3

* Cambio: versión de diagnóstico para delimitar la transmisión de eventos táctiles en el problema informado con los gestos multitáctiles; ahora se registran los eventos de la actividad y del listener, el foco de la ventana y la visibilidad de la vista, se elimina el registro rutinario de carga de datos y se sincronizan las escrituras concurrentes sin cambiar el comportamiento de los gestos (refs #331, refs #336)

## Version 1.16.2

* Cambio: versión de diagnóstico para el problema informado con los gestos multitáctiles; los eventos táctiles, las decisiones de los gestos y las acciones ejecutadas ahora se registran en el registro de diagnóstico opcional sin cambiar el comportamiento (refs #331)

## Version 1.16.1

* Corrección: Los changelogs localizados dentro de la aplicación seguían mostrando la versión anterior tras v1.16.0; los archivos de idioma ahora se mantienen en la raíz del repositorio y los empaqueta la CI, de modo que cada idioma vuelve a mostrar la sección actual (fixes #321)
* Cambio: El análisis estático de código con Detekt y Android Lint ahora se ejecuta en CI con líneas base congeladas; los nuevos hallazgos fallan la compilación y los existentes quedan registrados en los archivos de línea base (refs #324)
* Cambio: La lógica de decisión de la pantalla WebView ahora está cubierta por pruebas herméticas para sandbox y contenedores, gestos multitáctiles e insets de ventana; la lógica se extrajo a helpers comprobables sin cambios de comportamiento (refs #249)

## Version 1.16.0

* Nuevo: copia de seguridad completa cifrada: todas las aplicaciones web, incluidos sus ajustes y su orden, más los ajustes globales se pueden exportar a un único archivo protegido con contraseña e importar en el mismo u otro dispositivo; la clave se deriva con Argon2id, el archivo se cifra con AES-256-GCM, las aplicaciones web importadas siempre se crean como entradas nuevas y conservan su dirección original (resolves #273)
* Nuevo: recordatorios de copia de seguridad: cuando la última exportación de la copia de seguridad completa tiene más de 30 días, la aplicación muestra un aviso discreto para crear una nueva copia cifrada; el recordatorio se puede desactivar permanentemente en los ajustes y los datos nunca salen del dispositivo (resolves #262)

## Version 1.15.6

* Cambio: reestructuración interna de la pantalla WebView: la gestión de descargas, el diálogo de aviso SSL y las retrollamadas del WebView están ahora en módulos separados; el comportamiento y la interfaz no cambian (refs #268)
* Cambio: se eliminaron las referencias restantes al nombre del proyecto original de las noticias de la aplicación, los archivos README, los changelogs y el título de compartir de los ajustes (resolves #308)

## Version 1.15.5

* Corrección: la cuadrícula de mosaicos ya no salta de forma visible entre distintos números de columnas al desplazarse ni durante las capturas de desplazamiento del sistema; el número provisional de columnas ahora se estima a partir del ancho de la ventana en lugar de partir de cero, se ignoran los anchos de lista no establecidos y cada cambio real de columnas se registra en el protocolo de diagnóstico (corrige el hallazgo de la nueva prueba de dispositivo de la corrección de cuadrícula de v1.15.4, refs #260)

## Version 1.15.4

* Corrección: en pantallas expandidas (desde 840 dp, p. ej. tabletas y plegables en horizontal), la cuadrícula de mosaicos del panel de lista del modo de dos paneles ahora calcula su número de columnas según el ancho propio del panel en lugar del ancho completo de la pantalla; antes los mosaicos se comprimían en demasiadas columnas estrechas, de modo que las imágenes ya no eran reconocibles y los títulos quedaban truncados (corrige la regresión detectada en la prueba de dispositivo de v1.15.3, refs #260)

## Version 1.15.3

* Cambio: la aplicación ya no bloquea la orientación de la pantalla en vertical; en teléfonos, tabletas y plegables sigue la orientación del dispositivo, y girar la pantalla conserva la sesión de la aplicación web porque los cambios de orientación se gestionan sin reiniciar la actividad (resolves #263)
* Corrección: las descargas de URLs blob: ahora se completan; antes fallaban silenciosamente porque el DownloadManager del sistema no puede obtener URLs blob internas del navegador. El blob se lee dentro de la página mediante JavaScript y se guarda en Descargas; los archivos de más de 64 MB se rechazan y se muestra un aviso cuando JavaScript está desactivado para la aplicación web (resolves #265)
* Nuevo: diseño de dos paneles en pantallas ampliadas (840dp o más, p. ej. tabletas y plegables en horizontal): los mosaicos permanecen a la izquierda, deslizar un mosaico hacia la derecha abre sus ajustes en el panel derecho, y tocarlo sigue abriendo la aplicación web; en pantallas más pequeñas la aplicación mantiene su diseño de un solo panel sin cambios (resolves #260)

## Version 1.15.2

* Nuevo: cuando el contenido principal de una página no se puede cargar (por ejemplo sin conexión), la aplicación muestra una página de error localizada con un botón para reintentar en lugar de una página vacía; los errores de subrecursos se ignoran (resolves #264)
* Nuevo: los favicons se almacenan en caché durante siete días; el icono en caché aparece al instante, una actualización fallida conserva el anterior y al desactivar una aplicación web se borra su caché (resolves #250)
* Nuevo: la sesión de una aplicación web se restaura cuando Android ha terminado el proceso en segundo plano; la página continúa donde se quedó, un inicio en frío sigue abriendo la dirección base (resolves #247)
* Cambio: TalkBack: el botón de añadir, la navegación hacia atrás y los iconos de las aplicaciones web anuncian etiquetas localizadas, el icono nombra la aplicación web y los botones de búsqueda en la página cumplen el mínimo de 48dp (resolves #251)
* Cambio: refuerzo de CI: una publicación requiere una etiqueta libre, una sección de registro de cambios completa y una incidencia de publicación abierta; cada ejecución verifica la paridad de claves, marcadores y CDATA de los archivos de traducción (resolves #283)

## Version 1.15.1

* Nuevo: una URL compartida desde otra aplicación mediante el menú de compartir de Android abre el diálogo de añadir sitio web con la URL ya rellenada (resolves #266)
* Nuevo: comprobación discreta de actualizaciones en la página de información; una vez al día la aplicación consulta la API pública de GitHub y muestra un aviso cuando hay una versión más reciente disponible (resolves #248)
* Corrección: abrir un PDF sin un visor de PDF instalado ya no provoca un cierre inesperado; un mensaje indica el visor que falta (resolves #267)
* Cambio: el registro de diagnóstico ya no registra el valor heredado sin sentido maxID (resolves #259)

## Version 1.15.0

* Cambio: la pantalla de bibliotecas usadas se basa en AboutLibraries 15.3.0 con una interfaz moderna de Compose (modo oscuro y búsqueda integrada) (resolves #153)
* Corrección: la lista de preajustes de agente de usuario ya no muestra varias veces entradas visualmente idénticas (resolves #269)
* Cambio: la página Acerca de indica que la pantalla de bibliotecas usadas solo está disponible en inglés (resolves #239)

## Version 1.14.1

* Corrección: el diálogo de novedades se muestra de nuevo tras una actualización; el umbral obsoleto del código de versión nunca se activaba con códigos secuenciales (resolves #235)
* Corrección: el registro de cambios de la aplicación se muestra en el idioma de la aplicación; la sección del release actual está traducida, el historial anterior permanece en inglés (resolves #236)
* Corrección: la entrada de política de privacidad de la página Acerca de abre el archivo localizado del idioma de la aplicación (resolves #237)
* Corrección: la barra de la pantalla principal muestra el icono en color de la aplicación en lugar de la variante blanca (resolves #238)

## Version 1.14.0

* Nuevo: el idioma de la aplicación se puede elegir en los ajustes; doce idiomas más el predeterminado del sistema, aplicado al instante (resolves #223)
* Nuevo: la página Acerca de se muestra en el idioma seleccionado (refs #172)
* Nuevo: el diálogo de novedades está disponible en diez idiomas más; la sección del release actual aparece traducida, las novedades antiguas permanecen en inglés (refs #172)
* Nuevo: las descripciones de la tienda (título, texto corto y completo) están disponibles en trece idiomas (resolves #211)
* Nuevo: el README y la política de privacidad están disponibles en GitHub en doce idiomas (refs #213)
* Cambio: todas las imágenes de marca se generan a partir de un único logotipo nuevo; los recursos y nombres antiguos de native_alpha se han eliminado por completo (refs #210)
* Corrección: los párrafos introductorios del README base en inglés vuelven a estar en inglés (refs #227)

## Version 1.13.0

* Feature: the app interface is now fully translated into twelve languages (German, English (en-GB), Spanish (incl. es-AR overrides), Italian, Brazilian Portuguese, Hungarian, Slovenian, Croatian, Slovak, Czech, French and Ukrainian); missing keys fall back to the base language (refs #172, #215)
* Change: the privacy policy now names only an email address and the GitHub repository as contact (no postal data) and documents both favicon services the host name is sent to (DuckDuckGo icon service and Google favicon service) (refs #214)

## Version 1.12.2

* Fix: favicons now also load for sites where every previous fetch path fails (no DuckDuckGo icon entry, unreachable /favicon.ico, bot protection), through a fourth fallback that fetches the largest available icon from the Google favicon service as PNG (resolves #195)
* Change: failed favicon fetches now record their cause (exception class and message per fetch path) in the diagnostic log, so field reports show why a path failed (refs #196)

## Version 1.12.1

* Fix: crash when swiping to delete a web app (introduced in v1.12.0): the swipe handler now reports the removal as handled, so the list library no longer removes the outdated position itself; deleting the last tile no longer crashes and middle positions remove the correct entry (resolves #192)
* Fix: favicons delivered as ICO containers now work: the largest embedded PNG is extracted and stored, so the DuckDuckGo icon-service fallback and many /favicon.ico files succeed instead of failing silently (resolves #195)

## Version 1.12.0

* Feature: optional diagnostic log on the About page (off by default): timestamps data manager saves/loads, swipe deletions, add-dialog results and favicon fetch paths, bounded to the last 64 KB and shareable like the crash log (resolves #196)
* Fix: favicon downloads now require decodable image data; bot-protection HTML answers or undecodable .ico files no longer stop the fallback chain, so sites behind bot protection get at least the icon-service fallback (resolves #195)

## Version 1.11.0

* Change: dependency cleanup (refs #153): the unmaintained Hasher JitPack library is replaced by an in-house SHA-256 helper with an identical output format, so existing backups remain restorable; the unmaintained easypermissions library is replaced by in-house permission handling in the web view (behaviour unchanged)
* Change: process-phoenix 2.1.2 -> 3.0.0 (API unchanged) and androidx.biometric 1.1.0 -> 1.4.0; the biometric support check now uses the same authenticators set as the prompt
* Fix: the changelog is now available in-app from the About page, rendered from the repository changelog
* Fix: deleting a web app via the swipe gesture works again in every sorting mode; the entry is removed from the list immediately and stays deleted after an app restart (resolves #192)

## Version 1.10.4

* Fix: duplicate entries on the used-libraries screen are now merged into a single card. The previous configuration only linked duplicates internally, while the screen still rendered one card per artifact; entries with the same group and title are now genuinely merged (refs #175)

## Version 1.10.3

* Fix: the used-libraries list is reduced to the release runtime dependencies; test and build-only libraries (e.g. the two Mockito variants, Espresso, Robolectric) are no longer listed, duplicate entries are merged and platform/BOM entries are excluded. All licensed runtime libraries remain fully listed (resolves #175)
* Fix: the web app titles in the app drawer are no longer clipped at the bottom of the tile; the drag handle is now an overlay in the top right corner instead of consuming vertical space (resolves #176)

## Version 1.10.2

* Fix: the used-libraries screen opened but stayed empty. Since AboutLibraries 12.x the Gradle plugin no longer hooks the JSON generation into the Android build automatically, so the libraries definition file was missing from the APK; the .android plugin only exists for newer, Compose-only versions. The CI workflow now generates aboutlibraries.json (res/raw) before every build (resolves #155)

## Version 1.10.1

* Fix: the used-libraries screen crashed with a NoSuchFieldError since v1.9.1: Material 1.14.0 removed the colorControlNormal attribute from its generated R class while AboutLibraries' view UI still references it at runtime. The v1.9.4 nonTransitiveRClass fix did not address this root cause, as the missing field lives in the Material library's own R class. Material Components is pinned back to 1.12.0, the last verified working version (resolves #155)

## Version 1.10.0

* Feature: the user agent presets are refreshed automatically once a day directly in the app from whatismybrowser.com and cover more browsers (Opera, Vivaldi on all platforms, Yandex Browser, Brave); the selection is grouped by browser and platform with two-line entries and a trailing custom entry for manual input. Bundled presets remain as the offline fallback; a failed refresh never clears the list (resolves #140)
* Refactor: the product flavours (standard, extended, extendedGithub) are removed; the app is built as a single variant with the unchanged applicationId com.sickrager.nativewebapp, so existing installations update in place; all settings sections are always visible now and the dark mode flavour gate is gone (resolves #142)
* Tests: the former live-website favicon tests are replaced by hermetic fixture tests via network seams and CI runs the full unit test suite on every pull request (JDK 21). This uncovered and fixed a bug where meta-refresh redirects kept the trailing quote of the target URL and therefore failed (resolves #163)

## Version 1.9.4

* Fix: the used-libraries screen no longer crashes with a NoSuchFieldError on colorControlNormal. The crash report introduced in v1.9.3 identified the root cause: AboutLibraries' view UI resolves com.google.android.material.R$attr.colorControlNormal at runtime, which no longer exists under the AGP default of non-transitive R classes. android.nonTransitiveRClass=false restores transitive R classes; the long-term fix is the Compose-based AboutLibraries of #153 (resolves #155)

## Version 1.9.3

* Diagnostics: every uncaught crash is now persisted with timestamp and stacktrace to a private log file and can be shared from the About screen ("Send crash log") without adb; the system crash dialog remains unchanged (diagnostics for #155, resolves #159)

## Version 1.9.2

* Fix: the used-libraries screen crashed on opening. AboutLibraries is updated to 12.2.4 (app library and root plugin), the last release that still provides the view-based UI; the 13.x Compose-only jump remains a separate item of #153. A debug log in the click path (tag "NativeWebApp", adb logcat -s NativeWebApp) captures the cause if the crash persists (resolves #155)

## Version 1.9.1

* Dependencies updated to the current stable versions (resolves part of #153): gson 2.11.0 to 2.15.0, material 1.12.0 to 1.14.0, navigation 2.8.9 to 2.9.8, work-runtime 2.10.0 to 2.12.0, robolectric 4.14.1 to 4.18.1, mockito 5.17.0 to 5.25.0. The major version jumps (biometric, aboutlibraries, process-phoenix) are deliberately not part of this release and remain separate items of #153

## Version 1.9.0

* Feature: the web app list can now be sorted via the app menu: manual order (drag and drop), by name A-Z and Z-A with locale-aware collation, or by creation age newest first and oldest first. The drag handle is hidden in computed sorting modes, the selected mode is persisted globally, and the manual order is restored when switching back. Existing web apps receive the migration date as creation date (resolves #147)

## Version 1.8.1

* Namespace cleanup: the code namespace is now com.sickrager.nativewebapp instead of the original code namespace; all sources, tests, the manifest and the sandbox generator were moved accordingly. The applicationId, the sandbox process names and the stored preferences are unchanged, so existing installations update in place with all web apps, sandboxes and settings preserved. Copyright and license notices of the original project remain untouched (resolves #141)

## Version 1.8.0

* Publication metadata: the privacy policy now carries the contact data of the fork maintainer (Christian Neuherz, Graz) instead of the original project; the release workflow marks every published release as LATEST unless it is a beta; version bump to 1.8.0 concludes the Android 16 compatibility series (resolves #145)

## Version 1.7.19

* Cleanup of deprecated APIs without behaviour change: windowOptOutEdgeToEdgeEnforcement (no effect since Android 16) and statusBarColor (deprecated since API 35) removed from the theme, and the dead systemUiVisibility save/restore in the video fullscreen path removed from the WebViewActivity (resolves #137, resolves #138, resolves #139)

## Version 1.7.18

* Fix: under enforced edge-to-edge the system bar insets are now applied as padding on all remaining screens; the toolbar on the settings screens sits below the status bar again and the floating action button on the main screen sits above the navigation bar; the keyboard never covers input fields (resolves #135)

## Version 1.7.17

* Fix for the back gesture: android:enableOnBackInvokedCallback is now set in the manifest, so androidx registers the OnBackPressedDispatcher bridge with the OnBackInvoked API; the system back swipe therefore reaches the back handling again instead of finishing the activity (resolves #133)

## Version 1.7.16

* Fix: the back swipe gesture now navigates back in the page history again; the back handling was moved from the deprecated Activity.onBackPressed to the OnBackPressedDispatcher, because on Android 16+ (targetSdk 36+) the deprecated method is no longer invoked and the system closed the app instead (resolves #131)

## Version 1.7.15

* Fix for the fullscreen fix: under enforced edge-to-edge (Android 15+) the system bar insets are now applied as padding on the content view, so with fullscreen disabled the page is laid out inside the status and navigation bars and the keyboard never covers inputs (resolves #129)

## Version 1.7.14

* Fix: the per-web-app fullscreen switch now works as expected; with fullscreen disabled the status bar and navigation bar are always visible and the page no longer draws behind them under enforced edge-to-edge (resolves #127)

## Version 1.7.13

* App drawer: a short tap on the favicon now opens the web app as well, not only the title (resolves #125)

## Version 1.7.12

* Audit follow-ups (findings 4 to 7): exact host comparison when opening URLs externally, mailto links now open via ACTION_SENDTO, download file names from Content-Disposition are decoded and sanitised against path traversal, and the privacy policy documents the favicon retrieval including the DuckDuckGo icon service fallback (resolves #123)

## Version 1.7.11

* The web app list is now displayed as an app drawer: a responsive grid with at least two tiles per row, each tile showing the favicon and the title; swipe actions, tap-to-open and the long-press favicon refresh remain unchanged (resolves #121)

## Version 1.7.10

* Security hardening (audit finding 3): the web app list (URLs and per-web-app settings, SharedPreferences WEBSITEDATA) is excluded from ADB and cloud backups via explicit backup rules, so it can no longer be extracted from a backup (resolves #116)

## Version 1.7.9

* Security hardening (audit finding 2): WebView file access is now disabled unless the web app itself is a file:// target; the bundled error pages are served over the androidx WebViewAssetLoader instead of file:// URLs, so web content can no longer reach local files through the file scheme (resolves #115)
* Fixed a build error in the WebViewAssetLoader integration: the asset domain constant is DEFAULT_DOMAIN in the current androidx.webkit version (resolves #115)

## Version 1.7.8

* Security hardening (audit finding 1): the cleartext decision is now made explicitly and centrally in a network security config; mixed content is blocked by default and only relaxed for web apps whose user explicitly consented to HTTP (resolves #114)

## Version 1.7.7

* The user agent presets now carry readable labels with the browser version, e.g. "Chrome 158 (Linux)" or "Firefox 162 (macOS)", and a verified Vivaldi 8.1 (Windows) preset was added (source: whatismybrowser.com) (resolves #111)

## Version 1.7.6

* Favicons that are smaller than the display size are scaled up proportionally and center-cropped, so tiny icons no longer appear small in the web app list (resolves #107)

## Version 1.7.5

* Documentation overhaul: README, in-app About page and release notes now describe the app accurately; removed references to a Plus version, documented the APK download via the GitHub Releases page, updated version badges to Android 17 / API level 37, removed the unused NativeWebApp + string resource (resolves #103)
* Fixed a build error caused by the removed NativeWebApp + string resource: the toolbar now always uses the plain app name, as there is only one version of the app (resolves #106)
* Removed the leftover Spanish definition of the NativeWebApp + string resource, which broke the release build (fatal lint error ExtraTranslation, resolves #106)

## Version 1.7.4

* Favicon download with fallback chain for sites that do not serve an icon directly (e.g. facebook.com, hofer.at, geizhals.at): direct /favicon.ico download and the DuckDuckGo icon service are tried as fallbacks (resolves #102)

## Version 1.7.3

* The favicon of a web app in the list can be re-downloaded via a long press on its title (resolves #98)

## Version 1.7.2

* New web apps are now created with the sandbox enabled by default; existing web apps remain unchanged (resolves #97)

## Version 1.7.1

* New in the web app settings: the custom user agent field offers a selection of current browser user agent strings for Chrome, Edge, Firefox and Safari on desktop and mobile platforms, sourced from whatismybrowser.com (resolves #96)

## Version 1.7.0

* Final release of the Kotlin migration: all classes converted to Kotlin across the beta series 1.7.0.1-beta to 1.7.0.4-beta (progresses #32)

## Version 1.7.0.4-beta

* Kotlin migration stage 4 (final): WebViewActivity converted to Kotlin; the build-time sandbox copy generator (createWebViewclassN) now derives the eight container activity copies from the Kotlin source; with this stage the codebase is fully Kotlin and the final 1.7.0 release can follow; no user-facing changes (progresses #32)

## Version 1.7.0.3-beta

* Kotlin migration stage 3: ShortcutDialogFragment converted to Kotlin with identical public APIs; no user-facing changes (progresses #32)

## Version 1.7.0.2-beta

* Kotlin migration stage 2: DataManager converted to Kotlin with identical public APIs (properties surface as the same Java getters/setters); no user-facing changes (progresses #32)

## Version 1.7.0.1-beta

* Start of the Kotlin migration beta series (1.7.0.x-beta): eight utility and model classes converted to Kotlin with identical public APIs; no user-facing changes; the goal is a fully Kotlin codebase at 1.7.0 (progresses #32)

## Version 1.6.4

* Material You: wallpaper-based dynamic color on Android 12+ with the existing palette as fallback; the open-source libraries screen now uses the app's Material 3 theme; the status bar color follows the active theme instead of a fixed signature color (resolves #31)
* Rebranding cleanup: the update-news dialog and the error pages now show the new app logo instead of the outdated logo of the original project; news dialog version heading corrected and extended (resolves #68)

## Version 1.6.3

* The app now requires Android 17 (API level 37): minSdk raised from 28, compile and target SDK raised to 37; build toolchain migrated to Android Gradle Plugin 9.5.3 and Gradle 9.9.3 (required for API 37): built-in Kotlin replaces the Kotlin plugin, removed options dropped by AGP 9, resource-ID switch statements converted to if/else
* Removed obsolete version branches: pre-Android-10 storage-permission flow for downloads (the DownloadManager needs no storage permission), pre-R system bar code, pre-Q checks in the dark-mode helper and the popup menu; removed the now unused WRITE/READ_EXTERNAL_STORAGE permissions (resolves #30)

## Version 1.6.2

* Web app list: every entry now shows the website favicon, fetched directly from the site (jsoup, /favicon.ico fallback) and cached on disk; a colored letter avatar is displayed as fallback (resolves #40)

## Version 1.6.1

* New app icon: abstract geometric mark in violet tones on a light violet background (adaptive launcher icon, shortcut icon and launch screen logo)
* App accent color changed from red to violet (#8E24AA): the complete Material 3 palette (light and dark theme, medium and high contrast variants), the status bar color and the shortcut backgrounds were recolored; error, swipe-action and neutral greys are unchanged (resolves #29)

## Version 1.6.0
First stable release of NativeWebApp, summarizing all changes since v1.5.2 of the original project:

* Project renamed to NativeWebApp (new application ID com.sickrager.nativewebapp, installable alongside the original); About screen, launcher and news pages now reflect the fork
* Vendored adblock-client module with 16 KB page-size alignment (NDK 28): installation on modern 16 KB devices
* Robust adblock initialization: a failing engine no longer crashes the app at launch or when opening web apps
* Fixed the launch crash of web apps introduced by the application-ID change (activities are resolved via the Java package name)
* Fixed crashes: biometric access toggle, image/download saving, long-tap context menu, settings save screen, sandbox restart loops
* Context menu: image saving and a find-in-page search bar with match navigation and counting
* Security: Safe Browsing is enabled by default with a per-web-app switch; the SSL error dialog names the affected page
* Passkeys (WebAuthn) enabled through the native androidx.webkit Credential Manager integration; explicit WebView autofill for password managers
* Dependency updates: jsoup 1.24.1, androidx.webkit 1.14.0
* Continuous APK builds via GitHub Actions with a stable signing key (debug APKs install as updates); releases are published on the GitHub Releases page

Wichtiger Hinweis: NativeWebApp ist ein Hobbyprojekt. Die Software wird ohne Garantie und ohne Gewährleistung bereitgestellt (GPL-3.0); die APKs sind mit einem selbst erzeugten, nicht offiziellen Signaturzertifikat signiert.


## Version 1.5.17
* Passkeys (WebAuthn) are now enabled in the WebView through the native androidx.webkit Credential Manager integration, in browser mode so requests are made for the loaded websites (resolves #8, upstream issue #204)
* Both WebViews now explicitly participate in autofill, improving URL-based suggestions from password managers such as Bitwarden (resolves #8, upstream #121)
* androidx.webkit updated from 1.13.0 to 1.14.0

## Version 1.5.16
* Fixed the build failure of 1.5.15: the new find-in-page vector drawables contained only the path data instead of the complete vector XML

## Version 1.5.15
* New "Find in page" feature: the web view context menu offers a search bar with match navigation (previous/next), live match counting and highlighting via the WebView find API (resolves #7, upstream issue #155)

## Version 1.5.14
* Updated jsoup from 1.14.1 (2021) to 1.24.1, pulling in several years of security and robustness fixes for favicon and metadata retrieval; jsoup is used for icon/title fetching and PWA manifest parsing (resolves #6, upstream issue #161)

## Version 1.5.13
* Safe Browsing is no longer globally disabled: it is enabled by default and can be switched per web app in the expert settings (resolves #5, upstream issue #229)
* The SSL error dialog now names the affected page explicitly, so the warning is no longer mistaken for a certificate problem of the app itself (resolves #5, upstream #37/#43)

## Version 1.5.12
* CI now generates and commits a stable debug signing key on the first build; all subsequent debug APKs are signed identically and can be installed as updates over an existing installation (resolves #17)

## Version 1.5.11
* Fixed sandbox crashes and restart loops: web apps with sandbox enabled but without a valid container id (e.g. inherited from the global web app template) now run without sandbox instead of restarting endlessly or crashing (resolves #18)
* Hardened SandboxManager: container and sandbox ids are validated before array access, and a missing web app during unregistration no longer crashes
* The global web app template can no longer advertise sandbox usage to inheriting web apps

## Version 1.5.10
* Fixed a regression from 1.5.9 where the context menu was never shown again after its first use (the popup menu reference was never reset)
* Added a "Save image" entry to the context menu when the long press hit an image; the download logic was extracted from the DownloadListener and is reused for image saving (resolves #19)
* Cookie header is only added to download requests when cookies exist for the URL

## Version 1.5.9
* Fixed crashes when saving images and downloads: aborting the download when the URL cannot be parsed instead of crashing on a null request, plus a null-safe MIME type check (resolves #3, upstream issue #109)
* Fixed crashes when long-pressing: the context menu now resolves menu items by ID with null checks instead of fixed index positions, and guards against a missing anchor view (resolves #3, upstream issue #115)
* Fixed crashes on the settings save screen: null-safe handling of app tasks and running app processes when closing web apps and killing sandbox processes (resolves #3, upstream issue #105)

## Version 1.5.8
* Fixed a compilation error in the biometric switch refactoring of 1.5.7 (self-referencing listener variable)

## Version 1.5.7
* Reimplemented the biometric access restriction toggle in the activity layer: the switch no longer races between data-binding listener and BiometricPrompt callback, fixing the crash when toggling it (resolves #1, upstream issue #230)

## Version 1.5.6
* Adblock diagnostics in the web view context menu now show the last filter list update time instead of the misleading "has downloaded" flag

## Version 1.5.5
* Updated in-app news pages (de/en) to reflect the NativeWebApp fork, new application ID, 16 KB page-size support and robust adblock initialization

## Version 1.5.4
* Robust adblock engine initialization: a failing or missing adblock engine no longer crashes the app at launch or when opening web apps; the app falls back to the plain WebView (resolves #2, upstream issue #180)

## Version 1.5.3
* Project renamed to NativeWebApp; About screen, privacy policy link and GitHub references now point to sickrager/NativeWebApp
* Vendored adblock-client module with 16 KB page-size alignment (NDK 28), fixing installation on 16 KB devices (resolves #4)
* Continuous APK builds via GitHub Actions

## Version 0.85.1
* Fixed an issue where the app could not restore a backup properly
* Fixed an issue where an unavailable favicon led to a crash during favicon retrieval 
## Version 0.85
* Custom icons supported
* Progress bar indicating reload added
* Custom user-agent option added
* Periodical page refresh option added
* Several minor fixes, e.g., new LibAdblockWebView version (causing a larger APK size)

## Version 0.84
* Web App label on mainscreen can be changed by user
* File downloads are supported
* Location access is supported (experimental)

## Version 0.83
* Multiple Web Apps will be kept open in background (similar to opened tabs in a mobile browser). This behaviour is limited by system settings and your device's RAM.
* Backup & Restore of NativeWebApp settings + Web Apps
* Refined "Go Back" behaviour to get back to NativeWebApp Main Screen from an openend Web App.
* New multi-touch gesture (two-finger down) to reload page.
 
## Version 0.82.1
* Removed Google Play Services dependency for displaying used open-source libraries to comply with F-Droid policy

## Version 0.82
* HTTP connection handling: Added an option "Allow HTTP" on Web App level. Upon establishing a HTTP connection for the first time, the user gets a prompt and can decide to allow HTTP within the currently opened Web App (i.e., the user will not get prompted again).
* SSL error handling: Alert dialog is shown, the user is advised to leave.
* Data savings: Added options to send "Save-data" HTTP header and to block the loading of images.
* Redesigned and restructured the Web App Settings + Global Settings page.
* Added PayPal donation button to About page.


