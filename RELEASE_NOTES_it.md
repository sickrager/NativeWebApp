# NativeWebApp v1.15.2 (Italiano)

NativeWebApp è un fork mantenuto di Native Alpha (cylonid), pubblicato sotto GPL-3.0. Esiste una sola versione dell’app; le APK precompilate sono disponibili sulla pagina delle release di GitHub.

## Note di rilascio v1.15.2
- Novità: quando il contenuto principale di una pagina non si può caricare (ad esempio offline), l’applicazione mostra una pagina di errore localizzata con un pulsante per riprovare invece di una pagina vuota; gli errori delle singole sotto-risorse vengono ignorati (resolves #264)
- Novità: le favicon vengono memorizzate nella cache per sette giorni; l’icona in cache appare immediatamente, un aggiornamento non riuscito mantiene la precedente e disattivando una web app la sua cache viene cancellata (resolves #250)
- Novità: la sessione di una web app viene ripristinata quando Android ha terminato il processo in background; la pagina riprende dal punto in cui si era interrotta, un avvio a freddo continua ad aprire l’indirizzo di base (resolves #247)
- Modifica: TalkBack: il pulsante di aggiunta, la navigazione all’indietro e i riquadri delle web app annunciano etichette localizzate, il riquadro pronuncia il nome della web app e i pulsanti di ricerca nella pagina rispettano il minimo di 48dp (resolves #251)
- Modifica: rafforzamento della CI: una pubblicazione richiede un tag libero, una sezione del changelog compilata e un’issue di rilascio aperta; ogni esecuzione verifica la parità di chiavi, segnaposto e CDATA dei file di traduzione (resolves #283)

Note complete (inglese): RELEASE_NOTES.md
