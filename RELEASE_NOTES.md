
# NativeWebApp v1.17.8

NativeWebApp is an independent open-source project, published under GPL-3.0. There is only one version of the app, built from this repository; prebuilt APKs are available on the GitHub Releases page. The APK is signed with a self-created, unofficial signing certificate.

## Highlights since v1.5.2 of the original project
- Fix: adds a limited DOM fallback for image long-press when the native hit test returns UNKNOWN_TYPE; only the visual hit and its descendant images with a visible rectangle containing the touch point are considered, only HTTP(S) URLs are accepted, native image detection as well as PDF and existing blob: downloads remain unchanged, and the actual effect still needs to be confirmed on the device (refs #389)
- Change: extends DOM diagnostics for the missing "Save image" menu entry with an element stack, page URL and an additional measurement at touch-down; the early result is buffered until the menu opens, menu and download behavior remain unchanged, and the actual device cause still needs confirmation (refs #389)
- Change: adds DOM diagnostics for the missing "Save image" menu entry; the touch position, element chain and image candidates are recorded in the optional diagnostic log without changing menu or download behavior; the actual device cause still needs to be confirmed (refs #389)
- Change: adds diagnostics for the missing "Save image" menu entry and rejects empty image URLs; the actual device cause still needs to be confirmed from the logged hit-test data (refs #389)
- Change: adds viewport diagnostics and prevents handled window insets from being applied twice; the actual device cause and effect still need to be confirmed (refs #390)
- New: the adblock settings now provide an "Update filter list" button. It immediately refreshes all configured filter lists, shows progress, success or failure, and is disabled while an update is running (refs #385)
- Fix: the in-app changelog now accepts both bullet prefixes used by the localized files; sections 1.17.1 and 1.17.2 show their entries again, and older history remains readable (refs #381)
- New: the global web app settings now provide a sandbox default for newly created web apps. The value is applied exactly once at creation; existing web apps are not changed, and the per-app and toolbar switches keep their existing behavior (refs #377)
- New: sandbox switches are available again per web app and globally in the toolbar. Isolated web apps keep their own WebView profile; deactivating isolation after confirmation uses the shared default profile without deleting existing profile data (refs #360, refs #372)
- Fix: news headings now use responsive font sizes and manual hyphenation, preventing mid-word breaks without a visible hyphen; the German EULA typo is also corrected (refs #367)
- Change: Web apps now use separate WebView profiles via AndroidX Multi-Profile instead of the previous process sandbox. Because this update starts every web app with a fresh profile, cookies and website data have to be rebuilt once, so you may need to sign in again. Your web app settings are unaffected (refs #246)
- Fix: restoring web apps from a full backup now preserves their sandbox state; sandboxed apps receive a fresh container ID instead of reusing an imported one, while apps without sandbox receive NO_CONTAINER (refs #357)
- Change: the experimental three-finger gesture, its setting and all associated code paths have been removed; horizontal two-finger navigation and one-finger pull-to-refresh remain unchanged (refs #355)
- Fix: the WebView now receives the complete touch stream; stable pointer IDs, direction dominance and pinch suppression prevent false back navigation and duplicate gesture actions, while horizontal two- and three-finger navigation remains available (refs #351)
- Change: vertical two-finger reload is replaced by one-finger pull-to-refresh at the top of the page using the existing reload setting; visible zoom buttons are hidden, and the refresh indicator ends when page loading finishes, on main-frame errors and at progress 100 (refs #351)
- Fix: persistent touch dispatch now remains installed when the WebView's external touch listener is replaced, so two-finger navigation and reload also work with visible zoom controls; gesture thresholds, directions, consumption decisions, navigation, reload and displayZoomControls are unchanged (refs #343)
- Change: diagnostic release to trace touch events from activity dispatch through containers, WebViews, listener and gesture helper to action execution and page loading; gesture IDs, sequence numbers, pointer data and bounded move summaries are recorded per process without changing gesture behavior (refs #339, refs #331, refs #341)
- Change: diagnostic release to narrow down touch delivery for the reported multi-touch gesture issue; activity and listener events, window focus and view visibility are now recorded, routine data-load logging is removed, and concurrent log writes are synchronized without changing gesture behavior (refs #331, refs #336)
- Change: diagnostic release for the reported multi-touch gesture issue; touch events, gesture decisions and executed actions are now recorded in the optional diagnostic log without changing behavior (refs #331)
- Fix: the localized in-app changelogs still showed the previous release after v1.16.0; the language files are now maintained at the repository root and bundled by CI, so every language shows the current section again (fixes #321)
- Change: static code analysis with Detekt and Android Lint now runs in CI with frozen baselines; new findings fail the build, existing findings are tracked in the baseline files (refs #324)
- Change: the decision logic of the WebView screen is now covered by hermetic tests for sandbox and container handling, multi-touch gestures and window insets; the logic was extracted into testable helpers without behavior changes (refs #249)
- New: encrypted full backup: all web apps, including their per-app settings and order, plus the global settings can be exported into one password-protected file and imported on the same or another device; key derivation uses Argon2id, the file is encrypted with AES-256-GCM, imported web apps always become new entries and keep their original base URL (resolves #273)
- New: backup reminders: when the last full backup export is more than 30 days old, the app shows a discreet hint to create a new encrypted backup; the reminder can be turned off permanently in the settings, and no data ever leaves the device (resolves #262)
- Change: internal restructuring of the WebView screen: download handling, the SSL warning dialog and the WebView callbacks now live in separate modules; behavior and interface are unchanged (refs #268)
- Change: the remaining references to the original project name were removed from the app news, the README files, the changelogs and the share title of the settings (resolves #308)
- Fix: the tile grid no longer visibly jumps between column counts while scrolling or during system scroll captures; the provisional column count is now estimated from the window width instead of starting from zero, unsettled list widths are ignored, and every real column change is written to the diagnostic log (fixes the renewed device check finding of the v1.15.4 raster fix, refs #260)
- Fix: on expanded screens (840dp and wider, e.g. tablets and foldables in landscape) the tile grid in the two-pane list pane now derives its column count from the pane's own width instead of the full screen width; previously the tiles were squeezed into too many narrow columns, so the favicons were no longer recognizable and the titles were clipped (fixes the regression from the v1.15.3 device check, refs #260)
- Change: the app no longer locks the screen orientation to portrait; it follows the device orientation on phones, tablets and foldables, and rotating keeps the web app session because orientation changes are handled without an activity restart (resolves #263)
- Fix: downloads from blob: URLs now complete; previously they silently failed because the system DownloadManager cannot fetch browser-internal blob URLs. The blob is read inside the page via JavaScript and saved to Downloads; files above 64 MB are rejected and a hint is shown when JavaScript is disabled for the web app (resolves #265)
- New: two-pane layout on expanded screens (840dp and wider, e.g. tablets and foldables in landscape): the tiles stay on the left, swiping a tile to the right opens its settings in the right pane, tapping a tile still opens the web app; on smaller screens the app keeps its single-pane layout with unchanged behaviour (resolves #260)
- New: when the main frame of a page fails to load (for example offline), a localized in-app error page with a retry button is shown instead of a blank page; errors of sub-resources are ignored (resolves #264)
- New: favicons are cached for seven days; the cached icon shows instantly, a failed refresh keeps the previous icon, and deactivating a web app clears its cache (resolves #250)
- New: the web app session is restored when Android killed the app process in the background; the page continues where it left off, a cold start still opens the base address (resolves #247)
- Change: TalkBack accessibility: the add button, the back navigation and the web app tiles announce localized labels, the tile announces the web app name, and the find-in-page buttons meet the 48dp touch target minimum (resolves #251)
- Change: CI hardening: publishing requires a free tag, a filled changelog section and an open release issue; every run verifies the key, placeholder and CDATA parity of the translation files (resolves #283)
- New: a URL shared from another app via the Android share menu opens the add-website dialog with the URL pre-filled (resolves #266)
- New: discreet update check on the About page; once a day the app queries the public GitHub API and shows a hint when a newer release is available (resolves #248)
- Fix: opening a PDF without a PDF viewer installed no longer crashes; a message points out the missing viewer (resolves #267)
- Change: the diagnostic log no longer records the meaningless legacy value maxID (resolves #259)
- Change: the used-libraries screen is built on AboutLibraries 15.3.0 with a modern Compose interface (dark mode and built-in search) (resolves #153)
- Fix: the user agent preset list no longer shows visually identical entries multiple times (resolves #269)
- Change: the About page notes that the used-libraries screen is available in English only (resolves #239)
- Fix: the news dialog is shown again after an update; the obsolete versionCode threshold never fired with sequential version codes (issue #235)
- Fix: in-app changelog in the app language; current release section translated, older history in English (issue #236)
- Fix: the privacy policy entry on the About page opens the localized file for the app language (issue #237)
- Fix: the main screen toolbar shows the colored app icon instead of the plain white variant (issue #238)
- New: in-app language switch in the settings ("App language"): twelve languages plus the system default, applied immediately via per-app locales (issue #223)
- New: About page localized in all supported languages (issue #172)
- New: news dialog in ten more languages; current release section translated, older news in English (issue #172)
- New: store listings in thirteen languages (issue #211)
- New: README and privacy policy in twelve languages on GitHub (issue #213)
- Change: all branding images generated from a single new logo; internal native_alpha naming fully removed (issue #210)
- Fix: English base README intro corrected (issue #227)
- New: full interface translations for twelve languages, including French and Ukrainian (issues #172, #215)
- Change: privacy policy reduced to email/GitHub contact; both favicon services documented (issue #214)
- Fix: favicons load for sites without a DuckDuckGo icon entry or a reachable /favicon.ico via the Google favicon service (issue #195)
- Fix: crash when swiping to delete a web app resolved (issue #192)
- Fix: ICO favicon containers now load via embedded PNG extraction (issue #195)
- New: optional diagnostic log on the About page (off by default), shareable like the crash log (issue #196)
- Fix: favicon downloads behind bot protection now use the fallback chain instead of failing silently (issue #195)
- Fix: deleting a web app via the swipe gesture works again in every sorting mode; deleted entries stay deleted after a restart (issue #192)
- New: in-app changelog on the About page
- Change: dependency cleanup, replacing unmaintained libraries (Hasher, easypermissions) with in-house code
- Change: process-phoenix 3.0.0 and androidx.biometric 1.4.0
- Fix: duplicate entries on the used-libraries screen are merged into a single card
- Fix: the used-libraries list is shorter and deduplicated (release runtime dependencies only)
- Fix: web app titles in the app drawer are no longer clipped
- Fix: the used-libraries screen lists the bundled libraries again after restoring the AboutLibraries JSON generation in CI
- Fix: the used-libraries screen opens again after pinning Material Components to 1.12.0 (Material 1.14 removed an attribute that AboutLibraries' view UI references)
- New: the user agent presets are refreshed automatically once a day directly in the app from whatismybrowser.com, grouped by browser and platform; more browsers (Brave, Opera, Yandex Browser) and a custom entry for manual input
- Simplified build: the product flavours are removed, the app is a single variant with all settings always visible
- Fix: meta-refresh redirects with quoted target URLs work again
- New application ID com.sickrager.nativewebapp; installable alongside the original app
- Full Kotlin migration of the codebase (beta series 1.7.0.1-beta to 1.7.0.4-beta, final release 1.7.0)
- User agent settings: selection of current browser user agent strings with readable version labels (Chrome, Edge, Firefox, Vivaldi, Safari; desktop and mobile)
- Sandbox enabled by default for newly created web apps; existing web apps unchanged
- Favicons: automatic retrieval with re-download via a long press on the web app title and a fallback chain (direct /favicon.ico download, DuckDuckGo icon service); small icons are scaled up to the display size
- 16 KB page-size support (NDK 28, vendored adblock-client)
- Robust adblock initialization: a failing engine no longer crashes the app
- Crash fixes: web app launch, biometric toggle, image/download saving, long-tap context menu, settings save screen, sandbox restart loops
- Fix: the per-web-app fullscreen switch is honoured under enforced edge-to-edge; system bar insets are applied as padding so the page stays inside the bars and the keyboard never covers inputs
- Fix: the system back gesture navigates back in the page history again (moved to the OnBackPressedDispatcher and enableOnBackInvokedCallback enabled for Android 16+)
- Fix: system bar insets applied on all screens under enforced edge-to-edge; toolbars below the status bar, FAB above the navigation bar
- Cleanup: deprecated API leftovers removed (windowOptOutEdgeToEdgeEnforcement, statusBarColor, systemUiVisibility in the video fullscreen path)
- Publication metadata: fork maintainer contact data in the privacy policy, releases automatically marked as LATEST
- Namespace cleanup: code namespace com.sickrager.nativewebapp, update-safe for existing installations
- Feature: sortable web app list (manual order, name, creation age)
- Dependencies updated to current stable versions (part of #153)
- Fix: crash on opening the used-libraries screen, AboutLibraries 12.2.4
- Diagnostics: crash log file, shareable from the About screen
- Fix: used-libraries screen crash resolved (transitive R classes)
- Context menu: save image; new find-in-page search bar with match navigation and counting
- Security: Safe Browsing enabled by default with a per-web-app switch; SSL error dialog names the affected page
- Security hardening: centralised network security config; mixed content blocked by default unless HTTP was explicitly consented per web app
- Security hardening: WebView file access disabled unless the web app is a file:// target; error pages served via WebViewAssetLoader
- New: app-drawer-style web app list (responsive grid, several tiles per row); tapping the favicon or the title opens the web app
- Security hardening: web app list excluded from ADB and cloud backups via explicit backup rules
- Audit follow-ups: exact host check for external opening, mailto via ACTION_SENDTO, sanitised download file names, favicon retrieval documented in the privacy policy
- Passkeys (WebAuthn) via the native androidx.webkit Credential Manager integration; explicit WebView autofill for password managers
- Dependency updates: jsoup 1.24.1, androidx.webkit 1.14.0
- CI builds with a stable signing key; releases published on the GitHub Releases page

## Wichtiger Hinweis / Important note

NativeWebApp ist ein Hobbyprojekt. Die Software wird ohne Garantie und ohne Gewährleistung bereitgestellt (GPL-3.0, "as is"). Die APK ist mit einem selbst erzeugten, nicht offiziellen Signaturzertifikat signiert.

NativeWebApp is a hobby project. The software is provided "as is", without warranty of any kind. The APK is signed with a self-created, unofficial signing certificate.
