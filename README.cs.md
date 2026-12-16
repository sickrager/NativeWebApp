# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

NativeWebApp mění libovolný web na webovou aplikaci přes celou obrazovku bez rámců pomocí systémového WebView Androidu. Každá webová aplikace si zachovává vlastní nastavení a lze ji spustit ze zástupce na domovské obrazovce, přesně jako nativní aplikaci.

Tento projekt je udržovaný fork projektu [Native Alpha](https://github.com/cylonid/NativeAlphaForAndroid) od autora cylonid, přejmenovaný na NativeWebApp. Celý původní kód je licencován pod GNU General Public License v3.0; tento fork si v plném rozsahu zachovává licenci a původní poznámky o autorských právech. Změny jsou dokumentovány v [seznamu změn](changelog.md).

## Jazyky

Tento README je k dispozici i v jiných jazycích: [English](README.md), [Deutsch](README.de.md), [Español](README.es.md), [Português (Brasil)](README.pt.md), [Magyar](README.hu.md), [Slovenščina](README.sl.md), [Hrvatski](README.hr.md), [Slovenčina](README.sk.md), [Italiano](README.it.md), [Français](README.fr.md), [Українська](README.uk.md).

## Co dělá

NativeWebApp zobrazuje jeden web na webovou aplikaci v okně přes celou obrazovku bez rámců, které pohání systémový WebView Androidu. Každá webová aplikace je samostatnou položkou v aplikaci, lze ji připnout do spouštěče jako zástupce s vlastní ikonou ve vysokém rozlišení a nese vlastní konfiguraci:

* seznam webových aplikací ve stylu šuplíku aplikací: přizpůsobivá mřížka zobrazuje několik webových aplikací na řádek; klepnutí na favicon nebo název otevře webovou aplikaci; gesta přejetím odstraní webovou aplikaci nebo otevřou její nastavení
* řaditelný seznam webových aplikací: ruční pořadí přetahováním, podle názvu nebo podle data vytvoření, volitelné z menu aplikace
* JavaScript, cookies a cookies třetích stran
* nepovinný blokátor reklam s uživatelsky zvolitelnými seznamy filtrů (až 8 zdrojů)
* sandboxový kontejner: webová aplikace běží v zcela odděleném procesu, cookies a data se nesdílejí; je možných více přihlášení na týž web
* user agent, včetně výběru aktuálních řetězců user agentů prohlížečů, který se automaticky obnovuje jednou denně přímo v aplikaci (whatismybrowser.com) a je seskupen podle prohlížeče a platformy (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser na desktopových a mobilních platformách), plus vlastní položka pro ruční zadání
* přístup k poloze, kameře a mikrofonu
* režim celé obrazovky pro webovou aplikaci: když je vypnutý, lišty stavu a navigace zůstávají viditelné
* tmavý režim, desktopový režim, obnovení relace a chování při spuštění
* biometrická ochrana přístupu pro webovou aplikaci

Další významné funkce:

* favicony se stahují automaticky a lze je kdykoli znovu stáhnout dlouhým stiskem názvu webové aplikace; řetězec záložních cest (přímé stažení /favicon.ico a ikonová služba DuckDuckGo) pokrývá weby, které ikonu neposkytují přímo; malé ikony se zvětší na velikost zobrazení
* navigace dotykovými gesty a systémovým gestem zpět (o stránku zpět v historii)
* kiosk režim a vynucený tmavý režim na časové období
* hledání na stránce s navigací mezi shodami, uložení obrázku přes kontextovou nabídku
* Safe Browsing ve výchozím nastavení zapnutý s přepínačem pro webovou aplikaci a přehledným dialogem chyb SSL
* explicitní konfigurace zabezpečení sítě: smíšený obsah je ve výchozím nastavení blokován a povolen jen pro webové aplikace s výslovným HTTP souhlasem
* přístup WebView k souborům je vypnut, pokud webová aplikace není cílem file://; přibalené chybové stránky se doručují přes androidx WebViewAssetLoader
* seznam webových aplikací (URL a nastavení pro aplikaci) je pomocí explicitních pravidel zálohování vyloučen ze záloh ADB a cloudu
* otevírání externích URL používá přesné porovnání hostitelů (stejný nebo subdoména); odkazy mailto se otevírají přes ACTION_SENDTO; názvy stažených souborů se dekódují a upraví
* passkeys (WebAuthn) a vylepšená integrace se správcem hesel

## Verze

Existuje přesně jedna verze NativeWebApp, a to ta postavená z tohoto repozitáře. Neexistuje žádná edice Plus, placená varianta ani sestava s omezenými funkcemi; každá výše uvedená funkce je zahrnuta. APK je podepsán vlastním, neoficiálním podpisovým certifikátem.

## Stažení

Předpřipravené APK se publikují pro každé vydání na [stránce GitHub Releases](https://github.com/sickrager/NativeWebApp/releases). Aktuální verze je vždy k dispozici jako [nejnovější vydání](https://github.com/sickrager/NativeWebApp/releases/latest). Stáhněte jeho APK, přeneste jej na zařízení a nainstalujte (s povolením instalace z neznámých zdrojů). ID aplikace je `com.sickrager.nativewebapp`, takže aplikaci lze nainstalovat vedle původního Native Alpha.

Případně si ji sestavte sami v Android Studio nebo přes zabudovaný pracovní postup GitHub Actions (artefakty se objeví na kartě "Actions").

## Požadavky

* Android 17 (úroveň API 37) nebo novější
* aktuální systémový WebView Androidu; NativeWebApp se spoléhá na systémový WebView a nepřináší vlastní prohlídací engine

## Významné rozdíly oproti upstreamu

* Nativní blokovací engine reklam se sestavuje v repozitáři s zarovnáním stránky 16 KB (NDK 28), díky čemuž je aplikace instalovatelná na moderních 16 KB zařízeních a přijatelná pro Google Play.
* Automatizované sestavení APK přes GitHub Actions při každém push, se stabilním podpisovým klíčem a automatickým publikováním vydání.
* Celá kódová základna byla migrována do Kotlinu.

## Časté otázky

<details>
<summary>O: K čemu potřebuji tuto aplikaci, když to samé zvládne jakýkoli mobilní prohlížeč?</summary>
Mobilní prohlížeče obvykle dokážou vytvořit zástupce s nativním vzhledem jen tehdy, pokud web nabízí PWA manifest. Většina je nemá. Navíc v běžném prohlížeči nelze nastavit různá nastavení pro jednotlivé weby.
</details>

<details>
<summary>O: Můžu mít více přihlášení na týž web?</summary>
Ano, pomocí funkce sandbox.
</details>

<details>
<summary>O: Je tato aplikace samostatný prohlížeč s vlastním enginem?</summary>
Ne. Spoléhá na systémový Android WebView. Svou implementaci WebView stále udržujte aktuální.
</details>

<details>
<summary>O: Existuje verze Plus nebo placená verze s více funkcemi?</summary>
Ne. Existuje jen jedna verze NativeWebApp, postavená z tohoto repozitáře, a obsahuje všechny funkce. Předpřipravené APK jsou k dispozici na stránce Releases.
</details>

<details>
<summary>O: Kde získám APK?</summary>
Na stránce GitHub Releases tohoto repozitáře, nebo si ho sestavíte sami. Viz výše sekce Stažení.
</details>

## Významné použité knihovny
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (v repozitáři, zarovnáno na 16 KB)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) pro testování

## Licence
NativeWebApp je svobodný software: můžete ho používat, zkoumat, sdílet a vylepšovat dle libosti. Je licencován pod [GNU General Public License v3.0](LICENSE), jak ji publikuje Free Software Foundation. NativeWebApp je založen na [Native Alpha for Android](https://github.com/cylonid/NativeAlphaForAndroid) od autora cylonid; změny jsou dokumentovány v [seznamu změn](changelog.md). Zabalený modul `adblock-client` obsahuje části blokovacího enginu reklam DuckDuckGo, licencovaného pod Apache License 2.0, se zachovanými poznámkami o autorských právech.

## Licenční smlouva s koncovým uživatelem
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
