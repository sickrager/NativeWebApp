
# NativeWebApp v1.16.1 (Español)

NativeWebApp es un proyecto de código abierto independiente, publicado bajo GPL-3.0. Existe una sola versión de la aplicación; los APK precompilados están disponibles en la página de versiones de GitHub.

## Notas de la versión v1.16.1

- Corrección: Los changelogs localizados dentro de la aplicación seguían mostrando la versión anterior tras v1.16.0; los archivos de idioma ahora se mantienen en la raíz del repositorio y los empaqueta la CI, de modo que cada idioma vuelve a mostrar la sección actual (fixes #321)
- Cambio: El análisis estático de código con Detekt y Android Lint ahora se ejecuta en CI con líneas base congeladas; los nuevos hallazgos fallan la compilación y los existentes quedan registrados en los archivos de línea base (refs #324)
- Cambio: La lógica de decisión de la pantalla WebView ahora está cubierta por pruebas herméticas para sandbox y contenedores, gestos multitáctiles e insets de ventana; la lógica se extrajo a helpers comprobables sin cambios de comportamiento (refs #249)

Notas completas (inglés): RELEASE_NOTES.md
