# NativeWebApp v1.15.3 (Italiano)

NativeWebApp è un fork mantenuto di Native Alpha (cylonid), pubblicato sotto GPL-3.0. Esiste una sola versione dell’app; le APK precompilate sono disponibili sulla pagina delle release di GitHub.

## Note di rilascio v1.15.3
- Cambio: l'applicazione non blocca più l'orientamento dello schermo in verticale; su telefoni, tablet e pieghevoli segue l'orientamento del dispositivo, e la rotazione conserva la sessione della web app, poiché i cambi di orientamento vengono gestiti senza riavviare l'attività (resolves #263)
- Correzione: i download da URL blob: ora vengono completati; prima fallivano in silenzio perché il DownloadManager di sistema non può recuperare URL blob interni del browser. Il blob viene letto all'interno della pagina tramite JavaScript e salvato in Download; i file oltre 64 MB vengono rifiutati e quando JavaScript è disattivato per la web app viene mostrato un avviso (resolves #265)
- Novità: layout a due riquadri sugli schermi estesi (840dp e oltre, ad es. tablet e pieghevoli in orizzontale): le tessere restano a sinistra, scorrere una tessera verso destra apre le sue impostazioni nel riquadro destro, toccarla continua ad aprire la web app; sugli schermi più piccoli l'applicazione mantiene il layout a riquadro singolo invariato (resolves #260)

Note complete (inglese): RELEASE_NOTES.md
