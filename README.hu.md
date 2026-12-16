# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

A NativeWebApp bármilyen weboldalt teljes képernyős, keret nélküli webalkalmazássá alakít az Android rendszer WebView-jának segítségével. Minden webalkalmazás megtartja a saját beállításait, és a kezdőképernyőn elérhető parancsikonról indítható, pontosan úgy, mint egy natív alkalmazás.

Ez a projekt a cylonid által készített [Native Alpha](https://github.com/cylonid/NativeAlphaForAndroid) karbantartott forkja, NativeWebApp névre átnevezve. A teljes eredeti kód a GNU General Public License v3.0 alatt áll; ez a fork teljes egészében megtartja a licencet és az eredeti szerzői jogi megjegyzéseket. A módosítások a [changelog](changelog.md) fájlban vannak dokumentálva.

## Nyelvek

Ez a README más nyelveken is elérhető: [English](README.md), [Deutsch](README.de.md), [Español](README.es.md), [Português (Brasil)](README.pt.md), [Slovenščina](README.sl.md), [Hrvatski](README.hr.md), [Slovenčina](README.sk.md), [Čeština](README.cs.md), [Italiano](README.it.md), [Français](README.fr.md), [Українська](README.uk.md).

## Mit csinál

A NativeWebApp weboldalanként egy-egy webalkalmazást jelenít meg egy keret nélküli, teljes képernyős ablakban, amelyet az Android rendszer WebView-ja működtet. Minden webalkalmazás külön bejegyzés az alkalmazásban, rögzíthető a launcherben saját, nagy felbontású ikonnal rendelkező parancsikonként, és saját konfigurációval rendelkezik:

* alkalmazásfiók-stílusú webalkalmazás-lista: egy reszponzív rács soronként több webalkalmazást mutat; a favicon vagy a cím megkoppintása megnyitja a webalkalmazást; pöccintések eltávolítanak egy webalkalmazást vagy megnyitják a beállításait
* rendezhető webalkalmazás-lista: kézi sorrend húzással, név vagy létrehozás dátuma szerint, az alkalmazás menüjéből választható
* JavaScript, sütik és harmadik feles sütik
* opcionális reklámblokkoló felhasználó által választható szűrőlistákkal (legfeljebb 8 forrás)
* sandbox-tároló: a webalkalmazás teljesen elkülönült folyamatban fut, így a sütik és az adatok nem kerülnek megosztásra; ugyanannak a weboldalnak több párhuzamos bejelentkezése lehetséges
* user agent, beleértve a jelenlegi böngészőkhöz tartozó user agent karakterláncok válogatását, amely naponta egyszer automatikusan frissül közvetlenül az alkalmazásban (whatismybrowser.com), és böngészőnként illetve platformonként csoportosul (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser asztali és mobil platformokon), plusz egy egyéni bejegyzés kézi bevitelhez
* hely-, kamera- és mikrofonhozzáférés
* webalkalmazásonkénti teljes képernyős mód: kikapcsolt állapotban az állapot- és navigációs sávok láthatók maradnak
* sötét mód, asztali mód, munkamenet-visszaállítás és indítási viselkedés
* webalkalmazásonkénti biometrikus hozzáférés-védelem

További kiemelt funkciók:

* a faviconok automatikusan letöltődnek, és a webalkalmazás címén hosszan tartva bármikor újra letölthetők; egy tartalék lánc (közvetlen /favicon.ico-letöltés és a DuckDuckGo ikonszolgáltatás) fedi le azokat az oldalakat, amelyek nem szolgáltatnak közvetlenül ikont; a kis ikonok a megjelenítési méreterre nagyíthatók
* navigáció többujjas gesztusokkal és a rendszer vissza-gesztusával (egy oldal visszafelé az előzményekben)
* kioskmód és időszakra kényszerített sötét mód
* keresés az oldalon, a találatok közötti navigációval; kép mentése a helyi menüből
* a Safe Browsing alapértelmezetten bekapcsolva, webalkalmazásonkénti kapcsolóval, és egyértelmű SSL-hiba párbeszédablak
* explicit hálózati biztonsági konfiguráció: a vegyes tartalom alapértelmezetten blokkolva, és csak kifejezett HTTP-hozzájárulással rendelkező webalkalmazásoknak engedélyezett
* a WebView fájlhozzáférése letiltva, kivéve, ha a webalkalmazás file:// cél; a csomagban lévő hibaoldalak az androidx WebViewAssetLoaderen keresztül kerülnek kiszolgálásra
* a webalkalmazás-lista (URL-ek és webalkalmazásonkénti beállítások) explicit biztonsági mentési szabályokkal ki van zárva az ADB- és felhőmentésekből
* a külső URL-ek megnyitása pontos host-összehasonlítást használ (egyező vagy altartomány); a mailto hivatkozások ACTION_SENDTO-val nyílnak; a letöltött fájlnevek dekódolva és tisztítva
* passkey-ek (WebAuthn) és javított jelszókezelő-integráció

## Verziók

Pontosan egy NativeWebApp-verzió létezik, mégpedig az, amelyik ebből a tárolóból készül. Nincs Plus kiadás, nincs fizetős változat és nincs korlátozott funkciószámú build; minden fent felsorolt funkció benne van. Az APK saját készítésű, nem hivatalos aláíró tanúsítvánnyal van aláírva.

## Letöltés

Előre elkészített APK-k minden kiadáshoz elérhetők a [GitHub Releases oldalon](https://github.com/sickrager/NativeWebApp/releases). Az aktuális verzió mindig a [legutolsó kiadásként](https://github.com/sickrager/NativeWebApp/releases/latest) érhető el. Töltse le az APK-t, vigye át az eszközére, és telepítse (az ismeretlen forrásból történő telepítés engedélyezésével). Az alkalmazásazonosító `com.sickrager.nativewebapp`, így az alkalmazás az eredeti Native Alpha mellett telepíthető.

Alternatívaként építse meg maga Android Studióval vagy a mellékelt GitHub Actions-munkafolyamattal (az artifactok az "Actions" fül alatt jelennek meg).

## Rendszerkövetelmények

* Android 17 (37-es API-szint) vagy újabb
* naprakész Android rendszer WebView; a NativeWebApp a rendszer WebView-jára támaszkodik, saját böngészőmotort nem tartalmaz

## Jelentős eltérések az upstreamtől

* A natív reklámblokkoló motor a tárolón belül, 16 KB-os lapméret-igazítással (NDK 28) épül, így az alkalmazás modern 16 KB-os eszközökre telepíthető és a Google Play számára elfogadható.
* Automatizált APK-építések GitHub Actions-szel minden push esetén, stabil aláírókulccsal és automatikus kiadás-közzététellel.
* A teljes kódbázis Kotlinra migrálva.

## Gyakori kérdések

<details>
<summary>K: Miért van szükségem erre az alkalmazásra, ha bármely mobil böngésző ugyanezt tudja?</summary>
A mobil böngészők általában csak akkor tudnak natív megjelenésű parancsikont létrehozni, ha a weboldal PWA-manifesztet kínál. A legtöbb weboldal nem kínál. Ráadásul egy hagyományos böngészőben weboldalanként nem állíthatók be különböző beállítások.
</details>

<details>
<summary>K: Tarthatom ugyanannak a weboldalnak több párhuzamos bejelentkezését?</summary>
Igen, a sandbox funkcióval.
</details>

<details>
<summary>K: Ez az alkalmazás saját böngészőmotorral rendelkező böngésző?</summary>
Nem. A rendszerbe épített Android WebView-ra támaszkodik. Tartsa mindig naprakészen a WebView implementációját.
</details>

<details>
<summary>K: Létezik Plus vagy fizetős verzió több funkcióval?</summary>
Nem. Csak egy NativeWebApp-verzió létezik, amely ebből a tárolóból készül, és minden funkciót tartalmaz. Előre elkészített APK-k a Releases oldalon érhetők el.
</details>

<details>
<summary>K: Honnan szerezhetem be az APK-t?</summary>
A tároló GitHub Releases oldaláról, vagy maga építve meg. Lásd fent a Letöltés szakaszt.
</details>

## Jelentős használt könyvtárak
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (a tárolóban, 16 KB-ra igazítva)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) teszteléshez

## Licenc
A NativeWebApp szabad szoftver: szabadon használhatja, tanulmányozhatja, megoszthatja és fejlesztheti. A [GNU General Public License v3.0](LICENSE) alatt áll, a Free Software Foundation által közzétéve. A NativeWebApp a cylonid által készített [Native Alpha for Android](https://github.com/cylonid/NativeAlphaForAndroid) programon alapul; a módosítások a [changelog](changelog.md) fájlban dokumentáltak. A beépített `adblock-client` modul a DuckDuckGo reklámblokkoló motorjának részeit tartalmazza, Apache License 2.0 alatt, a szerzői jogi megjegyzések megőrzésével.

## Végfelhasználói licencszerződés
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
