
# CHANGELOG (slovenščina)

Ta dokument vsebuje novosti trenutne izdaje v slovenščini. Celotna zgodovina (angleško): changelog.md

## Version 1.17.8

- Popravek: Ko nativni preskus zadetka vrne UNKNOWN_TYPE, se za dolg pritisk na sliko doda omejen rezervni mehanizem DOM; upoštevata se samo vizualno zadeti element in njegove podrejene slike z vidnim pravokotnikom, ki vsebuje točko dotika, sprejemajo pa se samo naslovi HTTP(S); nativno prepoznavanje slik ter obstoječi prenosi PDF in blob: ostanejo nespremenjeni, dejanski učinek pa je treba še potrditi v napravi (refs #389)

## Version 1.17.7

- Sprememba: DOM-diagnostika za manjkajoči vnos »Shrani sliko« je razširjena s skladom elementov, URL-jem strani in dodatnim merjenjem ob začetku dotika; prvotni rezultat se začasno shrani do odprtja menija, delovanje menija in prenosov ostane nespremenjeno, dejanski vzrok v napravi pa je treba še naprej potrditi (refs #389)

## Version 1.17.6

- Sprememba: dodana DOM-diagnostika za manjkajoči vnos »Shrani sliko«; položaj dotika, veriga elementov in kandidati za slike se zabeležijo v izbirni diagnostični dnevnik brez spreminjanja delovanja menija ali prenosov; dejanski vzrok v napravi je treba še potrditi (refs #389)

## Version 1.17.5

- Sprememba: dodana diagnostika za manjkajoči vnos »Shrani sliko« in zavračanje praznih URL-jev slik; dejanski vzrok v napravi je treba še potrditi na podlagi zabeleženih podatkov HitTest (refs #389)
- Sprememba: dodana diagnostika viewporta in preprečeno dvojno uveljavljanje že obdelanih insetov okna; dejanski vzrok in učinek v napravi je treba še potrditi (refs #390)

## Version 1.17.4

- Novost: Nastavitve blokade oglasov zdaj ponujajo gumb »Posodobi seznam filtrov«. Ta takoj znova prenese vse konfigurirane sezname filtrov, prikaže potek, uspeh ali napako in je med posodabljanjem onemogočen (refs #385)

## Version 1.17.3

- Popravek: Interni dnevnik sprememb zdaj podpira obe predponi oznak, uporabljeni v jezikovnih datotekah; razdelka 1.17.1 in 1.17.2 znova prikazujeta svoje vnose, starejša zgodovina pa ostaja berljiva (refs #381)

## Version 1.17.2

- Novo: Globalne nastavitve spletnih aplikacij zdaj ponujajo privzeti peskovnik za nove spletne aplikacije. Vrednost se uporabi natanko enkrat ob ustvarjanju; obstoječe spletne aplikacije ostanejo nespremenjene, stikala posameznih aplikacij in v orodni vrstici pa ohranijo dosedanje delovanje (refs #377)

## Version 1.17.1

- Novo: Stikalo peskovnika je znova na voljo za posamezno spletno aplikacijo in globalno v orodni vrstici. Izolirane spletne aplikacije ohranijo lasten profil WebView; po potrjeni izklopu izolacije se uporabi skupni privzeti profil brez brisanja obstoječih podatkov profila (refs #360, refs #372)
- Popravek: Naslovi novic zdaj uporabljajo odzivne velikosti pisave in ročno deljenje besed, kar preprečuje prelome sredi besed brez vidnega vezaja; popravljena je tudi nemška tipkarska napaka v besedilu EULA (refs #367)

## Version 1.17.0

* Sprememba: Spletne aplikacije zdaj uporabljajo ločene profile WebView prek AndroidX Multi-Profile namesto prejšnjega procesnega peskovnika. Ker ta posodobitev zažene vsako spletno aplikacijo s svežim profilom, je piškotke in podatke spletišč treba enkrat znova zgraditi, zato se boste morda morali znova prijaviti. Nastavitve vaših spletnih aplikacij ostanejo nespremenjene (refs #246)

## Version 1.16.7

* Popravek: Obnovitev spletnih aplikacij iz celotne varnostne kopije zdaj ohrani stanje peskovnika; aplikacije s peskovnikom prejmejo nov ID vsebnika namesto ponovne uporabe uvoženega ID-ja, aplikacije brez peskovnika pa prejmejo NO_CONTAINER (refs #357)
* Sprememba: Odstranjeni so eksperimentalna gesta s tremi prsti, njeno stikalo in vse povezane kodne poti; vodoravna navigacija z dvema prstoma in osveževanje s potegom z enim prstom ostaneta nespremenjena (refs #355)

## Version 1.16.6

* Popravek: WebView zdaj prejme celoten tok dotikov; stabilni ID-ji kazalnikov, prevlada smeri in zatiranje pinch geste preprečujejo napačno navigacijo nazaj in podvojena dejanja gest, medtem ko horizontalna navigacija z dvema in tremi prsti ostane ohranjena (refs #351)
* Sprememba: navpično ponovno nalaganje z dvema prstoma je zamenjano s povlekem z enim prstom navzdol na vrhu strani z obstoječo nastavitvijo ponovnega nalaganja; vidni gumbi za povečavo so skriti, kazalnik osveževanja pa se konča ob zaključku nalaganja strani, napaki glavnega okvira in pri 100 % (refs #351)

## Version 1.16.5

* Popravek: trajno posredovanje dotikov ostane nameščeno tudi ob zamenjavi zunanjega dotiknega poslušalca WebView, zato navigacija in ponovno nalaganje z dvema prstoma delujeta tudi z vidnimi kontrolami za zumiranje; pragi gest, smeri, odločitve o porabi, navigacija, ponovno nalaganje in displayZoomControls ostanejo nespremenjeni (refs #343)

## Version 1.16.4

* Sprememba: Diagnostična izdaja za sledenje dotikovnim dogodkom od obdelave v dejavnosti prek vsebnikov, WebView, poslušalca in pomočnika za geste do izvedbe dejanja in nalaganja strani; ID-ji gest, zaporedne številke, podatki kazalnikov in omejeni povzetki gibov se beležijo za vsak proces brez spreminjanja delovanja gest (refs #339, refs #331, refs #341)

## Version 1.16.3

* Sprememba: Diagnostična izdaja za zožitev posredovanja dotikovnih dogodkov pri prijavljeni težavi z večprstnimi gestami; dogodki dejavnosti in poslušalca, fokus okna in vidnost pogleda se zdaj beležijo, rutinsko beleženje nalaganja podatkov je odstranjeno, sočasni zapisi v dnevnik pa so sinhronizirani brez spremembe delovanja gest (refs #331, refs #336)

## Version 1.16.2

* Sprememba: Diagnostična izdaja za prijavljeno težavo z večprstnimi gestami; dotikovni dogodki, odločitve gest in izvedena dejanja se zdaj brez spremembe delovanja beležijo v izbirni diagnostični dnevnik (refs #331)

## Version 1.16.1

* Popravek: Lokalizirani dnevniki sprememb v aplikaciji so po v1.16.0 še vedno prikazovali prejšnjo različico; jezikovne datoteke se zdaj vzdržujejo v korenu repozitorija in jih združi CI, zato vsak jezik znova prikaže trenutni razdelek (fixes #321)
* Sprememba: Statična analiza kode z Detekt in Android Lint zdaj poteka v CI z zamrznjenimi osnovnimi vrednostmi (baseline); nove najdbe ustavijo gradnjo, obstoječe pa so zabeležene v datotekah baseline (refs #324)
* Sprememba: Odločitvena logika zaslona WebView je zdaj pokrita s hermetičnimi testi za sandbox in vsebnike, večprstne geste in vstavke oken (window insets); logika je bila brez spremembe delovanja prenesena v preskusljive pomočnike (refs #249)

## Version 1.16.0

* Novo: šifrirana popolna varnostna kopija: vse spletne aplikacije skupaj z njihovimi nastavitvami in vrstnim redom ter globalne nastavitve je mogoče izvoziti v eno z geslom zaščiteno datoteko in uvoziti na isti ali drugi napravi; ključ je izpeljan z Argon2id, datoteka je šifrirana z AES-256-GCM, uvožene spletne aplikacije se vedno ustvarijo kot novi vnosi in obdržijo svoj prvotni naslov (resolves #273)
* Novo: opomniki za varnostne kopije: če je bil zadnji izvoz popolne varnostne kopije pred več kot 30 dnevi, aplikacija prikaže diskretno opozorilo, naj se ustvari nova šifrirana varnostna kopija; opomnik je v nastavitvah mogoče trajno izklopiti, podatki nikoli ne zapustijo naprave (resolves #262)

## Version 1.15.6

* Sprememba: notranja preureditev zaslona WebView: obrtava prenosov, pogovorno okno SSL opozorila in povratni klici WebView so zdaj v ločenih modulih; vedenje in vmesnik sta nespremenjena (refs #268)
* Sprememba: preostali sklici na ime izvornega projekta so bili odstranjeni iz novic v aplikaciji, datotek README, changelogov in naslova deljenja v nastavitvah (resolves #308)

## Version 1.15.5

* Popravek: mreža ploščic se med pomikanjem in med sistemskimi posnetki pomikanja ne preklaplja več vidno med različnimi števili stolpcev; začasno število stolpcev se zdaj oceni iz širine okna namesto iz nič, neuresničenih širin seznama se ne upošteva, vsaka dejanska sprememba števila stolpcev pa se zapiše v diagnostični dnevnik (popravlja ugotovitev novega preizkusa na napravi popravka mreže v1.15.4, refs #260)

## Version 1.15.4

* Popravek: na razširjenih zaslonih (od 840 dp, npr. tablični in zložljivi zasloni ležeče) mreža ploščic v seznamovnem podoknu dvopaneelnega načina zdaj število stolpcev izračuna iz lastne širine podokna namesto iz cele širine zaslona; prej so bile ploščice stisnjene v preveč ozkih stolpcev, tako da favikonov ni bilo več mogoče prepoznati, naslovi pa so bili odrezani (popravlja regresijo, ugotovljeno pri preizkusu naprave različice v1.15.3, refs #260)

## Version 1.15.3

* Sprememba: aplikacija ne zaklene več usmerjenosti zaslona v pokončni način; na telefonih, tablicah in zložljivih napravah sledi usmerjenosti naprave, obračanje zaslona pa ohranja sejo spletne aplikacije, saj se spremembe usmerjenosti obdelujejo brez ponovnega zagona dejavnosti (resolves #263)
* Popravek: prenosi z blob: URL-jev se zdaj dokončajo; prej so tiho spodleteli, ker sistemski DownloadManager ne more pridobiti naslovov blob, notranjih za brskalnik. Blob se prebere znotraj strani s pomočjo JavaScripta in shrani v mapo Prenosi; datoteke nad 64 MB se zavrnejo, ob izklopljenem JavaScriptu za spletno aplikacijo pa se prikaže opomba (resolves #265)
* Novost: dvopasovna postavitev na razširjenih zaslonih (840dp in več, npr. tablice in zložljive naprave v ležeči usmerjenosti): ploščice ostanejo levo, povlek ploščice desno odpre njene nastavitve v desnem pasu, tapnanje pa še vedno odpre spletno aplikacijo; na manjših zaslonih aplikacija ohranja dosedanjo enopasovno postavitev (resolves #260)

## Version 1.15.2

* Novo: ko se glavna vsebina strani ne naloži (na primer brez povezave), aplikacija namesto prazne strani prikaže lokalizirano stran z napako in gumbom za ponovni poskus; napake posameznih pod-virov se ne upoštevajo (resolves #264)
* Novo: favikone se shranjujejo v predpomnilnik za sedem dni; predpomnjen ikon se prikaže takoj, neuspešna osvežitev obdrži prejšnjega, ob izklopu spletne aplikacije pa se njen predpomnilnik izbriše (resolves #250)
* Novo: seja spletne aplikacije se obnovi, ko je Android proces v ozadju končal; stran se nadaljuje tam, kjer je končala, hladen zagon pa še vedno odpre osnovni naslov (resolves #247)
* Sprememba: TalkBack: gumb za dodajanje, navigacija nazaj in ploščice spletnih aplikacij naznanijo lokalizirane oznake, ploščica izgovori ime spletne aplikacije, gumbi za iskanje na strani pa izpolnjujejo najmanjšo mero 48dp (resolves #251)
* Sprememba: okrepitev CI: objava zahteva prost tag, izpolnjen razdelek dnevnika sprememb in odprto izdajo-issue; vsak zagon preveri pariteto ključev, oznak mest in CDATA prevodnih datotek (resolves #283)

## Version 1.15.1

* Novo: URL, deljen iz druge aplikacije prek Androidovega menija za deljenje, odpre pogovorno okno za dodajanje spletnega mesta z vnaprej izpolnjenim URL-jem (resolves #266)
* Novo: diskretno preverjanje posodobitev na strani z informacijami; enkrat na dan aplikacija pošlje poizvedbo javnemu API-ju GitHub in prikaže obvestilo, ko je na voljo novejša različica (resolves #248)
* Popravek: odpiranje datoteke PDF brez nameščenega pregledovalnika PDF ne povzroči več sesutja; sporočilo opozori na manjkajoči pregledovalnik (resolves #267)
* Sprememba: diagnostični dnevnik ne beleži več pomena brez vrednosti maxID (resolves #259)

## Version 1.15.0

* Sprememba: zaslon uporabljenih knjižnic temelji na AboutLibraries 15.3.0 z modernim vmesnikom Compose (temen način in vgrajeno iskanje) (resolves #153)
* Popravek: seznam prednastavitev uporabniškega agenta ne prikazuje več vizualno identičnih vnosov večkrat (resolves #269)
* Sprememba: stran O aplikaciji opozarja, da je zaslon uporabljenih knjižnic na voljo samo v angleščini (resolves #239)

## Version 1.14.1

* Popravek: pogovorno okno z novostmi se po posodobitvi znova prikaže; zastarelo pragovno število različice se pri zaporednih kodah nikoli ni sprožilo (resolves #235)
* Popravek: dnevnik sprememb v aplikaciji je prikazan v jeziku aplikacije; trenutna izdaja je prevedena, zgodovina ostaja v angleščini (resolves #236)
* Popravek: vnos pravilnika o zasebnosti na strani O aplikaciji odpre lokalizirano datoteko za jezik aplikacije (resolves #237)
* Popravek: orodna vrstica glavnega zaslona namesto običajne bele različice prikazuje barvno ikono aplikacije (resolves #238)

## Version 1.14.0

* Novo: jezik aplikacije je zdaj mogoče izbrati v nastavitvah; dvanajst jezikov in sistemska privzeta nastavitev, uporabljeno takoj (resolves #223)
* Novo: stran O aplikaciji je prikazana v izbranem jeziku (refs #172)
* Novo: pogovorno okno z novostmi je na voljo v desetih dodatnih jezikih; trenutna izdaja je prevedena, starejše novosti ostanejo v angleščini (refs #172)
* Novo: opisi v trgovini (naslov, kratko in polno besedilo) so na voljo v trinajstih jezikih (resolves #211)
* Novo: README in politika zasebnosti sta na voljo na GitHubu v dvanajstih jezikih (refs #213)
* Sprememba: vse slike blagovne znamke so ustvarjene iz enega novega logotipa; stari viri in imeni native_alpha so popolnoma odstranjeni (refs #210)
* Popravek: uvodni odstavki osnovnega README v angleščini so spet v angleščini (refs #227)

## Version 1.13.0

* Feature: the app interface is now fully translated into twelve languages (German, English (en-GB), Spanish (incl. es-AR overrides), Italian, Brazilian Portuguese, Hungarian, Slovenian, Croatian, Slovak, Czech, French and Ukrainian); missing keys fall back to the base language (refs #172, #215)
* Change: the privacy policy now names only an email address and the GitHub repository as contact (no postal data) and documents both favicon services the host name is sent to (DuckDuckGo icon service and Google favicon service) (refs #214)

## Version 1.12.2

* Fix: favicons now also load for sites where every previous fetch path fails (no DuckDuckGo icon entry, unreachable /favicon.ico, bot protection), through a fourth fallback that fetches the largest available icon from the Google favicon service as PNG (resolves #195)
* Change: failed favicon fetches now record their cause (exception class and message per fetch path) in the diagnostic log, so field reports show why a path failed (refs #196)

## Version 1.12.1

* Fix: crash when swiping to delete a web app (introduced in v1.12.0): the swipe handler now reports the removal as handled, so the list library no longer removes the outdated position itself; deleting the last tile no longer crashes and middle positions remove the correct entry (resolves #192)
* Fix: favicons delivered as ICO containers now work: the largest embedded PNG is extracted and stored, so the DuckDuckGo icon-service fallback and many /favicon.ico files succeed instead of failing silently (resolves #195)

## Version 1.12.0

* Feature: optional diagnostic log on the About page (off by default): timestamps data manager saves/loads, swipe deletions, add-dialog results and favicon fetch paths, bounded to the last 64 KB and shareable like the crash log (resolves #196)
* Fix: favicon downloads now require decodable image data; bot-protection HTML answers or undecodable .ico files no longer stop the fallback chain, so sites behind bot protection get at least the icon-service fallback (resolves #195)

## Version 1.11.0

* Change: dependency cleanup (refs #153): the unmaintained Hasher JitPack library is replaced by an in-house SHA-256 helper with an identical output format, so existing backups remain restorable; the unmaintained easypermissions library is replaced by in-house permission handling in the web view (behaviour unchanged)
* Change: process-phoenix 2.1.2 -> 3.0.0 (API unchanged) and androidx.biometric 1.1.0 -> 1.4.0; the biometric support check now uses the same authenticators set as the prompt
* Fix: the changelog is now available in-app from the About page, rendered from the repository changelog
* Fix: deleting a web app via the swipe gesture works again in every sorting mode; the entry is removed from the list immediately and stays deleted after an app restart (resolves #192)

## Version 1.10.4

* Fix: duplicate entries on the used-libraries screen are now merged into a single card. The previous configuration only linked duplicates internally, while the screen still rendered one card per artifact; entries with the same group and title are now genuinely merged (refs #175)

## Version 1.10.3

* Fix: the used-libraries list is reduced to the release runtime dependencies; test and build-only libraries (e.g. the two Mockito variants, Espresso, Robolectric) are no longer listed, duplicate entries are merged and platform/BOM entries are excluded. All licensed runtime libraries remain fully listed (resolves #175)
* Fix: the web app titles in the app drawer are no longer clipped at the bottom of the tile; the drag handle is now an overlay in the top right corner instead of consuming vertical space (resolves #176)

## Version 1.10.2

* Fix: the used-libraries screen opened but stayed empty. Since AboutLibraries 12.x the Gradle plugin no longer hooks the JSON generation into the Android build automatically, so the libraries definition file was missing from the APK; the .android plugin only exists for newer, Compose-only versions. The CI workflow now generates aboutlibraries.json (res/raw) before every build (resolves #155)

## Version 1.10.1

* Fix: the used-libraries screen crashed with a NoSuchFieldError since v1.9.1: Material 1.14.0 removed the colorControlNormal attribute from its generated R class while AboutLibraries' view UI still references it at runtime. The v1.9.4 nonTransitiveRClass fix did not address this root cause, as the missing field lives in the Material library's own R class. Material Components is pinned back to 1.12.0, the last verified working version (resolves #155)

## Version 1.10.0

* Feature: the user agent presets are refreshed automatically once a day directly in the app from whatismybrowser.com and cover more browsers (Opera, Vivaldi on all platforms, Yandex Browser, Brave); the selection is grouped by browser and platform with two-line entries and a trailing custom entry for manual input. Bundled presets remain as the offline fallback; a failed refresh never clears the list (resolves #140)
* Refactor: the product flavours (standard, extended, extendedGithub) are removed; the app is built as a single variant with the unchanged applicationId com.sickrager.nativewebapp, so existing installations update in place; all settings sections are always visible now and the dark mode flavour gate is gone (resolves #142)
* Tests: the former live-website favicon tests are replaced by hermetic fixture tests via network seams and CI runs the full unit test suite on every pull request (JDK 21). This uncovered and fixed a bug where meta-refresh redirects kept the trailing quote of the target URL and therefore failed (resolves #163)

## Version 1.9.4

* Fix: the used-libraries screen no longer crashes with a NoSuchFieldError on colorControlNormal. The crash report introduced in v1.9.3 identified the root cause: AboutLibraries' view UI resolves com.google.android.material.R$attr.colorControlNormal at runtime, which no longer exists under the AGP default of non-transitive R classes. android.nonTransitiveRClass=false restores transitive R classes; the long-term fix is the Compose-based AboutLibraries of #153 (resolves #155)

## Version 1.9.3

* Diagnostics: every uncaught crash is now persisted with timestamp and stacktrace to a private log file and can be shared from the About screen ("Send crash log") without adb; the system crash dialog remains unchanged (diagnostics for #155, resolves #159)

## Version 1.9.2

* Fix: the used-libraries screen crashed on opening. AboutLibraries is updated to 12.2.4 (app library and root plugin), the last release that still provides the view-based UI; the 13.x Compose-only jump remains a separate item of #153. A debug log in the click path (tag "NativeWebApp", adb logcat -s NativeWebApp) captures the cause if the crash persists (resolves #155)

## Version 1.9.1

* Dependencies updated to the current stable versions (resolves part of #153): gson 2.11.0 to 2.15.0, material 1.12.0 to 1.14.0, navigation 2.8.9 to 2.9.8, work-runtime 2.10.0 to 2.12.0, robolectric 4.14.1 to 4.18.1, mockito 5.17.0 to 5.25.0. The major version jumps (biometric, aboutlibraries, process-phoenix) are deliberately not part of this release and remain separate items of #153

## Version 1.9.0

* Feature: the web app list can now be sorted via the app menu: manual order (drag and drop), by name A-Z and Z-A with locale-aware collation, or by creation age newest first and oldest first. The drag handle is hidden in computed sorting modes, the selected mode is persisted globally, and the manual order is restored when switching back. Existing web apps receive the migration date as creation date (resolves #147)

## Version 1.8.1

* Namespace cleanup: the code namespace is now com.sickrager.nativewebapp instead of the original code namespace; all sources, tests, the manifest and the sandbox generator were moved accordingly. The applicationId, the sandbox process names and the stored preferences are unchanged, so existing installations update in place with all web apps, sandboxes and settings preserved. Copyright and license notices of the original project remain untouched (resolves #141)

## Version 1.8.0

* Publication metadata: the privacy policy now carries the contact data of the fork maintainer (Christian Neuherz, Graz) instead of the original project; the release workflow marks every published release as LATEST unless it is a beta; version bump to 1.8.0 concludes the Android 16 compatibility series (resolves #145)

## Version 1.7.19

* Cleanup of deprecated APIs without behaviour change: windowOptOutEdgeToEdgeEnforcement (no effect since Android 16) and statusBarColor (deprecated since API 35) removed from the theme, and the dead systemUiVisibility save/restore in the video fullscreen path removed from the WebViewActivity (resolves #137, resolves #138, resolves #139)

## Version 1.7.18

* Fix: under enforced edge-to-edge the system bar insets are now applied as padding on all remaining screens; the toolbar on the settings screens sits below the status bar again and the floating action button on the main screen sits above the navigation bar; the keyboard never covers input fields (resolves #135)

## Version 1.7.17

* Fix for the back gesture: android:enableOnBackInvokedCallback is now set in the manifest, so androidx registers the OnBackPressedDispatcher bridge with the OnBackInvoked API; the system back swipe therefore reaches the back handling again instead of finishing the activity (resolves #133)

## Version 1.7.16

* Fix: the back swipe gesture now navigates back in the page history again; the back handling was moved from the deprecated Activity.onBackPressed to the OnBackPressedDispatcher, because on Android 16+ (targetSdk 36+) the deprecated method is no longer invoked and the system closed the app instead (resolves #131)

## Version 1.7.15

* Fix for the fullscreen fix: under enforced edge-to-edge (Android 15+) the system bar insets are now applied as padding on the content view, so with fullscreen disabled the page is laid out inside the status and navigation bars and the keyboard never covers inputs (resolves #129)

## Version 1.7.14

* Fix: the per-web-app fullscreen switch now works as expected; with fullscreen disabled the status bar and navigation bar are always visible and the page no longer draws behind them under enforced edge-to-edge (resolves #127)

## Version 1.7.13

* App drawer: a short tap on the favicon now opens the web app as well, not only the title (resolves #125)

## Version 1.7.12

* Audit follow-ups (findings 4 to 7): exact host comparison when opening URLs externally, mailto links now open via ACTION_SENDTO, download file names from Content-Disposition are decoded and sanitised against path traversal, and the privacy policy documents the favicon retrieval including the DuckDuckGo icon service fallback (resolves #123)

## Version 1.7.11

* The web app list is now displayed as an app drawer: a responsive grid with at least two tiles per row, each tile showing the favicon and the title; swipe actions, tap-to-open and the long-press favicon refresh remain unchanged (resolves #121)

## Version 1.7.10

* Security hardening (audit finding 3): the web app list (URLs and per-web-app settings, SharedPreferences WEBSITEDATA) is excluded from ADB and cloud backups via explicit backup rules, so it can no longer be extracted from a backup (resolves #116)

## Version 1.7.9

* Security hardening (audit finding 2): WebView file access is now disabled unless the web app itself is a file:// target; the bundled error pages are served over the androidx WebViewAssetLoader instead of file:// URLs, so web content can no longer reach local files through the file scheme (resolves #115)
* Fixed a build error in the WebViewAssetLoader integration: the asset domain constant is DEFAULT_DOMAIN in the current androidx.webkit version (resolves #115)

## Version 1.7.8

* Security hardening (audit finding 1): the cleartext decision is now made explicitly and centrally in a network security config; mixed content is blocked by default and only relaxed for web apps whose user explicitly consented to HTTP (resolves #114)

## Version 1.7.7

* The user agent presets now carry readable labels with the browser version, e.g. "Chrome 158 (Linux)" or "Firefox 162 (macOS)", and a verified Vivaldi 8.1 (Windows) preset was added (source: whatismybrowser.com) (resolves #111)

## Version 1.7.6

* Favicons that are smaller than the display size are scaled up proportionally and center-cropped, so tiny icons no longer appear small in the web app list (resolves #107)

## Version 1.7.5

* Documentation overhaul: README, in-app About page and release notes now describe the app accurately; removed references to a Plus version, documented the APK download via the GitHub Releases page, updated version badges to Android 17 / API level 37, removed the unused NativeWebApp + string resource (resolves #103)
* Fixed a build error caused by the removed NativeWebApp + string resource: the toolbar now always uses the plain app name, as there is only one version of the app (resolves #106)
* Removed the leftover Spanish definition of the NativeWebApp + string resource, which broke the release build (fatal lint error ExtraTranslation, resolves #106)

## Version 1.7.4

* Favicon download with fallback chain for sites that do not serve an icon directly (e.g. facebook.com, hofer.at, geizhals.at): direct /favicon.ico download and the DuckDuckGo icon service are tried as fallbacks (resolves #102)

## Version 1.7.3

* The favicon of a web app in the list can be re-downloaded via a long press on its title (resolves #98)

## Version 1.7.2

* New web apps are now created with the sandbox enabled by default; existing web apps remain unchanged (resolves #97)

## Version 1.7.1

* New in the web app settings: the custom user agent field offers a selection of current browser user agent strings for Chrome, Edge, Firefox and Safari on desktop and mobile platforms, sourced from whatismybrowser.com (resolves #96)

## Version 1.7.0

* Final release of the Kotlin migration: all classes converted to Kotlin across the beta series 1.7.0.1-beta to 1.7.0.4-beta (progresses #32)

## Version 1.7.0.4-beta

* Kotlin migration stage 4 (final): WebViewActivity converted to Kotlin; the build-time sandbox copy generator (createWebViewclassN) now derives the eight container activity copies from the Kotlin source; with this stage the codebase is fully Kotlin and the final 1.7.0 release can follow; no user-facing changes (progresses #32)

## Version 1.7.0.3-beta

* Kotlin migration stage 3: ShortcutDialogFragment converted to Kotlin with identical public APIs; no user-facing changes (progresses #32)

## Version 1.7.0.2-beta

* Kotlin migration stage 2: DataManager converted to Kotlin with identical public APIs (properties surface as the same Java getters/setters); no user-facing changes (progresses #32)

## Version 1.7.0.1-beta

* Start of the Kotlin migration beta series (1.7.0.x-beta): eight utility and model classes converted to Kotlin with identical public APIs; no user-facing changes; the goal is a fully Kotlin codebase at 1.7.0 (progresses #32)

## Version 1.6.4

* Material You: wallpaper-based dynamic color on Android 12+ with the existing palette as fallback; the open-source libraries screen now uses the app's Material 3 theme; the status bar color follows the active theme instead of a fixed signature color (resolves #31)
* Rebranding cleanup: the update-news dialog and the error pages now show the new app logo instead of the outdated logo of the original project; news dialog version heading corrected and extended (resolves #68)

## Version 1.6.3

* The app now requires Android 17 (API level 37): minSdk raised from 28, compile and target SDK raised to 37; build toolchain migrated to Android Gradle Plugin 9.5.3 and Gradle 9.9.3 (required for API 37): built-in Kotlin replaces the Kotlin plugin, removed options dropped by AGP 9, resource-ID switch statements converted to if/else
* Removed obsolete version branches: pre-Android-10 storage-permission flow for downloads (the DownloadManager needs no storage permission), pre-R system bar code, pre-Q checks in the dark-mode helper and the popup menu; removed the now unused WRITE/READ_EXTERNAL_STORAGE permissions (resolves #30)

## Version 1.6.2

* Web app list: every entry now shows the website favicon, fetched directly from the site (jsoup, /favicon.ico fallback) and cached on disk; a colored letter avatar is displayed as fallback (resolves #40)

## Version 1.6.1

* New app icon: abstract geometric mark in violet tones on a light violet background (adaptive launcher icon, shortcut icon and launch screen logo)
* App accent color changed from red to violet (#8E24AA): the complete Material 3 palette (light and dark theme, medium and high contrast variants), the status bar color and the shortcut backgrounds were recolored; error, swipe-action and neutral greys are unchanged (resolves #29)

## Version 1.6.0
First stable release of NativeWebApp, summarizing all changes since v1.5.2 of the original project:

* Project renamed to NativeWebApp (new application ID com.sickrager.nativewebapp, installable alongside the original); About screen, launcher and news pages now reflect the fork
* Vendored adblock-client module with 16 KB page-size alignment (NDK 28): installation on modern 16 KB devices
* Robust adblock initialization: a failing engine no longer crashes the app at launch or when opening web apps
* Fixed the launch crash of web apps introduced by the application-ID change (activities are resolved via the Java package name)
* Fixed crashes: biometric access toggle, image/download saving, long-tap context menu, settings save screen, sandbox restart loops
* Context menu: image saving and a find-in-page search bar with match navigation and counting
* Security: Safe Browsing is enabled by default with a per-web-app switch; the SSL error dialog names the affected page
* Passkeys (WebAuthn) enabled through the native androidx.webkit Credential Manager integration; explicit WebView autofill for password managers
* Dependency updates: jsoup 1.24.1, androidx.webkit 1.14.0
* Continuous APK builds via GitHub Actions with a stable signing key (debug APKs install as updates); releases are published on the GitHub Releases page

Wichtiger Hinweis: NativeWebApp ist ein Hobbyprojekt. Die Software wird ohne Garantie und ohne Gewährleistung bereitgestellt (GPL-3.0); die APKs sind mit einem selbst erzeugten, nicht offiziellen Signaturzertifikat signiert.


## Version 1.5.17
* Passkeys (WebAuthn) are now enabled in the WebView through the native androidx.webkit Credential Manager integration, in browser mode so requests are made for the loaded websites (resolves #8, upstream issue #204)
* Both WebViews now explicitly participate in autofill, improving URL-based suggestions from password managers such as Bitwarden (resolves #8, upstream #121)
* androidx.webkit updated from 1.13.0 to 1.14.0

## Version 1.5.16
* Fixed the build failure of 1.5.15: the new find-in-page vector drawables contained only the path data instead of the complete vector XML

## Version 1.5.15
* New "Find in page" feature: the web view context menu offers a search bar with match navigation (previous/next), live match counting and highlighting via the WebView find API (resolves #7, upstream issue #155)

## Version 1.5.14
* Updated jsoup from 1.14.1 (2021) to 1.24.1, pulling in several years of security and robustness fixes for favicon and metadata retrieval; jsoup is used for icon/title fetching and PWA manifest parsing (resolves #6, upstream issue #161)

## Version 1.5.13
* Safe Browsing is no longer globally disabled: it is enabled by default and can be switched per web app in the expert settings (resolves #5, upstream issue #229)
* The SSL error dialog now names the affected page explicitly, so the warning is no longer mistaken for a certificate problem of the app itself (resolves #5, upstream #37/#43)

## Version 1.5.12
* CI now generates and commits a stable debug signing key on the first build; all subsequent debug APKs are signed identically and can be installed as updates over an existing installation (resolves #17)

## Version 1.5.11
* Fixed sandbox crashes and restart loops: web apps with sandbox enabled but without a valid container id (e.g. inherited from the global web app template) now run without sandbox instead of restarting endlessly or crashing (resolves #18)
* Hardened SandboxManager: container and sandbox ids are validated before array access, and a missing web app during unregistration no longer crashes
* The global web app template can no longer advertise sandbox usage to inheriting web apps

## Version 1.5.10
* Fixed a regression from 1.5.9 where the context menu was never shown again after its first use (the popup menu reference was never reset)
* Added a "Save image" entry to the context menu when the long press hit an image; the download logic was extracted from the DownloadListener and is reused for image saving (resolves #19)
* Cookie header is only added to download requests when cookies exist for the URL

## Version 1.5.9
* Fixed crashes when saving images and downloads: aborting the download when the URL cannot be parsed instead of crashing on a null request, plus a null-safe MIME type check (resolves #3, upstream issue #109)
* Fixed crashes when long-pressing: the context menu now resolves menu items by ID with null checks instead of fixed index positions, and guards against a missing anchor view (resolves #3, upstream issue #115)
* Fixed crashes on the settings save screen: null-safe handling of app tasks and running app processes when closing web apps and killing sandbox processes (resolves #3, upstream issue #105)

## Version 1.5.8
* Fixed a compilation error in the biometric switch refactoring of 1.5.7 (self-referencing listener variable)

## Version 1.5.7
* Reimplemented the biometric access restriction toggle in the activity layer: the switch no longer races between data-binding listener and BiometricPrompt callback, fixing the crash when toggling it (resolves #1, upstream issue #230)

## Version 1.5.6
* Adblock diagnostics in the web view context menu now show the last filter list update time instead of the misleading "has downloaded" flag

## Version 1.5.5
* Updated in-app news pages (de/en) to reflect the NativeWebApp fork, new application ID, 16 KB page-size support and robust adblock initialization

## Version 1.5.4
* Robust adblock engine initialization: a failing or missing adblock engine no longer crashes the app at launch or when opening web apps; the app falls back to the plain WebView (resolves #2, upstream issue #180)

## Version 1.5.3
* Project renamed to NativeWebApp; About screen, privacy policy link and GitHub references now point to sickrager/NativeWebApp
* Vendored adblock-client module with 16 KB page-size alignment (NDK 28), fixing installation on 16 KB devices (resolves #4)
* Continuous APK builds via GitHub Actions

## Version 0.85.1
* Fixed an issue where the app could not restore a backup properly
* Fixed an issue where an unavailable favicon led to a crash during favicon retrieval 
## Version 0.85
* Custom icons supported
* Progress bar indicating reload added
* Custom user-agent option added
* Periodical page refresh option added
* Several minor fixes, e.g., new LibAdblockWebView version (causing a larger APK size)

## Version 0.84
* Web App label on mainscreen can be changed by user
* File downloads are supported
* Location access is supported (experimental)

## Version 0.83
* Multiple Web Apps will be kept open in background (similar to opened tabs in a mobile browser). This behaviour is limited by system settings and your device's RAM.
* Backup & Restore of NativeWebApp settings + Web Apps
* Refined "Go Back" behaviour to get back to NativeWebApp Main Screen from an openend Web App.
* New multi-touch gesture (two-finger down) to reload page.
 
## Version 0.82.1
* Removed Google Play Services dependency for displaying used open-source libraries to comply with F-Droid policy

## Version 0.82
* HTTP connection handling: Added an option "Allow HTTP" on Web App level. Upon establishing a HTTP connection for the first time, the user gets a prompt and can decide to allow HTTP within the currently opened Web App (i.e., the user will not get prompted again).
* SSL error handling: Alert dialog is shown, the user is advised to leave.
* Data savings: Added options to send "Save-data" HTTP header and to block the loading of images.
* Redesigned and restructured the Web App Settings + Global Settings page.
* Added PayPal donation button to About page.


