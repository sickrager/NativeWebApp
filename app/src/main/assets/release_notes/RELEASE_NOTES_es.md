
# NativeWebApp v1.17.0 (Español)

NativeWebApp es un proyecto de código abierto independiente, publicado bajo GPL-3.0. Existe una sola versión de la aplicación; los APK precompilados están disponibles en la página de versiones de GitHub.

## Notas de la versión v1.17.0

- Cambio: las web apps ahora usan perfiles de WebView separados mediante AndroidX Multi-Profile en lugar de la sandbox de procesos anterior. Como esta actualización inicia cada web app con un perfil nuevo, las cookies y los datos de los sitios deben reconstruirse una sola vez, por lo que puede que tenga que iniciar sesión de nuevo. Los ajustes de sus web apps se conservan (refs #246)

Notas completas (inglés): RELEASE_NOTES.md
