
# NativeWebApp v1.16.6 (Italiano)

NativeWebApp è un progetto open source indipendente, pubblicato sotto GPL-3.0. Esiste una sola versione dell’app; le APK precompilate sono disponibili sulla pagina delle release di GitHub.

## Note di rilascio v1.16.6

- Correzione: la WebView ora riceve l’intero flusso touch; ID dei puntatori stabili, dominanza direzionale e soppressione del pinch evitano navigazioni indietro errate e azioni dei gesti duplicate, mantenendo la navigazione orizzontale con due e tre dita (refs #351)
- Modifica: il reload verticale con due dita è sostituito dal pull-to-refresh con un dito nella parte superiore della pagina tramite l’impostazione di reload esistente; i pulsanti zoom visibili vengono nascosti e l’indicatore di aggiornamento termina al completamento della pagina, negli errori del frame principale e al raggiungimento del 100 % (refs #351)

Note complete (inglese): RELEASE_NOTES.md
