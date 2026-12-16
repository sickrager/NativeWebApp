# NativeWebApp v1.15.3 (Español)

NativeWebApp es un fork mantenido de Native Alpha (cylonid), publicado bajo GPL-3.0. Existe una sola versión de la aplicación; los APK precompilados están disponibles en la página de versiones de GitHub.

## Notas de la versión v1.15.3
- Cambio: la aplicación ya no bloquea la orientación de la pantalla en vertical; en teléfonos, tabletas y plegables sigue la orientación del dispositivo, y girar la pantalla conserva la sesión de la aplicación web porque los cambios de orientación se gestionan sin reiniciar la actividad (resolves #263)
- Corrección: las descargas de URLs blob: ahora se completan; antes fallaban silenciosamente porque el DownloadManager del sistema no puede obtener URLs blob internas del navegador. El blob se lee dentro de la página mediante JavaScript y se guarda en Descargas; los archivos de más de 64 MB se rechazan y se muestra un aviso cuando JavaScript está desactivado para la aplicación web (resolves #265)
- Nuevo: diseño de dos paneles en pantallas ampliadas (840dp o más, p. ej. tabletas y plegables en horizontal): los mosaicos permanecen a la izquierda, deslizar un mosaico hacia la derecha abre sus ajustes en el panel derecho, y tocarlo sigue abriendo la aplicación web; en pantallas más pequeñas la aplicación mantiene su diseño de un solo panel sin cambios (resolves #260)

Notas completas (inglés): RELEASE_NOTES.md
