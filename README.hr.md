# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

NativeWebApp pretvara bilo koje web-mjesto u web-aplikaciju preko cijelog zaslona, bez okvira, pomoću Android sustavskog WebView-a. Svaka web-aplikacija zadržava vlastite postavke i može se pokrenuti iz prečaca na početnom zaslonu, baš kao izvorna aplikacija.

Ovaj projekt je održavani fork programa [Native Alpha](https://github.com/cylonid/NativeAlphaForAndroid) autora cylonid, preimenovan u NativeWebApp. Sav izvorni kod licenciran je pod GNU General Public License v3.0; ovaj fork u cijelosti zadržava licencu i izvorne napomene o autorskim pravima. Izmjene su dokumentirane u [dnevniku izmjena](changelog.md).

## Jezici

Ovaj README dostupan je i na drugim jezicima: [English](README.md), [Deutsch](README.de.md), [Español](README.es.md), [Português (Brasil)](README.pt.md), [Magyar](README.hu.md), [Slovenščina](README.sl.md), [Slovenčina](README.sk.md), [Čeština](README.cs.md), [Italiano](README.it.md), [Français](README.fr.md), [Українська](README.uk.md).

## Što radi

NativeWebApp prikazuje jedno web-mjesto po web-aplikaciji u prozoru preko cijelog zaslona bez okvira, koji pokreće Android sustavski WebView. Svaka je web-aplikacija zaseban unos u aplikaciji, može se pribosti u pokretač kao prečac s vlastitom ikonom visoke rezolucije i nosi vlastitu konfiguraciju:

* popis web-aplikacija u stilu ladice s aplikacijama: prilagodljiva mreža prikazuje više web-aplikacija po retku; dodir na favikonu ili naslov otvara web-aplikaciju; potezi brisanjem uklanjaju web-aplikaciju ili otvaraju njene postavke
* sortabilan popis web-aplikacija: ručni redoslijed povlačenjem i ispuštanjem, po imenu ili po datumu stvaranja, bira se iz izbornika aplikacije
* JavaScript, kolačići i kolačići trećih strana
* neobavezno blokiranje reklama s korisnički odabranim popisima filtara (do 8 izvora)
* sandbox-spremnik: web-aplikacija radi u potpuno odvojenom procesu, pa se kolačići i podaci ne dijele; moguće je više istovremenih prijava na isto web-mjesto
* user agent, uključujući izbor aktualnih nizova user agenta preglednika koji se automatski osvježava jednom dnevno izravno u aplikaciji (whatismybrowser.com) i razvrstan po pregledniku i platformi (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser na stolnim i mobilnim platformama), plus vlastiti unos za ručni unos
* pristup lokaciji, kameri i mikrofonu
* cjelozaslonski način po web-aplikaciji: kad je isključen, trake stanja i navigacije ostaju vidljive
* tamni način, stolni način, obnova sesije i ponašanje pri pokretanju
* biometrijska zaštita pristupa po web-aplikaciji

Dodatna istaknuta obilježja:

* favikone se automatski dohvaćaju i mogu se ponovno preuzeti u bilo kojem trenutku dugim pritiskom na naslov web-aplikacije; lanac rezervnih putanja (izravno preuzimanje /favicon.ico i DuckDuckGoova usluga ikona) pokriva web-mjesta koja ne poslužuju ikonu izravno; male se ikone povećavaju na veličinu prikaza
* navigacija višedodirnim gestama i gestom sustava za natrag (jedna stranica natrag u povijesti)
* kiosk-način i vremenski ograničen prisilni tamni način
* traženje na stranici s kretanjem između podudaranja, spremanje slike putem kontekstnog izbornika
* Safe Browsing prema zadanim postavkama uključen, s prekidačem po web-aplikaciji i jasnim dijalogom SSL pogrešaka
* eksplicitna konfiguracija mrežne sigurnosti: miješani sadržaj blokira se prema zadanim postavkama i dopušta samo za web-aplikacije s izričitim HTTP pristankom
* pristup WebView-a datotekama onemogućen osim ako web-aplikacija nije cilj file://; priložene stranice pogrešaka poslužuju se putem androidx WebViewAssetLoadera
* popis web-aplikacija (URL-ovi i postavke po web-aplikaciji) izuzet je iz ADB i sigurnosnih kopija u oblaku putem eksplicitnih pravila sigurnosnog kopiranja
* otvaranje vanjskih URL-ova koristi usporedbu točnog hosta (jednak ili poddomena); mailto poveznice otvaraju se putem ACTION_SENDTO; imena preuzetih datoteka dekodiraju se i saniraju
* passkeyevi (WebAuthn) i poboljšana integracija s upraviteljem lozinki

## Verzije

Postoji točno jedna verzija NativeWebAppa, i to ona izgrađena iz ovog repozitorija. Nema Plus izdanja, plaćene varijante ni gradnje s ograničenim značajkama; svaka gore navedena značajka uključena je. APK je potpisan samostalno izrađenom, neslužbenom potpisnom potvrdom.

## Preuzimanje

Unaprijed izgrađene APK-ove objavljuju se za svako izdanje na [stranici GitHub Releases](https://github.com/sickrager/NativeWebApp/releases). Aktualna je verzija uvijek dostupna kao [najnovije izdanje](https://github.com/sickrager/NativeWebApp/releases/latest). Preuzmite njezin APK, prenesite ga na uređaj i instalirajte (uz dopuštenje instaliranja iz nepoznatih izvora). ID aplikacije je `com.sickrager.nativewebapp`, pa se aplikacija može instalirati uz izvorni Native Alpha.

Alternativno, izgradite je sami pomoću Android Studija ili uključenog tijeka rada GitHub Actions (artefakti se pojavljuju pod karticom "Actions").

## Zahtjevi

* Android 17 (razina API-ja 37) ili noviji
* ažurirani Android sustavski WebView; NativeWebApp se oslanja na sustavski WebView i ne donosi vlastiti modul preglednika

## Istaknute razlike prema uzvodnom projektu

* Izvorni modul za blokiranje reklama gradi se u repozitoriju s poravnanjem stranice od 16 KB (NDK 28), što aplikaciju čini instalabilnom na modernim 16 KB uređajima i prihvatljivom za Google Play.
* Automatizirane izgradnje APK-a putem GitHub Actions pri svakom slanju, sa stabilnim ključem za potpisivanje i automatskim objavljivanjem izdanja.
* Cijela baza koda migrirana je u Kotlin.

## Često postavljana pitanja

<details>
<summary>P: Zašto mi treba ova aplikacija ako isti posao može obaviti bilo koji mobilni preglednik?</summary>
Mobilni preglednici prečace s izvornim izgledom obično mogu stvoriti samo ako web-mjesto nudi PWA manifest. Većina ih nema. Osim toga, u običnom pregledniku nije moguće konfigurirati različite postavke za svako web-mjesto.
</details>

<details>
<summary>P: Mogu li zadržati više istovremenih prijava na isto web-mjesto?</summary>
Da, pomoću značajke sandboxa.
</details>

<details>
<summary>P: Je li ova aplikacija namjenski preglednik sa svojim modulom?</summary>
Ne. Oslanja se na u sustav ugrađeni Android WebView. Uvijek održavajte svoju implementaciju WebView-a ažurnom.
</details>

<details>
<summary>P: Postoji li Plus ili plaćena verzija s više značajki?</summary>
Ne. Postoji samo jedna verzija NativeWebAppa, izgrađena iz ovog repozitorija, i sadrži sve značajke. Unaprijed izgrađeni APK-ovi dostupni su na stranici Releases.
</details>

<details>
<summary>P: Gdje nabavim APK?</summary>
Na stranici GitHub Releases ovog repozitorija ili vlastitom izgradnjom. Pogledajte gore odjeljak Preuzimanje.
</details>

## Istaknute korištene knjižnice
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (uključen u repozitorij, poravnato na 16 KB)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) za testiranje

## Licenca
NativeWebApp je slobodan softver: možete ga koristiti, proučavati, dijeliti i poboljšavati po volji. Licenciran je pod [GNU General Public License v3.0](LICENSE), kako je objavljuje Free Software Foundation. NativeWebApp se temelji na programu [Native Alpha for Android](https://github.com/cylonid/NativeAlphaForAndroid) autora cylonid; izmjene su dokumentirane u [dnevniku izmjena](changelog.md). Uključeni modul `adblock-client` sadrži dijelove DuckDuckGoovog modula za blokiranje reklama, licenciranog pod Apache License 2.0, sa sačuvanim napomenama o autorskim pravima.

## Ugovor o licenci za krajnjeg korisnika
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
