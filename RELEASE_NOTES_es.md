# NativeWebApp v1.15.2 (Español)

NativeWebApp es un fork mantenido de Native Alpha (cylonid), publicado bajo GPL-3.0. Existe una sola versión de la aplicación; los APK precompilados están disponibles en la página de versiones de GitHub.

## Notas de la versión v1.15.2
- Nuevo: cuando el contenido principal de una página no se puede cargar (por ejemplo sin conexión), la aplicación muestra una página de error localizada con un botón para reintentar en lugar de una página vacía; los errores de subrecursos se ignoran (resolves #264)
- Nuevo: los favicons se almacenan en caché durante siete días; el icono en caché aparece al instante, una actualización fallida conserva el anterior y al desactivar una aplicación web se borra su caché (resolves #250)
- Nuevo: la sesión de una aplicación web se restaura cuando Android ha terminado el proceso en segundo plano; la página continúa donde se quedó, un inicio en frío sigue abriendo la dirección base (resolves #247)
- Cambio: TalkBack: el botón de añadir, la navegación hacia atrás y los iconos de las aplicaciones web anuncian etiquetas localizadas, el icono nombra la aplicación web y los botones de búsqueda en la página cumplen el mínimo de 48dp (resolves #251)
- Cambio: refuerzo de CI: una publicación requiere una etiqueta libre, una sección de registro de cambios completa y una incidencia de publicación abierta; cada ejecución verifica la paridad de claves, marcadores y CDATA de los archivos de traducción (resolves #283)

Notas completas (inglés): RELEASE_NOTES.md
