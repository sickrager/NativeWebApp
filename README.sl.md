# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

NativeWebApp spremeni katero koli spletno stran v celozaslonsko spletno aplikacijo brez okvirjev s pomočjo sistemskega WebView-a Androida. Vsaka spletna aplikacija obdrži svoje nastavitve in jo je mogoče zagnati z bližnjico na domačem zaslonu, tako kot izvorno aplikacijo.

Ta projekt je vzdrževani cep (fork) projekta [Native Alpha](https://github.com/cylonid/NativeAlphaForAndroid) avtorja cylonid, preimenovan v NativeWebApp. Vsa izvorna koda je licencirana pod GNU General Public License v3.0; ta cep licenco in izvorne navedbe avtorskih pravic ohranja v celoti. Spremembe so dokumentirane v [dnevniku sprememb](changelog.md).

## Jeziki

Ta README je na voljo tudi v drugih jezikih: [English](README.md), [Deutsch](README.de.md), [Español](README.es.md), [Português (Brasil)](README.pt.md), [Magyar](README.hu.md), [Hrvatski](README.hr.md), [Slovenčina](README.sk.md), [Čeština](README.cs.md), [Italiano](README.it.md), [Français](README.fr.md), [Українська](README.uk.md).

## Kaj počne

NativeWebApp prikaže eno spletno stran na spletno aplikacijo v celozaslonskem oknu brez okvirjev, ki ga poganja sistemski WebView Androida. Vsaka spletna aplikacija je ločen vnos v aplikaciji, lahko je pripeta v zaganjalnik kot bližnjica s svojo ikono visoke ločljivosti in ima svojo konfiguracijo:

* seznam spletnih aplikacij v slogu predala z aplikacijami: odzivna mreža prikaže več spletnih aplikacij na vrstico; dotik favikone ali naslova odpre spletno aplikacijo; potezi pomikanja odstranita spletno aplikacijo ali odpreta njene nastavitve
* razvrščljiv seznam spletnih aplikacij: ročni vrstni red z vlečenjem, po imenu ali po datumu ustvarjanja, izbirljiv v meniju aplikacije
* JavaScript, piškotki in piškotki tretjih oseb
* neobvezen zaviralcev oglasov s uporabniško izbranimi seznami filtrov (do 8 virov)
* vsebnik peska: spletna aplikacija teče v popolnoma ločenem procesu, zato se piškotki in podatki ne delijo; več prijav v isto spletno stran je mogočih
* uporabniški agent, vključno z izbiro aktualnih nizov uporabniških agentov brskalnikov, ki se samodejno osvežuje enkrat na dan neposredno v aplikaciji (whatismybrowser.com) in je razvrščen po brskalniku in platformi (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser na namiznih in mobilnih platformah), ter lasten vnos za ročni vnos
* dostop do lokacije, kamere in mikrofona
* celozaslonski način na spletno aplikacijo: ko je izklopljen, ostaneta vrstici stanja in navigacije vidni
* temni način, namizni način, obnavljanje seje in vedenje ob zagonu
* biometrična zaščita dostopa na spletno aplikacijo

Dodatne izpostavljene funkcije:

* favikone se pridobijo samodejno in jih je mogoče kadar koli znova prenesti z dolgim pritiskom na naslov spletne aplikacije; veriga rezervnih poti (neposreden prenos /favicon.ico in ikonska storitev DuckDuckGo) pokriva strani, ki ikone ne ponudijo neposredno; majhne ikone se povečajo na velikost prikaza
* navigacija z večprstnimi gestami in sistemskim gumbom za nazaj (ena stran nazaj po zgodovini)
* kiosk način in vsiljeni temni način za časovno obdobje
* iskanje po strani z navigacijo med zadetki, shranjevanje slik prek kontekstnega menija
* Safe Browsing privzeto vklopljen z stikalom na spletno aplikacijo in jasno pogovorno okno napak SSL
* izrecna konfiguracija omrežne varnosti: mešana vsebina je privzeto blokirana in dovoljena le za spletne aplikacije z izrecnim soglasjem HTTP
* dostop WebView do datotek je onemogočen, razen če je spletna aplikacija cilj file://; priložene strani napak se strežejo prek androidx WebViewAssetLoader
* seznam spletnih aplikacij (URL-ji in nastavitve na aplikacijo) je z izrecnimi pravili iz varnostnih kopij ADB in v oblaku izključen
* odpiranje zunanjih URL-jev uporablja natančno primerjavo gostiteljev (enak ali poddomena); povezave mailto se odprejo prek ACTION_SENDTO; imena prenesenih datotek se odkodirajo in očistijo
* ključi WebAuthn (passkeys) in izboljšana integracija z upraviteljem gesel

## Različice

Obstaja natanko ena različica NativeWebApp, in to je tista, zgrajena iz tega repozitorija. Ni izdaje Plus, plačljive različice ali gradnje z omejenimi funkcijami; vse zgoraj naštete funkcije so vključene. APK je podpisan s samoustvarjenim, neuradnim podpisnim certifikatom.

## Prenos

Vnaprej zgrajene datoteke APK so objavljene za vsako izdajo na [strani GitHub Releases](https://github.com/sickrager/NativeWebApp/releases). Trenutna različica je vedno na voljo kot [zadnja izdaja](https://github.com/sickrager/NativeWebApp/releases/latest). Prenesite njeno datoteko APK, jo prenesite na napravo in namestite (z dovoljenjem namestitve iz neznanih virov). ID aplikacije je `com.sickrager.nativewebapp`, zato jo je mogoče namestiti poleg izvornega Native Alpha.

Lahko pa jo zgradite sami z Android Studiom ali prek vključenega poteka dela GitHub Actions (artefakti se prikažejo pod zavihkom "Actions").

## Sistemske zahteve

* Android 17 (raven API 37) ali novejši
* posodobljen sistemski WebView Androida; NativeWebApp se zanaša na sistemski WebView in ne prinaša lastnega brskalniškega pogona

## Opazne razlike od izvornega projekta

* Izvorni zaviralcev oglasov je zgrajen v repozitoriju s poravnavo strani 16 KB (NDK 28), kar aplikacijo naredi namestljivo na sodobnih napravah s 16 KB in sprejemljivo za Google Play.
* Samodejne gradnje APK prek GitHub Actions ob vsakem potisku, s stabilnim podpisnim ključem in samodejnim objavljanjem izdaj.
* Celotna kodbna baza je prenešena v Kotlin.

## Pogosta vprašanja

<details>
<summary>V: Zakaj bi potreboval to aplikacijo, če lahko enako stori kateri koli mobilni brskalnik?</summary>
Mobilni brskalniki lahko bližnjice z izvornim videzom običajno ustvarijo le, če spletna stran ponuja manifest PWA. Večina jih ne. Poleg tega v običajnem brskalniku ni mogoče nastaviti različnih nastavitev za posamezno spletno stran.
</details>

<details>
<summary>V: Ali lahko ohranim več prijav v isto spletno stran?</summary>
Da, s funkcijo peska.
</details>

<details>
<summary>V: Je ta aplikacija samostojni brskalnik z lastnim pogonom?</summary>
Ne. Zanaša se na v sistem vgrajeni WebView Androida. Svojo implementacijo WebView vedno držite posodobljeno.
</details>

<details>
<summary>V: Obstaja različica Plus ali plačljiva različica z več funkcijami?</summary>
Ne. Obstaja samo ena različica NativeWebApp, zgrajena iz tega repozitorija, in vsebuje vse funkcije. Vnaprej zgrajene datoteke APK so na voljo na strani Releases.
</details>

<details>
<summary>V: Kje dobim datoteko APK?</summary>
Na strani GitHub Releases tega repozitorija ali z lastno gradnjo. Glejte zgornji razdelek Prenos.
</details>

## Opazne uporabljene knjižnice
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (vključen v repozitorij, poravnan na 16 KB)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) za testiranje

## Licenca
NativeWebApp je prosto programje: lahko ga uporabljate, preučujete, delite in izboljšujete po želji. Licenciran je pod [GNU General Public License v3.0](LICENSE), kot jo objavlja Free Software Foundation. NativeWebApp temelji na projektu [Native Alpha for Android](https://github.com/cylonid/NativeAlphaForAndroid) avtorja cylonid; spremembe so dokumentirane v [dnevniku sprememb](changelog.md). Vključeni modul `adblock-client` vsebuje dele zaviralca oglasov DuckDuckGo, licenciranega pod Apache License 2.0, z ohranjenimi navedbami avtorskih pravic.

## Licenčna pogodba za končnega uporabnika
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
