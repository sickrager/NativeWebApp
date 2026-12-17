# NativeWebApp v1.16.0 (Italiano)

NativeWebApp è un progetto open source indipendente, pubblicato sotto GPL-3.0. Esiste una sola versione dell’app; le APK precompilate sono disponibili sulla pagina delle release di GitHub.

## Note di rilascio v1.16.0

- Novità: backup completo cifrato: tutte le app web, incluse le loro impostazioni e il loro ordine, più le impostazioni globali possono essere esportate in un unico file protetto da password e importate sullo stesso o su un altro dispositivo; la chiave è derivata con Argon2id, il file è cifrato con AES-256-GCM, le app web importate vengono sempre create come nuove voci e mantengono il loro indirizzo originale (resolves #273)
- Novità: promemoria di backup: quando l'ultimo export del backup completo risale a più di 30 giorni prima, l'app mostra un discreto invito a creare un nuovo backup cifrato; il promemoria può essere disattivato definitivamente nelle impostazioni e i dati non lasciano mai il dispositivo (resolves #262)

Note complete (inglese): RELEASE_NOTES.md
