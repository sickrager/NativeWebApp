
# CHANGELOG (čeština)

Tento dokument obsahuje novinky aktuálního vydání v češtině. Kompletní historie (anglicky): changelog.md

## Version 1.17.8

- Oprava: Pokud nativní test zásahu vrátí UNKNOWN_TYPE, doplní se pro dlouhé stisknutí obrázku omezený náhradní mechanismus DOM; zohlední se pouze vizuálně zasažený prvek a jeho podřízené obrázky s viditelným obdélníkem obsahujícím bod doteku a přijímají se pouze adresy HTTP(S); nativní rozpoznávání obrázků, stahování PDF a stávající stahování blob: zůstávají beze změny a skutečný účinek ještě bude nutné potvrdit na zařízení (refs #389)

## Version 1.17.7

- Změna: Diagnostika DOM pro chybějící nabídku „Uložit obrázek“ je rozšířena o hierarchii prvků, adresu URL stránky a další měření při zahájení doteku; prvotní výsledek se ukládá do mezipaměti až do otevření nabídky, chování nabídky a stahování zůstává nezměněno a skutečná příčina na zařízení se musí dále potvrdit (refs #389)

## Version 1.17.6

- Změna: Přidána diagnostika DOM pro chybějící nabídku „Uložit obrázek“; poloha doteku, hierarchie prvků a kandidátní obrázky se protokolují do volitelného diagnostického protokolu bez změny chování nabídky nebo stahování; skutečná příčina na zařízení se ještě musí potvrdit (refs #389)

## Version 1.17.5

- Změna: Přidána diagnostika chybějící nabídky „Uložit obrázek“ a odmítnutí prázdných adres URL obrázků; skutečnou příčinu na zařízení ještě bude nutné potvrdit podle protokolovaných údajů HitTest (refs #389)
- Změna: Přidána diagnostika viewportu a zabráněno dvojímu použití již zpracovaných insetů okna; skutečnou příčinu a účinek na zařízení ještě bude nutné potvrdit (refs #390)

## Version 1.17.4

- Novinka: Nastavení Adblockeru nyní nabízí tlačítko „Aktualizovat seznam filtrů“. Okamžitě znovu stáhne všechny nakonfigurované seznamy filtrů, zobrazí průběh, úspěch nebo chybu a během aktualizace je deaktivováno (refs #385)

## Version 1.17.3

- Oprava: Interní seznam změn nyní podporuje oba v jazykových souborech používané symboly odrážek; sekce 1.17.1 a 1.17.2 opět zobrazují své položky a starší historie zůstává čitelná (refs #381)

## Version 1.17.2

- Novinka: Globální nastavení webových aplikací nyní nabízejí výchozí sandbox pro nové webové aplikace. Hodnota se použije právě jednou při vytvoření; existující webové aplikace se nezmění a přepínače jednotlivých aplikací i na panelu nástrojů zachovají dosavadní chování (refs #377)

## Version 1.17.1

- Novinka: Přepínač sandboxu je opět k dispozici pro jednotlivé webové aplikace i globálně na panelu nástrojů. Izolované webové aplikace si zachovávají vlastní profil WebView; po potvrzeném vypnutí izolace se použije sdílený výchozí profil bez odstranění existujících dat profilu (refs #360, refs #372)
- Oprava: Nadpisy novinek nyní používají responzivní velikosti písma a ruční dělení slov, takže nedochází k zalomení uprostřed slov bez viditelného spojovníku; opraven je také překlep v německém textu EULA (refs #367)

## Version 1.17.0

* Změna: Webové aplikace nyní používají samostatné profily WebView prostřednictvím AndroidX Multi-Profile místo předchozího procesového sandboxu. Protože tato aktualizace spustí každou webovou aplikaci s novým profilem, je třeba soubory cookie a data webů jednou znovu vytvořit, takže se možná budete muset znovu přihlásit. Nastavení vašich webových aplikací zůstává zachováno (refs #246)

## Version 1.16.7

* Oprava: Obnovení webových aplikací z úplné zálohy nyní zachová stav sandboxu; aplikace se sandboxem získají nové ID kontejneru místo opětovného použití importovaného ID, aplikace bez sandboxu získají NO_CONTAINER (refs #357)
* Změna: Experimentální gesto třemi prsty, jeho přepínač a všechny související kódové cesty byly odstraněny; horizontální navigace dvěma prsty a obnovení tažením jedním prstem zůstávají beze změny (refs #355)

## Version 1.16.6

* Oprava: WebView nyní obdrží úplný tok dotykových událostí; stabilní ID ukazatelů, dominance směru a potlačení pinch gesta zabraňují falešné navigaci zpět a dvojitému provedení gest, zatímco horizontální navigace dvěma a třemi prsty zůstává zachována (refs #351)
* Změna: Vertikální obnovení dvěma prsty je nahrazeno obnovením tažením jedním prstem dolů na začátku stránky pomocí stávajícího nastavení obnovení; viditelná tlačítka zoomu jsou skryta a indikátor obnovení se ukončí po dokončení načítání stránky, při chybě hlavního rámce a při načtení na 100 % (refs #351)

## Version 1.16.5

* Oprava: Persistentní předávání dotykových událostí zůstává nainstalováno i při výměně externího posluchače dotyků WebView, takže gesta dvěma prsty pro navigaci a obnovení fungují i při viditelných ovládacích prvcích zoomu; prahy gest, směry, rozhodnutí o spotřebování, navigace, obnovení a displayZoomControls zůstávají beze změny (refs #343)

## Version 1.16.4

* Změna: Diagnostické vydání pro sledování dotykových událostí od aktivity přes kontejnery a WebView, listener a pomocnou třídu gest až po provedení akce a načtení stránky; ID gest, sekvenční čísla, data ukazatelů a omezená shrnutí pohybů se protokolují pro každý proces bez změny chování gest (refs #339, refs #331, refs #341)

## Version 1.16.3

* Změna: Diagnostické vydání pro zúžení předávání dotykových událostí u nahlášeného problému s vícedotykovými gesty; události aktivity a dotykového posluchače, fokus okna a viditelnost zobrazení se nyní protokolují, rutinní protokolování načítání dat je odstraněno a souběžné zápisy do protokolu jsou synchronizovány bez změny chování gest (refs #331, refs #336)

## Version 1.16.2

* Změna: Diagnostické vydání pro nahlášený problém s vícedotykovými gesty; dotykové události, rozhodování gest a provedené akce se nyní bez změny chování zaznamenávají do volitelného diagnostického protokolu (refs #331)

## Version 1.16.1

* Oprava: Lokalizované changelogy přímo v aplikaci po v1.16.0 stále zobrazovaly předchozí verzi; jazykové soubory se nyní spravují v kořeni repozitáře a sestavuje je CI, takže každý jazyk opět zobrazuje aktuální sekci (fixes #321)
* Změna: Statická analýza kódu pomocí Detekt a Android Lint nyní běží v CI se zmrazenými baselines; nové nálezy sestavení ukončí, stávající nálezy jsou evidovány v baseline souborech (refs #324)
* Změna: Rozhodovací logika obrazovky WebView je nyní pokryta hermetickými testy pro sandbox a kontejnery, vícedotyková gesta a výřezy okna (window insets); logika byla bez změny chování přesunuta do testovatelných pomocníků (refs #249)

## Version 1.16.0

* Nové: šifrovaná úplná záloha: všechny webové aplikace včetně jejich nastavení a pořadí plus globální nastavení lze exportovat do jednoho souboru chráněného heslem a importovat na stejném nebo jiném zařízení; klíč je odvozen pomocí Argon2id, soubor je šifrován AES-256-GCM, importované webové aplikace se vždy vytvoří jako nové položky a zachovají svou původní adresu (resolves #273)
* Nové: připomínky záloh: pokud poslední export úplné zálohy proběhl před více než 30 dny, aplikace zobrazí diskrétní upozornění k vytvoření nové šifrované zálohy; připomínku lze v nastavení trvale vypnout a data nikdy neopustí zařízení (resolves #262)

## Version 1.15.6

* Změna: interní restrukturalizace obrazovky WebView: zpracování stahování, dialog SSL varování a zpětná volání WebView jsou nyní v samostatných modulech; chování i rozhraní se nemění (refs #268)
* Změna: zbývající odkazy na název původního projektu byly odstraněny z novinek v aplikaci, souborů README, changelogů a titulku sdílení v nastavení (resolves #308)

## Version 1.15.5

* Oprava: mřížka dlaždic už při posouvání ani při systémových zachyceních posouvání viditelně nepřepíná mezi různými počty sloupců; předběžný počet sloupců se nyní odhaduje ze šířky okna místo z nuly, neustálené šířky seznamu se ignorují a každá skutečná změna počtu sloupců se zapíše do diagnostického protokolu (opravuje zjištění z nového testu na zařízení opravy mřížky v1.15.4, refs #260)

## Version 1.15.4

* Oprava: na rozšířených obrazovkách (od 840 dp, např. tablety a skládací zařízení na šířku) mřížka dlaždic v seznamovém podokně dvoupanelového režimu nyní počítá počet sloupců podle vlastní šířky podokna místo celé šířky obrazovky; dříve byly dlaždice stlačeny do příliš mnohých úzkých sloupců, takže favikony nebyly rozpoznatelné a názvy byly oříznuty (opravuje regresi zjištěnou při testu na zařízení verze v1.15.3, refs #260)

## Version 1.15.3

* Změna: aplikace už neuzamyká orientaci obrazovky na režim na výšku; na telefonech, tabletech a skládacích zařízeních se řídí orientací zařízení a otočení obrazovky zachovává relaci webové aplikace, protože změny orientace se zpracovávají bez restartu aktivity (resolves #263)
* Oprava: stahování z blob: URL nyní proběhne úspěšně; dříve tiše selhávalo, protože systémový DownloadManager nedokáže získat URL blob interní pro prohlížeč. Blob se načte přímo na stránce pomocí JavaScriptu a uloží do složky Stažené; soubory nad 64 MB se odmítnou a když má webová aplikace zakázaný JavaScript, zobrazí se upozornění (resolves #265)
* Nová funkce: dvoupanelové rozložení na rozšířených obrazovkách (840dp a více, např. tablety a skládací zařízení na šířku): dlaždice zůstávají vlevo, přetažení dlaždice doprava otevře její nastavení v pravém panelu a klepnutí na ni stále otevírá webovou aplikaci; na menších obrazovkách aplikace zachovává dosavadní jednopanelové rozložení (resolves #260)

## Version 1.15.2

* Nové: když se hlavní obsah stránky nepodaří načíst (například offline), aplikace místo prázdné stránky zobrazí lokalizovanou chybovou stránku s tlačítkem pro nový pokus; chyby jednotlivých dílčích zdrojů se ignorují (resolves #264)
* Nové: favikony se ukládají do mezipaměti na sedm dní; uložená ikona se zobrazí okamžitě, neúspěšná aktualizace ponechá předchozí a při deaktivaci webové aplikace se její mezipaměť vymaže (resolves #250)
* Nové: relace webové aplikace se obnoví, když Android proces na pozadí ukončil; stránka pokračuje tam, kde skončila, studený start stále otevírá základní adresu (resolves #247)
* Změna: TalkBack: tlačítko přidání, navigace zpět a dlaždice webových aplikací oznamují lokalizované popisky, dlaždice vysloví název webové aplikace a tlačítka hledání na stránce splňují minimum 48dp (resolves #251)
* Změna: posílení CI: vydání vyžaduje volný tag, vyplněnou sekci seznamu změn a otevřený issue vydání; každé spuštění ověřuje paritu klíčů, zástupných symbolů a CDATA překladových souborů (resolves #283)

## Version 1.15.1

* Nové: adresa URL sdílená z jiné aplikace přes androidní nabídku sdílení otevře dialog přidání webové aplikace s předvyplněnou URL (resolves #266)
* Nové: diskrétní kontrola aktualizací na stránce s informacemi; jednou denně aplikace odešle požadavek veřejnému GitHub API a zobrazí upozornění, když je k dispozici novější verze (resolves #248)
* Oprava: otevření PDF bez nainstalovaného prohlížeče PDF už nezpůsobuje pád; zpráva upozorňuje na chybějící prohlížeč (resolves #267)
* Změna: diagnostický protokol už nezaznamenává nesmyslnou zděděnou hodnotu maxID (resolves #259)

## Version 1.15.0

* Změna: obrazovka použitých knihoven je postavena na AboutLibraries 15.3.0 s moderním rozhraním Compose (tmavý režim a vestavěné hledání) (resolves #153)
* Oprava: seznam předvoleb uživatelského agenta už nezobrazuje vícekrát vizuálně identické položky (resolves #269)
* Změna: stránka O aplikaci upozorňuje, že obrazovka použitých knihoven je dostupná pouze v angličtině (resolves #239)

## Version 1.14.1

* Oprava: dialog s novinkami se po aktualizaci znovu zobrazí; zastaralý práh kódu verze se při sekvenčních kódech nikdy nespustil (resolves #235)
* Oprava: seznam změn v aplikaci se zobrazuje v jazyku aplikace; aktuální vydání je přeloženo, starší historie zůstává v angličtině (resolves #236)
* Oprava: zásady ochrany osobních údajů na stránce O aplikaci otevírají lokalizovaný soubor pro jazyk aplikace (resolves #237)
* Oprava: panel nástrojů hlavní obrazovky zobrazuje barevnou ikonu aplikace místo prosté bílé varianty (resolves #238)

## Version 1.14.0

* Nové: jazyk aplikace je nyní možné vybrat v nastavení; dvanáct jazyků a výchozí nastavení systému, použito okamžitě (resolves #223)
* Nové: stránka O aplikaci se zobrazuje ve vybraném jazyce (refs #172)
* Nové: dialog s novinkami je k dispozici v deseti dalších jazycích; aktuální vydání je přeloženo, starší novinky zůstávají v angličtině (refs #172)
* Nové: popisy v obchodě (název, krátký a celý text) jsou k dispozici ve třinácti jazycích (resolves #211)
* Nové: README a zásady ochrany osobních údajů jsou k dispozici na GitHubu ve dvanácti jazycích (refs #213)
* Změna: všechny obrázky značky se generují z jediného nového loga; staré prostředky a názvy native_alpha jsou zcela odstraněny (refs #210)
* Oprava: úvodní odstavce základního README v angličtině jsou opět v angličtině (refs #227)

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


