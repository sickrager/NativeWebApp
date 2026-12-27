
# CHANGELOG

## Version 1.17.8

- Fix: adds a limited DOM fallback for image long-press when the native hit test returns UNKNOWN_TYPE; only the visual hit and its descendant images with a visible rectangle containing the touch point are considered, only HTTP(S) URLs are accepted, native image detection as well as PDF and existing blob: downloads remain unchanged, and the actual effect still needs to be confirmed on the device (refs #389)

**Deutsch**

- Fix: Bei „UNKNOWN_TYPE“ ergänzt ein begrenzter DOM-Fallback den Bild-Langdruck; berücksichtigt werden nur der visuelle Treffer und dessen nachgeordnete Bilder mit einem sichtbaren Rechteck, das den Berührungspunkt enthält, akzeptiert werden ausschließlich HTTP(S)-URLs; die native Bilderkennung sowie PDF- und bestehende blob:-Downloads bleiben unverändert, und die tatsächliche Wirkung muss auf dem Gerät noch bestätigt werden (refs #389)

## Version 1.17.7

- Change: extends DOM diagnostics for the missing "Save image" menu entry with an element stack, page URL and an additional measurement at touch-down; the early result is buffered until the menu opens, menu and download behavior remain unchanged, and the actual device cause still needs confirmation (refs #389)

**Deutsch**

- Änderung: DOM-Diagnose für den fehlenden Menüpunkt „Bild speichern“ um Elemente-Stack, Seitenadresse und eine zusätzliche Messung beim Aufsetzen des Fingers erweitert; das frühe Ergebnis wird bis zur Menüöffnung gepuffert, Menü- und Download-Verhalten bleiben unverändert, und die tatsächliche Geräteursache muss weiter bestätigt werden (refs #389)

## Version 1.17.6

- Change: adds DOM diagnostics for the missing "Save image" menu entry; the touch position, element chain and image candidates are recorded in the optional diagnostic log without changing menu or download behavior; the actual device cause still needs to be confirmed (refs #389)

**Deutsch**

- Änderung: DOM-Diagnose für den fehlenden Menüpunkt „Bild speichern“ ergänzt; Berührungsposition, Elementkette und Bildkandidaten werden im optionalen Diagnose-Protokoll aufgezeichnet, ohne das Menü- oder Download-Verhalten zu ändern; die tatsächliche Geräteursache muss auf dem Gerät noch bestätigt werden (refs #389)

## Version 1.17.5

- Change: adds diagnostics for the missing "Save image" menu entry and rejects empty image URLs; the actual device cause still needs to be confirmed from the logged hit-test data (refs #389)
- Change: adds viewport diagnostics and prevents handled window insets from being applied twice; the actual device cause and effect still need to be confirmed (refs #390)

**Deutsch**

- Änderung: Diagnose für den fehlenden Menüpunkt „Bild speichern“ ergänzt und leere Bild-URLs zurückgewiesen; die tatsächliche Geräteursache muss anhand der protokollierten HitTest-Daten noch bestätigt werden (refs #389)
- Änderung: Viewport-Diagnose ergänzt und eine doppelte Verarbeitung bereits behandelter Window-Insets verhindert; die tatsächliche Geräteursache und Wirkung müssen auf dem Gerät noch bestätigt werden (refs #390)

## Version 1.17.4

- New: the adblock settings now provide an "Update filter list" button. It immediately refreshes all configured filter lists, shows progress, success or failure, and is disabled while an update is running (refs #385)

**Deutsch**

- Neu: Die Adblocker-Einstellungen bieten nun die Schaltfläche „Filterliste aktualisieren“. Sie lädt alle konfigurierten Filterlisten sofort neu, zeigt Fortschritt, Erfolg oder Fehler an und ist während der Aktualisierung deaktiviert (refs #385)

## Version 1.17.3

- Fix: the in-app changelog now accepts both bullet prefixes used by the localized files; sections 1.17.1 and 1.17.2 show their entries again, and older history remains readable (refs #381)

**Deutsch**

- Fix: Das In-App-Änderungsprotokoll akzeptiert nun beide in den Sprachdateien verwendeten Aufzählungspräfixe; die Sektionen 1.17.1 und 1.17.2 zeigen ihre Einträge wieder an, und die ältere Historie bleibt lesbar (refs #381)

## Version 1.17.2

- New: the global web app settings now provide a sandbox default for newly created web apps. The value is applied exactly once at creation; existing web apps are not changed, and the per-app and toolbar switches keep their existing behavior (refs #377)

**Deutsch**

- Neu: Die globalen Web-App-Einstellungen bieten nun einen Sandbox-Standard für neu angelegte Web-Apps. Der Wert wird beim Anlegen genau einmal übernommen; bestehende Web-Apps bleiben unverändert, und die Schalter pro Web-App und in der Toolbar behalten ihre bisherige Semantik (refs #377)

## Version 1.17.1

- New: sandbox switches are available again per web app and globally in the toolbar. Isolated web apps keep their own WebView profile; deactivating isolation after confirmation uses the shared default profile without deleting existing profile data (refs #360, refs #372)
- Fix: news headings now use responsive font sizes and manual hyphenation, preventing mid-word breaks without a visible hyphen; the German EULA typo is also corrected (refs #367)

**Deutsch**

- Neu: Der Sandbox-Schalter ist pro Web-App und global in der Toolbar wieder verfügbar. Isolierte Web-Apps behalten ihr eigenes WebView-Profil; nach bestätigter Deaktivierung wird das gemeinsame Standardprofil verwendet, ohne vorhandene Profildaten zu löschen (refs #360, refs #372)
- Fix: News-Überschriften verwenden responsive Schriftgrößen und manuelle Silbentrennung gegen wortinterne Umbrüche ohne sichtbaren Bindestrich; der deutsche Tippfehler im EULA-Text ist ebenfalls korrigiert (refs #367)

## Version 1.17.0

* Change: Web apps now use separate WebView profiles via AndroidX Multi-Profile instead of the previous process sandbox. Because this update starts every web app with a fresh profile, cookies and website data have to be rebuilt once, so you may need to sign in again. Your web app settings are unaffected (refs #246)

**Deutsch**

* Änderung: Web-Apps verwenden nun getrennte WebView-Profile über AndroidX Multi-Profile statt der bisherigen Prozess-Sandbox. Da dieses Update jede Web-App mit einem frischen Profil startet, müssen Cookies und Websitedaten einmal neu aufgebaut werden; gegebenenfalls müssen Sie sich neu anmelden. Die Einstellungen Ihrer Web-Apps bleiben erhalten (refs #246)

## Version 1.16.7

* Fix: restoring web apps from a full backup now preserves their sandbox state; sandboxed apps receive a fresh container ID instead of reusing an imported one, while apps without sandbox receive NO_CONTAINER (refs #357)
* Change: the experimental three-finger gesture, its setting and all associated code paths have been removed; horizontal two-finger navigation and one-finger pull-to-refresh remain unchanged (refs #355)

**Deutsch**

* Fix: Beim Wiederherstellen von Web-Apps aus einem Voll-Backup bleibt der Sandbox-Status nun erhalten; Web-Apps mit Sandbox erhalten eine frische Container-ID statt einer importierten ID, Web-Apps ohne Sandbox erhalten NO_CONTAINER (refs #357)
* Änderung: Die experimentelle Drei-Finger-Geste, ihr Schalter und sämtliche zugehörigen Codepfade wurden entfernt; die horizontale Zwei-Finger-Navigation und das Ein-Finger-Pull-to-Refresh bleiben unverändert (refs #355)

## Version 1.16.6

* Fix: the WebView now receives the complete touch stream; stable pointer IDs, direction dominance and pinch suppression prevent false back navigation and duplicate gesture actions, while horizontal two- and three-finger navigation remains available (refs #351)
* Change: vertical two-finger reload is replaced by one-finger pull-to-refresh at the top of the page using the existing reload setting; visible zoom buttons are hidden, and the refresh indicator ends when page loading finishes, on main-frame errors and at progress 100 (refs #351)

**Deutsch**

* Fix: Die WebView erhält nun den vollständigen Touch-Strom; stabile Pointer-IDs, Richtungsdominanz und Pinch-Unterdrückung verhindern fälschliche Rücknavigation und doppelte Gestenaktionen, während die horizontale Zwei- und Drei-Finger-Navigation erhalten bleibt (refs #351)
* Änderung: Das vertikale Zwei-Finger-Reload wird durch Ein-Finger-Pull-to-Refresh am Seitenanfang ersetzt und verwendet die vorhandene Reload-Einstellung; sichtbare Zoombuttons werden ausgeblendet, und die Refresh-Anzeige endet nach abgeschlossenem Seitenladen, bei Hauptframe-Fehlern und einem Ladefortschritt von 100 % (refs #351)

## Version 1.16.5

* Fix: persistent touch dispatch now remains installed when the WebView's external touch listener is replaced, so two-finger navigation and reload also work with visible zoom controls; gesture thresholds, directions, consumption decisions, navigation, reload and displayZoomControls are unchanged (refs #343)

**Deutsch**

* Fix: Die persistente Touch-Weiterleitung bleibt nun auch dann installiert, wenn der externe Touch-Listener der WebView ausgetauscht wird; dadurch funktionieren Zwei-Finger-Navigation und Reload auch bei sichtbaren Zoom-Buttons. Schwellen, Richtungen, Konsumierungsentscheidungen, Navigation, Reload und displayZoomControls bleiben unverändert (refs #343)

## Version 1.16.4

* Change: diagnostic release to trace touch events from activity dispatch through containers, WebViews, listener and gesture helper to action execution and page loading; gesture IDs, sequence numbers, pointer data and bounded move summaries are recorded per process without changing gesture behavior (refs #339, refs #331, refs #341)

**Deutsch**

* Änderung: Diagnose-Release zur Aufzeichnung der Touch-Kette von der Activity über Container, WebViews, Listener und Gesten-Helper bis zur Aktionsausführung und zum Seitenladen; Gesten-IDs, Sequenznummern, Pointer-Daten und begrenzte Move-Zusammenfassungen werden pro Prozess protokolliert, ohne das Gestenverhalten zu ändern (refs #339, refs #331, refs #341)

## Version 1.16.3

* Change: diagnostic release to narrow down touch delivery for the reported multi-touch gesture issue; activity and listener events, window focus and view visibility are now recorded, routine data-load logging is removed, and concurrent log writes are synchronized without changing gesture behavior (refs #331, refs #336)

**Deutsch**

* Änderung: Diagnose-Release zur Eingrenzung der Touch-Weiterleitung beim gemeldeten Problem mit Mehrfinger-Gesten; Activity- und Listener-Ereignisse, Fensterfokus und View-Sichtbarkeit werden jetzt protokolliert, die routinemäßige Ladeprotokollierung entfällt und gleichzeitige Schreibzugriffe auf das Protokoll werden synchronisiert, ohne das Gestenverhalten zu ändern (refs #331, refs #336)

## Version 1.16.2

* Change: diagnostic release for the reported multi-touch gesture issue; touch events, gesture decisions and executed actions are now recorded in the optional diagnostic log without changing behavior (refs #331)

**Deutsch**

* Änderung: Diagnose-Release für das gemeldete Problem mit Mehrfinger-Gesten; Touch-Ereignisse, Gesten-Entscheidungen und ausgeführte Aktionen werden jetzt ohne Verhaltensänderung im optionalen Diagnose-Protokoll aufgezeichnet (refs #331)

## Version 1.16.1

* Fix: the localized in-app changelogs still showed the previous release after v1.16.0; the language files are now maintained at the repository root and bundled by CI, so every language shows the current section again (fixes #321)
* Change: static code analysis with Detekt and Android Lint now runs in CI with frozen baselines; new findings fail the build, existing findings are tracked in the baseline files (refs #324)
* Change: the decision logic of the WebView screen is now covered by hermetic tests for sandbox and container handling, multi-touch gestures and window insets; the logic was extracted into testable helpers without behavior changes (refs #249)

**Deutsch**

* Fix: Die lokalisierten In-App-Changelogs zeigten nach v1.16.0 noch die vorherige Version; die Sprachdateien werden jetzt an der Repository-Wurzel gepflegt und von der CI gebündelt, sodass wieder jede Sprache die aktuelle Sektion zeigt (fixes #321)
* Änderung: Statische Codeanalyse mit Detekt und Android Lint läuft jetzt in der CI mit eingefrorenen Baselines; neue Befunde brechen den Build ab, Bestandsbefunde sind in den Baseline-Dateien dokumentiert (refs #324)
* Änderung: Die Entscheidungslogik des WebView-Bildschirms ist jetzt durch hermetische Tests für Sandbox und Container, Mehrfinger-Gesten und Window-Insets abgesichert; die Logik wurde dafür ohne Verhaltensänderung in prüfbare Helper ausgelagert (refs #249)

## Version 1.16.0

* New: encrypted full backup: all web apps, including their per-app settings and order, plus the global settings can be exported into one password-protected file and imported on the same or another device; key derivation uses Argon2id, the file is encrypted with AES-256-GCM, imported web apps always become new entries and keep their original base URL (resolves #273)
* New: backup reminders: when the last full backup export is more than 30 days old, the app shows a discreet hint to create a new encrypted backup; the reminder can be turned off permanently in the settings, and no data ever leaves the device (resolves #262)

**Deutsch**

* Neu: verschlüsselter Voll-Backup: alle Web-Apps inklusive ihrer je-App-Einstellungen und Reihenfolge sowie die globalen Einstellungen lassen sich in eine passwortgeschützte Datei exportieren und auf demselben oder einem anderen Gerät importieren; die Schlüsselableitung erfolgt mit Argon2id, die Datei wird mit AES-256-GCM verschlüsselt, importierte Web-Apps werden immer als neue Einträge angelegt und behalten ihre ursprüngliche Adresse (resolves #273)
* Neu: Backup-Erinnerung: liegt der letzte Voll-Backup-Export länger als 30 Tage zurück, zeigt die App einen dezenten Hinweis, einen neuen verschlüsselten Backup zu erstellen; die Erinnerung lässt sich in den Einstellungen dauerhaft abschalten, und es verlassen niemals Daten das Gerät (resolves #262)

## Version 1.15.6

* Change: internal restructuring of the WebView screen: download handling, the SSL warning dialog and the WebView callbacks now live in separate modules; behavior and interface are unchanged (refs #268)
* Change: the remaining references to the original project name were removed from the app news, the README files, the changelogs and the share title of the settings (resolves #308)

**Deutsch**

* Änderung: interne Neustrukturierung des WebView-Bildschirms: die Download-Verarbeitung, der SSL-Warndialog und die WebView-Rückrufe liegen jetzt in eigenen Modulen; Verhalten und Oberfläche sind unverändert (refs #268)
* Änderung: die verbleibenden Verweise auf den Namen des ursprünglichen Projekts wurden aus der In-App-News, den README-Dateien, den Changelogs und dem Teilen-Titel der Einstellungen entfernt (resolves #308)

## Version 1.15.5

* Fix: the tile grid no longer visibly jumps between column counts while scrolling or during system scroll captures; the provisional column count is now estimated from the window width instead of starting from zero, unsettled list widths are ignored, and every real column change is written to the diagnostic log (fixes the renewed device check finding of the v1.15.4 raster fix, refs #260)

**Deutsch**

* Fix: Das Kachelraster springt beim Scrollen und bei Langbild-Aufnahmen des Systems nicht mehr sichtbar zwischen Spaltenzahlen um; die vorläufige Spaltenzahl wird aus der Fensterbreite geschätzt statt aus null, ungesettelte Listenbreiten werden ignoriert, und jede reale Spaltenänderung wird ins Diagnoseprotokoll geschrieben (behebt den Befund der erneuten Geräteprüfung des v1.15.4-Raster-Fixes, refs #260)

## Version 1.15.4

* Fix: on expanded screens (840dp and wider, e.g. tablets and foldables in landscape) the tile grid in the two-pane list pane now derives its column count from the pane's own width instead of the full screen width; previously the tiles were squeezed into too many narrow columns, so the favicons were no longer recognizable and the titles were clipped (fixes the regression from the v1.15.3 device check, refs #260)

**Deutsch**

* Fix: Auf erweiterten Bildschirmen (ab 840 dp, z. B. Tablets und Foldables im Querformat) bemisst das Kachelraster im Listen-Pane des Two-Pane-Modus seine Spaltenzahl jetzt nach der eigenen Pane-Breite statt nach der vollen Bildschirmbreite; zuvor wurden die Kacheln in zu viele schmale Spalten gepresst, sodass die Favicons nicht mehr erkennbar waren und die Titel abgeschnitten wurden (behebt die Regression aus der Geräteprüfung von v1.15.3, refs #260)

## Version 1.15.3

* Change: the app no longer locks the screen orientation to portrait; it follows the device orientation on phones, tablets and foldables, and rotating keeps the web app session because orientation changes are handled without an activity restart (resolves #263)
* Fix: downloads from blob: URLs now complete; previously they silently failed because the system DownloadManager cannot fetch browser-internal blob URLs. The blob is read inside the page via JavaScript and saved to Downloads; files above 64 MB are rejected and a hint is shown when JavaScript is disabled for the web app (resolves #265)
* New: two-pane layout on expanded screens (840dp and wider, e.g. tablets and foldables in landscape): the tiles stay on the left, swiping a tile to the right opens its settings in the right pane, tapping a tile still opens the web app; on smaller screens the app keeps its single-pane layout with unchanged behaviour (resolves #260)

**Deutsch**

* Änderung: Die App sperrt die Bildschirmausrichtung nicht mehr auf Hochformat; auf Handys, Tablets und Foldables folgt sie der Geräteorientierung, und eine Drehung erhält die Sitzung der Web-App, da Orientierungswechsel ohne Activity-Neustart verarbeitet werden (resolves #263)
* Fix: Downloads von blob:-URLs schließen jetzt ab; zuvor scheiterten sie stumm, weil der System-DownloadManager browser-interne blob-URLs nicht abrufen kann. Der Blob wird per JavaScript innerhalb der Seite gelesen und in Downloads gespeichert; Dateien über 64 MB werden abgelehnt, und bei für die Web-App deaktiviertem JavaScript erscheint ein Hinweis (resolves #265)
* Neu: Two-Pane-Layout auf erweiterten Bildschirmen (ab 840 dp, z. B. Tablets und Foldables im Querformat): Die Kacheln bleiben links, ein Wisch einer Kachel nach rechts öffnet ihre Einstellungen im rechten Pane, das Antippen öffnet weiterhin die Web-App; auf kleineren Bildschirmen bleibt das bisherige Layout mit unverändertem Verhalten (resolves #260)

## Version 1.15.2

* New: when the main frame of a page fails to load (for example offline), a localized in-app error page with a retry button is shown instead of a blank page; errors of sub-resources are ignored (resolves #264)
* New: favicons are cached for seven days; the cached icon shows instantly, a failed refresh keeps the previous icon, and deactivating a web app clears its cache (resolves #250)
* New: the web app session is restored when Android killed the app process in the background; the page continues where it left off, a cold start still opens the base address (resolves #247)
* Change: TalkBack accessibility: the add button, the back navigation and the web app tiles announce localized labels, the tile announces the web app name, and the find-in-page buttons meet the 48dp touch target minimum (resolves #251)
* Change: CI hardening: publishing requires a free tag, a filled changelog section and an open release issue; every run verifies the key, placeholder and CDATA parity of the translation files (resolves #283)

**Deutsch**

* Neu: Lässt sich der Hauptinhalt einer Seite nicht laden (zum Beispiel offline), zeigt die App eine lokalisierte Fehlerseite mit „Erneut versuchen“-Schaltfläche statt einer leeren Seite; Fehler einzelner Unterressourcen werden ignoriert (resolves #264)
* Neu: Favicons werden sieben Tage gecacht; das gecachte Icon erscheint sofort, ein fehlgeschlagener Aktualisierungsversuch behält das bisherige Icon, und beim Deaktivieren einer Web-App wird ihr Cache gelöscht (resolves #250)
* Neu: Die Sitzung einer Web-App wird wiederhergestellt, wenn Android den Prozess im Hintergrund beendet hat; die Seite setzt sich an der letzten Position fort, ein Kaltstart öffnet weiterhin die Basisadresse (resolves #247)
* Änderung: TalkBack: Der Plus-Button, die Zurück-Navigation und die Kacheln kündigen lokalisierte Beschriftungen an, die Kachel nennt den Namen der Web-App, und die Find-in-Page-Schaltflächen erfüllen die 48dp-Mindestgröße (resolves #251)
* Änderung: CI-Härtung: Ein Release erfordert einen freien Tag, eine gefüllte Changelog-Sektion und ein offenes Release-Issue; jeder Lauf prüft die Schlüssel-, Platzhalter- und CDATA-Parität der Übersetzungsdateien (resolves #283)

## Version 1.15.1

* New: a URL shared from another app via the Android share menu opens the add-website dialog with the URL pre-filled (resolves #266)
* New: discreet update check on the About page; once per day the app queries the public GitHub API and shows a hint when a newer release is available (resolves #248)
* Fix: opening a PDF without a PDF viewer installed no longer crashes; a message points out the missing viewer (resolves #267)
* Change: the diagnostic log no longer records the meaningless legacy value maxID (resolves #259)

**Deutsch**

* Neu: Eine über das Android-Teilen-Menü geteilte URL öffnet den Anlegen-Dialog mit vorbelegter URL (resolves #266)
* Neu: Dezente Update-Prüfung auf der Info-Seite; einmal täglich fragt die App die öffentliche GitHub-API ab und zeigt einen Hinweis, wenn eine neuere Version verfügbar ist (resolves #248)
* Fix: Das Öffnen eines PDFs ohne installierten PDF-Viewer führt nicht mehr zum Absturz; ein Hinweis weist auf den fehlenden Viewer hin (resolves #267)
* Änderung: Das Diagnose-Protokoll protokolliert den bedeutungslosen Legacy-Wert maxID nicht länger (resolves #259)

## Version 1.15.0

* Change: the used-libraries screen is built on AboutLibraries 15.3.0 with a modern Compose interface (dark mode and built-in search) (resolves #153)
* Fix: the user agent preset list no longer shows visually identical entries multiple times (resolves #269)
* Change: the About page notes that the used-libraries screen is available in English only (resolves #239)

**Deutsch**

* Änderung: Die Bibliothekenübersicht basiert auf AboutLibraries 15.3.0 mit einer modernen Compose-Oberfläche (dunkles Design und integrierte Suche) (resolves #153)
* Fix: Die User-Agent-Auswahl zeigt sichtbar identische Einträge nicht mehr mehrfach an (resolves #269)
* Änderung: Die Info-Seite weist darauf hin, dass die Bibliothekenübersicht nur auf Englisch verfügbar ist (resolves #239)

## Version 1.14.1

* Fix: the news dialog is shown again after an update; the obsolete versionCode threshold never fired with sequential version codes (resolves #235)
* Fix: the in-app changelog is displayed in the app language; the current release section is translated, older history stays in English (resolves #236)
* Fix: the privacy policy entry on the About page opens the localized file for the app language (resolves #237)
* Fix: the toolbar of the main screen shows the colored app icon instead of the plain white variant (resolves #238)

**Deutsch**

* Fix: Der News-Dialog wird nach einem Update wieder angezeigt; die veraltete versionCode-Schwelle feuerte bei fortlaufenden Versionsnummern nie (resolves #235)
* Fix: Der In-App-Changelog erscheint in der App-Sprache; die aktuelle Release-Sektion ist übersetzt, die ältere Historie bleibt englisch (resolves #236)
* Fix: Der Datenschutz-Eintrag der Info-Seite öffnet die Datei in der App-Sprache (resolves #237)
* Fix: Die Toolbar der Hauptansicht zeigt das farbige App-Icon statt der rein weißen Variante (resolves #238)

## Version 1.14.0

* New: the app language can now be selected in the settings ("App language"): twelve languages plus the system default, applied immediately (resolves #223)
* New: the About page is displayed in the selected language (refs #172)
* New: the news dialog is available in ten more languages; the current release section appears translated, older news remain in English (refs #172)
* New: the store listings (title, short and full description) are available in thirteen languages (resolves #211)
* New: the README and the privacy policy are available in twelve languages on GitHub (refs #213)
* Change: all branding images are generated from a single new logo; the old native_alpha assets and names are fully removed (refs #210)
* Fix: the intro paragraphs of the English base README are in English again (refs #227)

**Deutsch**

* Neu: Die App-Sprache ist in den Einstellungen wählbar („App-Sprache“): zwölf Sprachen plus Systemstandard, sofort wirksam (resolves #223)
* Neu: Die Info-Seite erscheint in der gewählten Sprache (refs #172)
* Neu: Der News-Dialog ist in zehn weiteren Sprachen verfügbar; die aktuelle Release-Sektion erscheint übersetzt, ältere Neuigkeiten bleiben englisch (refs #172)
* Neu: Die Store-Beschreibungen (Titel, Kurz- und Volltext) liegen in dreizehn Sprachen vor (resolves #211)
* Neu: README und Datenschutzerklärung sind auf GitHub in zwölf Sprachen verfügbar (refs #213)
* Änderung: Alle Branding-Bilder werden aus einer einzigen neuen Logo-Quelle generiert; die alten native_alpha-Assets und -Namen sind vollständig entfernt (refs #210)
* Fix: Die Einleitungsabsätze der englischen Basis-README sind wieder englisch (refs #227)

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


