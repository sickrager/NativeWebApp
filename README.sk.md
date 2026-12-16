# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

NativeWebApp mení akúkoľvek webovú stránku na webovú aplikáciu na celú obrazovku bez rámov pomocou systémového WebView Androidu. Každá webová aplikácia si zachováva vlastné nastavenia a dá sa spustiť z odkazu na domovskej obrazovke, presne ako natívna aplikácia.

Tento projekt je udržiavaný fork projektu [Native Alpha](https://github.com/cylonid/NativeAlphaForAndroid) od autora cylonid, premenovaný na NativeWebApp. Celý pôvodný kód je licencovaný pod GNU General Public License v3.0; tento fork si v plnom rozsahu zachováva licenciu a pôvodné poznámky o autorských právach. Zmeny sú dokumentované v [zozname zmien](changelog.md).

## Jazyky

Tento README je dostupný aj v iných jazykoch: [English](README.md), [Deutsch](README.de.md), [Español](README.es.md), [Português (Brasil)](README.pt.md), [Magyar](README.hu.md), [Slovenščina](README.sl.md), [Hrvatski](README.hr.md), [Čeština](README.cs.md), [Italiano](README.it.md), [Français](README.fr.md), [Українська](README.uk.md).

## Čo robí

NativeWebApp zobrazuje jednu webovú stránku na webovú aplikáciu v okne na celú obrazovku bez rámov, ktoré poháňa systémový WebView Androidu. Každá webová aplikácia je samostatnou položkou v aplikácii, dá sa pripnúť do spúštača ako odkaz s vlastnou ikonou vo vysokom rozlíšení a má vlastnú konfiguráciu:

* zoznam webových aplikácií v štýle zásuvky aplikácií: pružná mriežka zobrazuje niekoľko webových aplikácií v riadku; klepnutie na favikonu alebo názov otvorí webovú aplikáciu; posunutia prstom odstránia webovú aplikáciu alebo otvoria jej nastavenia
* zoraďovateľný zoznam webových aplikácií: ručné poradie presúvaním, podľa názvu alebo podľa dátumu vytvorenia, voliteľné z menu aplikácie
* JavaScript, cookies a cookies tretích strán
* nepovinný blokátor reklám s používateľsky zvoliteľnými zoznamami filtrov (až 8 zdrojov)
* sandboxový kontajner: webová aplikácia beží v úplne oddelenom procese, cookies a údaje sa nezdieľajú; je možných viac prihlásení na tú istú stránku
* user agent, vrátane výberu aktuálnych reťazcov user agentov prehliadačov, ktorý sa automaticky obnovuje raz denne priamo v aplikácii (whatismybrowser.com) a je zoradený podľa prehliadača a platformy (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser na stolných a mobilných platformách), plus vlastná položka na ručné zadanie
* prístup k polohe, kamere a mikrofónu
* režim celej obrazovky pre webovú aplikáciu: keď je vypnutý, lišty stavu a navigácie zostávajú viditeľné
* tmavý režim, desktopový režim, obnovenie relácie a správanie pri spustení
* biometrická ochrana prístupu pre webovú aplikáciu

Ďalšie významné funkcie:

* favikony sa získavajú automaticky a kedykoľvek ich možno znova prevziať dlhým stlačením názvu webovej aplikácie; reťazec záložných ciest (priame prevzatie /favicon.ico a ikonová služba DuckDuckGo) pokrýva stránky, ktoré ikonu neposkytujú priamo; malé ikony sa zväčšia na veľkosť zobrazenia
* navigácia multimediálnymi gestami a systémovým gestom späť (o jednu stranu späť v histórii)
* kiosk režim a vynútený tmavý režim na časové obdobie
* hľadanie na strane s navigáciou medzi zhodami, uloženie obrázka cez kontextové menu
* Safe Browsing predvolene zapnutý s prepínačom pre webovú aplikáciu a zreteľným dialógom chýb SSL
* explicitná konfigurácia sieťovej bezpečnosti: zmiešaný obsah je predvolene blokovaný a povolený len pre webové aplikácie s výslovným HTTP súhlasom
* prístup WebView k súborom je vypnutý, pokiaľ webová aplikácia nie je cieľom file://; zabalené chybové stránky sa doručujú cez androidx WebViewAssetLoader
* zoznam webových aplikácií (URL a nastavenia pre aplikáciu) je pomocou explicitných pravidiel zálohovania vylúčený zo záloh ADB a cloudu
* otváranie externých URL používa presné porovnanie hostiteľov (rovnaký alebo subdoména); odkazy mailto sa otvárajú cez ACTION_SENDTO; názvy prevzatých súborov sa dekódujú a upravia
* passkeys (WebAuthn) a vylepšená integrácia so správcom hesiel

## Verzie

Existuje presne jedna verzia NativeWebApp, a to tá postavená z tohto repozitára. Neexistuje žiadna edícia Plus, platená varianta ani zostava s obmedzenými funkciami; každá vyššie uvedená funkcia je zahrnutá. APK je podpisaný vlastným, neoficiálnym podpisovým certifikátom.

## Prevzatie

Pripravené APK sa publikujú pre každé vydanie na [stránke GitHub Releases](https://github.com/sickrager/NativeWebApp/releases). Aktuálna verzia je vždy dostupná ako [najnovšie vydanie](https://github.com/sickrager/NativeWebApp/releases/latest). Prevezmite jeho APK, preneste ho na zariadenie a nainštalujte (s povolením inštalácie z neznámych zdrojov). ID aplikácie je `com.sickrager.nativewebapp`, takže aplikácia sa dá nainštalovať popri pôvodnom Native Alpha.

Prípadne si ju zostavte sami v Android Studio alebo cez zabudovaný pracovný postup GitHub Actions (artefakty sa objavia na karte "Actions").

## Požiadavky

* Android 17 (úroveň API 37) alebo novší
* aktuálny systémový WebView Androidu; NativeWebApp sa spolieha na systémový WebView a neprináša vlastný prehliadací engine

## Významné rozdiely oproti upstreamu

* Natívny blokovací engine reklám sa zostavuje v repozitári so zarovnaním stránky 16 KB (NDK 28), vďaka čomu je aplikácia inštalovateľná na moderných 16 KB zariadeniach a prijateľná pre Google Play.
* Automatizované zostavy APK cez GitHub Actions pri každom push, so stabilným podpisovacím kľúčom a automatickým publikovaním vydaní.
* Celá kódová základňa bola migrovaná do Kotlina.

## Časté otázky

<details>
<summary>O: Načo potrebujem túto aplikáciu, keď to isté zvládne akýkoľvek mobilný prehliadač?</summary>
Mobilné prehliadače zvyčajne dokážu vytvoriť odkazy s natívnym vzhľadom iba vtedy, ak webová stránka ponúka PWA manifest. Väčšina ich nemá. Okrem toho v bežnom prehliadači nemožno nastaviť rôzne nastavenia pre jednotlivé stránky.
</details>

<details>
<summary>O: Môžem mať viac prihlásení na tú istú stránku?</summary>
Áno, pomocou funkcie sandbox.
</details>

<details>
<summary>O: Je táto aplikácia samostatný prehliadač s vlastným enginom?</summary>
Nie. Spolieha sa na systémový Android WebView. Svoju implementáciu WebView stále udržiavajte aktuálnu.
</details>

<details>
<summary>O: Existuje verzia Plus alebo platená verzia s viacerými funkciami?</summary>
Nie. Existuje iba jedna verzia NativeWebApp, postavená z tohto repozitára, a obsahuje všetky funkcie. Pripravené APK sú k dispozícii na stránke Releases.
</details>

<details>
<summary>O: Kde získam APK?</summary>
Na stránke GitHub Releases tohto repozitára, alebo si ho zostavíte sami. Pozri vyššie sekciu Prevzatie.
</details>

## Významné použité knižnice
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (v repozitári, zarovnané na 16 KB)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) na testovanie

## Licencia
NativeWebApp je slobodný softvér: môžete ho používať, skúmať, zdieľať a vylepšovať podľa vlastnej vôle. Je licencovaný pod [GNU General Public License v3.0](LICENSE), ako ju publikuje Free Software Foundation. NativeWebApp je založený na [Native Alpha for Android](https://github.com/cylonid/NativeAlphaForAndroid) od autora cylonid; zmeny sú dokumentované v [zozname zmien](changelog.md). Zabalený modul `adblock-client` obsahuje časti blokovacieho enginu reklám DuckDuckGo, licencovaného pod Apache License 2.0, so zachovanými poznámkami o autorských právach.

## Licenčná zmluva s konečným používateľom
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
