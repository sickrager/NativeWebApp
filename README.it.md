# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

NativeWebApp trasforma qualsiasi sito web in una web app a schermo intero e senza bordi utilizzando la WebView di sistema di Android. Ogni web app mantiene le proprie impostazioni e può essere avviata da una scorciatoia sulla schermata home, esattamente come un'app nativa.

Questo progetto è uno sviluppo indipendente e mantenuto di una base di codice open source precedente, distribuito come NativeWebApp. Tutto il codice originale è concesso in licenza sotto la GNU General Public License v3.0; questo progetto conserva integralmente la licenza e gli avvisi di copyright originali. Le modifiche sono documentate nel [Changelog](changelog.md).

## Lingue

Questo README è disponibile anche in altre lingue: [English](README.md), [Deutsch](README.de.md), [Español](README.es.md), [Português (Brasil)](README.pt.md), [Magyar](README.hu.md), [Slovenščina](README.sl.md), [Hrvatski](README.hr.md), [Slovenčina](README.sk.md), [Čeština](README.cs.md), [Français](README.fr.md), [Українська](README.uk.md).

## Cosa fa

NativeWebApp mostra un sito web per web app in una finestra a schermo intero senza bordi basata sulla WebView di sistema di Android. Ogni web app è una voce separata nell'app, può essere fissata nel launcher come scorciatoia con la propria icona in alta risoluzione e ha una propria configurazione:

* elenco di web app in stile drawer delle app: una griglia reattiva mostra diverse web app per riga; toccare la favicon o il titolo apre la web app; i gesti di scorrimento rimuovono una web app o ne aprono le impostazioni
* elenco di web app ordinabile: ordine manuale tramite trascinamento, per nome o per data di creazione, selezionabile dal menu dell'app
* JavaScript, cookie e cookie di terze parti
* blocco pubblicità opzionale con elenchi di filtri selezionabili dall'utente (fino a 8 fonti)
* contenitore sandbox: la web app viene eseguita in un processo completamente separato, quindi cookie e dati non vengono condivisi; sono possibili più sessioni di accesso allo stesso sito
* user agent, inclusa una selezione di stringhe user agent di browser aggiornati che viene rinnovata automaticamente una volta al giorno direttamente nell'app (whatismybrowser.com) e raggruppata per browser e piattaforma (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser su piattaforme desktop e mobili), oltre a una voce personalizzata per l'inserimento manuale
* accesso a posizione, fotocamera e microfono
* modalità a schermo intero per web app: se disattivata, le barre di stato e di navigazione restano visibili
* modalità scura, modalità desktop, ripristino della sessione e comportamento all'avvio
* protezione biometrica dell'accesso per web app

Altri punti di forza:

* le favicon vengono scaricate automaticamente e possono essere riscaricate in qualsiasi momento con una pressione prolungata sul titolo della web app; una catena di fallback (download diretto di /favicon.ico e il servizio di icone DuckDuckGo) copre i siti che non forniscono direttamente un'icona; le icone piccole vengono ingrandite alla dimensione di visualizzazione
* navigazione tramite gesti multitatto e il gesto indietro di sistema (una pagina indietro nella cronologia)
* modalità chiosco e forzatura della modalità scura per fasce orarie
* ricerca nella pagina con navigazione tra le corrispondenze, salvataggio delle immagini tramite il menu contestuale
* Safe Browsing attivato per impostazione predefinita con un interruttore per web app e una finestra di errore SSL chiara
* configurazione di sicurezza di rete esplicita: il contenuto misto è bloccato per impostazione predefinita e consentito solo per le web app con consenso HTTP esplicito
* accesso ai file della WebView disattivato salvo che la web app sia una destinazione file://; le pagine di errore incluse vengono servite tramite l'androidx WebViewAssetLoader
* l'elenco delle web app (URL e impostazioni per web app) è escluso dai backup ADB e cloud tramite regole di backup esplicite
* l'apertura di URL esterni usa un confronto esatto dell'host (uguale o sottodominio); i link mailto si aprono tramite ACTION_SENDTO; i nomi dei file scaricati vengono decodificati e ripuliti
* passkey (WebAuthn) e integrazione migliorata con il gestore di password

## Versioni

Esiste esattamente una versione di NativeWebApp, ed è quella compilata da questo repository. Non esiste un'edizione Plus, una variante a pagamento né una build con funzioni limitate; ogni funzione elencata sopra è inclusa. L'APK è firmato con un certificato di firma autoprodotto e non ufficiale.

## Download

APK precompilate vengono pubblicate per ogni rilascio sulla [pagina GitHub Releases](https://github.com/sickrager/NativeWebApp/releases). La versione attuale è sempre disponibile come [ultimo rilascio](https://github.com/sickrager/NativeWebApp/releases/latest). Scaricate l'APK, trasferitelo sul dispositivo e installatelo (consentendo l'installazione da origini sconosciute). L'ID dell'applicazione è `com.sickrager.nativewebapp`, quindi l'app può essere installata accanto all'applicazione del progetto originale.

In alternativa, compilate l'app voi stessi con Android Studio o tramite il flusso di lavoro GitHub Actions incluso (gli artefatti compaiono nella scheda "Actions").

## Requisiti

* Android 17 (livello API 37) o successivo
* una WebView di sistema di Android aggiornata; NativeWebApp si basa sulla WebView di sistema e non include un proprio motore di navigazione

## Differenze notevoli rispetto all'upstream

* Il motore nativo di blocco pubblicità viene compilato nel repository con allineamento a pagine da 16 KB (NDK 28), rendendo l'app installabile sui moderni dispositivi da 16 KB e accettabile per Google Play.
* Build APK automatizzate tramite GitHub Actions a ogni push, con una chiave di firma stabile e pubblicazione automatica dei rilasci.
* L'intera base di codice è stata migrata in Kotlin.

## Domande frequenti

<details>
<summary>D: Perché mi serve questa app se qualsiasi browser mobile può fare lo stesso?</summary>
I browser mobile di solito possono creare scorciatoie dall'aspetto nativo solo se il sito web offre un manifest PWA. La maggior parte non lo fa. Inoltre, in un normale browser non è possibile configurare impostazioni diverse per ogni sito web.
</details>

<details>
<summary>D: Posso mantenere più sessioni di accesso allo stesso sito?</summary>
Sì, usando la funzione sandbox.
</details>

<details>
<summary>D: Questa app è un browser dedicato con un proprio motore?</summary>
No. Si basa sulla WebView di Android integrata nel sistema. Mantenete sempre aggiornata la vostra implementazione della WebView.
</details>

<details>
<summary>D: Esiste una versione Plus o a pagamento con più funzioni?</summary>
No. Esiste una sola versione di NativeWebApp, compilata da questo repository, e contiene tutte le funzioni. Le APK precompilate sono disponibili nella pagina Releases.
</details>

<details>
<summary>D: Dove trovo l'APK?</summary>
Nella pagina GitHub Releases di questo repository, oppure compilandola voi stessi. Vedete la sezione Download sopra.
</details>

## Librerie utilizzate notevoli
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (inclusa nel repository, allineata a 16 KB)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) per i test

## Licenza
NativeWebApp è Software Libero: puoi usarlo, studiarlo, condividerlo e migliorarlo a piacere. È concesso in licenza sotto la [GNU General Public License v3.0](LICENSE), pubblicata dalla Free Software Foundation. Il progetto si basa su una base di codice open source precedente sotto la stessa licenza, con gli avvisi di copyright originali conservati; le modifiche sono documentate nel [changelog](changelog.md). Il modulo vendored `adblock-client` contiene porzioni del motore di blocco pubblicità di DuckDuckGo, concesso in licenza sotto la Apache License 2.0, con gli avvisi di copyright conservati.

## Contratto di licenza con l'utente finale
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
