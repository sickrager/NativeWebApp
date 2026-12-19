
# NativeWebApp v1.16.1 (Italiano)

NativeWebApp è un progetto open source indipendente, pubblicato sotto GPL-3.0. Esiste una sola versione dell’app; le APK precompilate sono disponibili sulla pagina delle release di GitHub.

## Note di rilascio v1.16.1

- Correzione: I changelog localizzati nell’app mostravano ancora la versione precedente dopo v1.16.0; i file di lingua sono ora mantenuti nella radice del repository e aggregati dalla CI, quindi ogni lingua mostra di nuovo la sezione corrente (fixes #321)
- Modifica: l’analisi statica del codice con Detekt e Android Lint ora viene eseguita nella CI con baseline congelate; i nuovi rilievi fanno fallire la build e quelli esistenti sono registrati nei file di baseline (refs #324)
- Modifica: la logica decisionale della schermata WebView è ora coperta da test ermetici per sandbox e container, gesti multi-touch e inset delle finestre; la logica è stata estratta in helper verificabili senza modifiche al comportamento (refs #249)

Note complete (inglese): RELEASE_NOTES.md
