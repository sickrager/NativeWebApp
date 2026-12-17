# NativeWebApp v1.16.0 (Español)

NativeWebApp es un proyecto de código abierto independiente, publicado bajo GPL-3.0. Existe una sola versión de la aplicación; los APK precompilados están disponibles en la página de versiones de GitHub.

## Notas de la versión v1.16.0

- Nuevo: copia de seguridad completa cifrada: todas las aplicaciones web, incluidos sus ajustes y su orden, más los ajustes globales se pueden exportar a un único archivo protegido con contraseña e importar en el mismo u otro dispositivo; la clave se deriva con Argon2id, el archivo se cifra con AES-256-GCM, las aplicaciones web importadas siempre se crean como entradas nuevas y conservan su dirección original (resolves #273)
- Nuevo: recordatorios de copia de seguridad: cuando la última exportación de la copia de seguridad completa tiene más de 30 días, la aplicación muestra un aviso discreto para crear una nueva copia cifrada; el recordatorio se puede desactivar permanentemente en los ajustes y los datos nunca salen del dispositivo (resolves #262)

Notas completas (inglés): RELEASE_NOTES.md
