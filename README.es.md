# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

NativeWebApp convierte cualquier sitio web en una aplicación web a pantalla completa y sin bordes mediante el WebView del sistema Android. Cada aplicación web conserva sus propios ajustes y se puede iniciar desde un acceso directo en la pantalla de inicio, igual que una aplicación nativa.

Este proyecto es un desarrollo independiente y mantenido de una base de código abierto anterior, distribuido como NativeWebApp. Todo el código original está licenciado bajo la GNU General Public License v3.0; este proyecto conserva íntegramente la licencia y los avisos de copyright originales. Los cambios están documentados en el [Changelog](changelog.md).

## Idiomas

Este README también está disponible en otros idiomas: [English](README.md), [Deutsch](README.de.md), [Português (Brasil)](README.pt.md), [Magyar](README.hu.md), [Slovenščina](README.sl.md), [Hrvatski](README.hr.md), [Slovenčina](README.sk.md), [Čeština](README.cs.md), [Italiano](README.it.md), [Français](README.fr.md), [Українська](README.uk.md).

## Qué hace

NativeWebApp muestra un sitio web por aplicación web en una ventana a pantalla completa y sin bordes basada en el WebView del sistema Android. Cada aplicación web es una entrada independiente en la app, se puede fijar en el launcher como acceso directo con su propio icono de alta resolución y tiene su propia configuración:

* lista de aplicaciones web estilo cajón de apps: una cuadrícula adaptable muestra varias aplicaciones web por fila; al tocar el favicon o el título se abre la aplicación web; los gestos de deslizamiento eliminan una aplicación web o abren sus ajustes
* lista de aplicaciones web ordenable: orden manual mediante arrastrar y soltar, por nombre o por fecha de creación, seleccionable desde el menú de la app
* JavaScript, cookies y cookies de terceros
* bloqueador de publicidad opcional con listas de filtros seleccionables por el usuario (hasta 8 fuentes)
* contenedor de aislamiento: la aplicación web se ejecuta en un proceso totalmente separado, por lo que las cookies y los datos no se comparten; son posibles varias sesiones iniciadas del mismo sitio web
* user agent, incluida una selección de cadenas de user agent de navegadores actuales que se actualiza automáticamente una vez al día directamente en la app (whatismybrowser.com) y se agrupa por navegador y plataforma (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser en plataformas de escritorio y móviles), más una entrada personalizada para introducción manual
* acceso a la ubicación, la cámara y el micrófono
* modo de pantalla completa por aplicación web: si está desactivado, las barras de estado y navegación permanecen visibles
* modo oscuro, modo de escritorio, restauración de sesión y comportamiento de inicio
* protección de acceso biométrica por aplicación web

Otros aspectos destacados:

* los favicons se descargan automáticamente y se pueden volver a descargar en cualquier momento mediante una pulsación larga sobre el título de la aplicación web; una cadena de respaldo (descarga directa de /favicon.ico y el servicio de iconos de DuckDuckGo) cubre los sitios que no sirven un icono directamente; los iconos pequeños se escalan al tamaño de visualización
* navegación mediante gestos multitáctiles y el gesto atrás del sistema (una página hacia atrás en el historial)
* modo quiosco y forzado del modo oscuro por franja horaria
* búsqueda en la página con navegación entre coincidencias, guardar imagen mediante el menú contextual
* Safe Browsing activado por defecto con un interruptor por aplicación web y un diálogo claro de errores SSL
* configuración de seguridad de red explícita: el contenido mixto se bloquea por defecto y solo se permite para aplicaciones web con consentimiento HTTP explícito
* el acceso a archivos del WebView está desactivado salvo que la aplicación web sea un destino file://; las páginas de error incluidas se sirven mediante el androidx WebViewAssetLoader
* la lista de aplicaciones web (URL y ajustes por aplicación) se excluye de las copias de seguridad de ADB y de la nube mediante reglas de backup explícitas
* la apertura de URL externas usa una comparación exacta de host (igual o subdominio); los enlaces mailto se abren mediante ACTION_SENDTO; los nombres de archivo descargados se decodifican y depuran
* passkeys (WebAuthn) e integración mejorada con el gestor de contraseñas

## Versiones

Existe exactamente una versión de NativeWebApp, y es la que se compila desde este repositorio. No hay edición Plus, ni variante de pago, ni compilación con funciones restringidas; todas las funciones mencionadas están incluidas. La APK está firmada con un certificado de firma propio y no oficial.

## Descarga

Se publican APKs precompiladas para cada versión en la [página de releases de GitHub](https://github.com/sickrager/NativeWebApp/releases). La versión actual siempre está disponible como el [último release](https://github.com/sickrager/NativeWebApp/releases/latest). Descargue su APK, transfiérala a su dispositivo e instálela (permitiendo la instalación desde orígenes desconocidos). El ID de aplicación es `com.sickrager.nativewebapp`, por lo que la app se puede instalar junto a la app del proyecto original.

Alternativamente, compílela usted mismo con Android Studio o mediante el flujo de trabajo de GitHub Actions incluido (los artefactos aparecen en la pestaña "Actions").

## Requisitos

* Android 17 (nivel de API 37) o superior
* un WebView del sistema Android actualizado; NativeWebApp depende del WebView del sistema y no incluye su propio motor de navegador

## Diferencias notables con el upstream

* El motor nativo de bloqueo de publicidad se compila en el propio repositorio con alineación de página de 16 KB (NDK 28), lo que hace la app instalable en dispositivos modernos de 16 KB y aceptable para Google Play.
* Compilaciones automáticas de APK mediante GitHub Actions en cada push, con una clave de firma estable y publicación automática de releases.
* Toda la base de código migrada a Kotlin.

## Preguntas frecuentes

<details>
<summary>P: ¿Para qué necesito esta app si cualquier navegador móvil puede hacer lo mismo?</summary>
Los navegadores móviles normalmente solo pueden crear accesos directos con aspecto nativo si el sitio web ofrece un manifiesto PWA. La mayoría no lo hace. Además, en un navegador normal no se pueden configurar ajustes distintos por sitio web.
</details>

<details>
<summary>P: ¿Puedo mantener varias sesiones iniciadas del mismo sitio web?</summary>
Sí, mediante la función de aislamiento (sandbox).
</details>

<details>
<summary>P: ¿Esta app es un navegador propio con su propio motor?</summary>
No. Depende del WebView de Android integrado en el sistema. Mantenga siempre actualizada su implementación de WebView.
</details>

<details>
<summary>P: ¿Hay una versión Plus o de pago con más funciones?</summary>
No. Solo existe una versión de NativeWebApp, compilada desde este repositorio, y contiene todas las funciones. Hay APKs precompiladas en la página de Releases.
</details>

<details>
<summary>P: ¿Dónde consigo la APK?</summary>
En la página de Releases de GitHub de este repositorio, o compilándola usted mismo. Vea la sección Descarga.
</details>

## Bibliotecas utilizadas destacadas
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (incluido en el repositorio, alineado a 16 KB)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) para pruebas

## Licencia
NativeWebApp es Software Libre: puede usarlo, estudiarlo, compartirlo y mejorarlo a voluntad. Está licenciado bajo la [GNU General Public License v3.0](LICENSE), publicada por la Free Software Foundation. El proyecto se basa en una base de código abierto anterior bajo la misma licencia, con los avisos de copyright originales conservados; las modificaciones están documentadas en el [changelog](changelog.md). El módulo incluido `adblock-client` contiene partes del motor de bloqueo de publicidad de DuckDuckGo, bajo la Apache License 2.0, con los avisos de copyright conservados.

## Acuerdo de licencia de usuario final
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
