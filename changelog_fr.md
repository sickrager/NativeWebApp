
# CHANGELOG (français)

Ce document contient les nouveautés de la version actuelle en français. Historique complet (anglais) : changelog.md

## Version 1.17.8

- Correction : lorsque le test natif de cible renvoie UNKNOWN_TYPE, un mécanisme DOM alternatif limité est ajouté pour l’appui long sur une image ; seuls l’élément visuellement atteint et ses images descendantes dotées d’un rectangle visible contenant le point de contact sont pris en compte, et seules les URL HTTP(S) sont acceptées ; la détection native des images ainsi que les téléchargements PDF et blob: existants restent inchangés, et l’effet réel doit encore être confirmé sur l’appareil (refs #389)

## Version 1.17.7

- Modification : extension du diagnostic DOM pour l’entrée « Enregistrer l’image » manquante avec la pile d’éléments, l’URL de la page et une mesure supplémentaire au début du toucher ; le résultat initial est mis en mémoire tampon jusqu’à l’ouverture du menu, le comportement du menu et des téléchargements reste inchangé et la cause réelle sur l’appareil doit encore être confirmée (refs #389)

## Version 1.17.6

- Modification : ajout d’un diagnostic DOM pour l’entrée « Enregistrer l’image » manquante ; la position tactile, la chaîne d’éléments et les candidats d’image sont consignés dans le journal de diagnostic facultatif sans modifier le comportement du menu ou des téléchargements ; la cause réelle sur l’appareil reste à confirmer (refs #389)

## Version 1.17.5

- Modification : ajout d’un diagnostic pour l’entrée « Enregistrer l’image » manquante et refus des URL d’image vides ; la cause réelle sur l’appareil reste à confirmer à partir des données HitTest consignées (refs #389)
- Modification : ajout d’un diagnostic du viewport et prévention de la double application des insets de fenêtre déjà traités ; la cause et l’effet réels sur l’appareil restent à confirmer (refs #390)

## Version 1.17.4

- Nouveauté : les paramètres du bloqueur de publicité proposent désormais le bouton « Mettre à jour la liste de filtres ». Il télécharge immédiatement toutes les listes configurées, affiche la progression, la réussite ou l’erreur et est désactivé pendant la mise à jour (refs #385)

## Version 1.17.3

- Correctif : Le journal des modifications intégré accepte désormais les deux préfixes de puces utilisés dans les fichiers linguistiques ; les sections 1.17.1 et 1.17.2 affichent à nouveau leurs entrées et l’historique ancien reste lisible (refs #381)

## Version 1.17.2

- Nouveau: les paramètres globaux des applications Web proposent désormais un paramètre sandbox par défaut pour les nouvelles applications Web. La valeur est appliquée une seule fois lors de la création ; les applications Web existantes ne sont pas modifiées et les commutateurs par application et de la barre d’outils conservent leur comportement (refs #377)

## Version 1.17.1

- Nouveau: le commutateur de sandbox est de nouveau disponible pour chaque web app et globalement dans la barre d’outils. Les web apps isolées conservent leur propre profil WebView ; après confirmation de la désactivation de l’isolation, le profil par défaut partagé est utilisé sans supprimer les données de profil existantes (refs #360, refs #372)
- Correction: les titres des actualités utilisent désormais des tailles de police adaptatives et une césure manuelle, ce qui évite les coupures au milieu des mots sans trait d’union visible ; la coquille allemande dans le texte de l’EULA est également corrigée (refs #367)

## Version 1.17.0

* Changement : les web apps utilisent désormais des profils WebView distincts via AndroidX Multi-Profile au lieu de la sandbox de processus précédente. Comme cette mise à jour démarre chaque web app avec un profil vierge, les cookies et les données des sites doivent être reconstruits une seule fois ; vous devrez peut-être vous reconnecter. Les réglages de vos web apps restent inchangés (refs #246)

## Version 1.16.7

* Correction : la restauration d’applications web depuis une sauvegarde complète conserve désormais leur état de sandbox ; les applications avec sandbox reçoivent un nouvel identifiant de conteneur au lieu de réutiliser celui importé, et les applications sans sandbox reçoivent NO_CONTAINER (refs #357)
* Changement : le geste expérimental à trois doigts, son interrupteur et tous les chemins de code associés ont été supprimés ; la navigation horizontale à deux doigts et le glissement à un doigt pour actualiser restent inchangés (refs #355)

## Version 1.16.6

* Correction : la WebView reçoit désormais le flux tactile complet ; les identifiants de pointeur stables, la dominance de direction et la suppression du pincement empêchent les retours en arrière erronés et les actions de geste en double, tandis que la navigation horizontale à deux et trois doigts est conservée (refs #351)
* Changement : le rechargement vertical à deux doigts est remplacé par un glissement vers le bas à un doigt en haut de la page avec le paramètre de rechargement existant ; les boutons de zoom visibles sont masqués et l’indicateur d’actualisation se termine à la fin du chargement, en cas d’erreur de la frame principale et à 100 % (refs #351)

## Version 1.16.5

* Correction : la distribution persistante des tactiles reste installée lorsque l’écouteur tactile externe de WebView est remplacé, afin que la navigation et le rechargement à deux doigts fonctionnent aussi avec les commandes de zoom visibles ; seuils, directions, décisions de consommation, navigation, rechargement et displayZoomControls restent inchangés (refs #343)

## Version 1.16.4

* Changement : version de diagnostic pour suivre les événements tactiles depuis la distribution dans l’activité à travers les conteneurs, les WebView, l’écouteur et l’assistant de gestes jusqu’à l’exécution des actions et au chargement des pages ; les identifiants de geste, numéros de séquence, données de pointeurs et résumés limités des mouvements sont consignés par processus sans modifier le comportement des gestes (refs #339, refs #331, refs #341)

## Version 1.16.3

* Changement : version de diagnostic pour circonscrire la transmission des événements tactiles dans le problème signalé avec les gestes multipoints ; les événements de l’activité et de l’écouteur, le focus de la fenêtre et la visibilité de la vue sont désormais consignés, la journalisation routinère du chargement des données est supprimée et les écritures concurrentes sont synchronisées, sans modifier le comportement des gestes (refs #331, refs #336)

## Version 1.16.2

* Changement : version de diagnostic pour le problème signalé avec les gestes multipoints ; les événements tactiles, les décisions des gestes et les actions exécutées sont désormais consignés dans le journal de diagnostic optionnel sans modification du comportement (refs #331)

## Version 1.16.1

* Correction : les changelogs localisés dans l’application affichaient encore la version précédente après v1.16.0 ; les fichiers de langue sont désormais maintenus à la racine du dépôt et regroupés par la CI, si bien que chaque langue affiche à nouveau la section actuelle (fixes #321)
* Changement : l’analyse statique du code avec Detekt et Android Lint s’exécute désormais dans la CI avec des bases de référence figées ; les nouveaux constats font échouer la compilation et les constats existants sont suivis dans les fichiers de base (refs #324)
* Changement : la logique de décision de l’écran WebView est désormais couverte par des tests hermétiques pour le sandbox et les conteneurs, les gestes multipoints et les insets de fenêtre ; la logique a été extraite vers des helpers testables sans changement de comportement (refs #249)

## Version 1.16.0

* Nouveauté : sauvegarde complète chiffrée : toutes les applications web, y compris leurs réglages et leur ordre, ainsi que les réglages globaux peuvent être exportées dans un unique fichier protégé par mot de passe et importées sur le même ou un autre appareil ; la clé est dérivée avec Argon2id, le fichier est chiffré avec AES-256-GCM, les applications web importées sont toujours créées comme nouvelles entrées et conservent leur adresse d'origine (resolves #273)
* Nouveauté : rappels de sauvegarde : lorsque le dernier export de la sauvegarde complète date de plus de 30 jours, l'application affiche une invitation discrète à créer une nouvelle sauvegarde chiffrée ; le rappel peut être désactivé définitivement dans les réglages et les données ne quittent jamais l'appareil (resolves #262)

## Version 1.15.6

* Changement : restructuration interne de l'écran WebView : la gestion des téléchargements, le dialogue d'avertissement SSL et les rappels du WebView sont désormais dans des modules séparés ; le comportement et l'interface restent inchangés (refs #268)
* Changement : les références restantes au nom du projet d'origine ont été supprimées des actualités de l'application, des fichiers README, des changelogs et du titre de partage des réglages (resolves #308)

## Version 1.15.5

* Correction : la grille de tuiles ne bascule plus de façon visible entre différents nombres de colonnes pendant le défilement ni pendant les captures de défilement du système ; le nombre provisoire de colonnes est désormais estimé à partir de la largeur de la fenêtre au lieu de zéro, les largeurs de liste non établies sont ignorées et chaque changement réel de colonnes est consigné dans le journal de diagnostic (corrige la constatation du nouveau test sur appareil de la correction de grille de la v1.15.4, refs #260)

## Version 1.15.4

* Correction : sur les écrans étendus (à partir de 840 dp, p. ex. tablettes et pliables en mode paysage), la grille de tuiles du panneau de liste du mode deux volets calcule désormais son nombre de colonnes d'après la largeur du panneau lui-même et non plus d'après la largeur totale de l'écran ; auparavant les tuiles étaient comprimées dans trop de colonnes étroites, si bien que les icônes n'étaient plus reconnaissables et que les titres étaient tronqués (corrige la régression constatée lors du test sur appareil de la v1.15.3, refs #260)

## Version 1.15.3

* Changement : l'application ne verrouille plus l'orientation de l'écran en mode portrait ; sur téléphones, tablettes et pliables, elle suit l'orientation de l'appareil, et la rotation conserve la session de l'application web, car les changements d'orientation sont gérés sans redémarrer l'activité (resolves #263)
* Correction : les téléchargements d'URL blob: aboutissent désormais ; auparavant ils échouaient silencieusement car le DownloadManager du système ne peut pas récupérer les URL blob internes au navigateur. Le blob est lu dans la page via JavaScript et enregistré dans Téléchargements ; les fichiers de plus de 64 Mo sont rejetés et un message s'affiche lorsque JavaScript est désactivé pour l'application web (resolves #265)
* Nouveau : disposition à deux volets sur les écrans étendus (840dp ou plus, p. ex. tablettes et pliables en paysage) : les tuiles restent à gauche, balayer une tuile vers la droite ouvre ses paramètres dans le volet droit, la toucher ouvre toujours l'application web ; sur les écrans plus petits, l'application conserve sa disposition à un seul volet inchangée (resolves #260)

## Version 1.15.2

* Nouveau : lorsque le contenu principal d’une page ne peut pas être chargé (par exemple hors ligne), l’application affiche une page d’erreur localisée avec un bouton « Réessayer » au lieu d’une page vide ; les erreurs des sous-ressources sont ignorées (resolves #264)
* Nouveau : les favicons sont mis en cache pendant sept jours ; l’icône en cache s’affiche instantanément, une actualisation échouée conserve la précédente et la désactivation d’une web app efface son cache (resolves #250)
* Nouveau : la session d’une web app est restaurée lorsqu’Android a terminé le processus en arrière-plan ; la page reprend là où elle s’était arrêtée, un démarrage à froid ouvre toujours l’adresse de base (resolves #247)
* Modification : TalkBack : le bouton d’ajout, la navigation retour et les tuiles des web apps annoncent des libellés localisés, la tuile prononce le nom de la web app et les boutons de recherche dans la page respectent le minimum de 48dp (resolves #251)
* Modification : durcissement de la CI : une publication exige un tag libre, une section de journal des modifications remplie et une issue de publication ouverte ; chaque exécution vérifie la parité des clés, des espaces réservés et des CDATA des fichiers de traduction (resolves #283)

## Version 1.15.1

* Nouveau: une URL partagée depuis une autre application via le menu de partage Android ouvre le dialogue d'ajout de site web avec l'URL préremplie (resolves #266)
* Nouveau: vérification discrète des mises à jour sur la page d'informations ; une fois par jour, l'application interroge l'API publique de GitHub et affiche un avis lorsqu'une version plus récente est disponible (resolves #248)
* Correction: ouvrir un PDF sans visionneuse PDF installée ne provoque plus de plantage ; un message signale la visionneuse manquante (resolves #267)
* Modification: le journal de diagnostic n'enregistre plus la valeur héritée sans objet maxID (resolves #259)

## Version 1.15.0

* Changement: l'écran des bibliothèques utilisées repose sur AboutLibraries 15.3.0 avec une interface Compose moderne (mode sombre et recherche intégrée) (resolves #153)
* Correction: la liste des préréglages d'agent utilisateur n'affiche plus plusieurs fois des entrées visuellement identiques (resolves #269)
* Changement: la page À propos indique que l'écran des bibliothèques utilisées n'est disponible qu'en anglais (resolves #239)

## Version 1.14.1

* Correction : la boîte de dialogue des nouveautés s’affiche de nouveau après une mise à jour ; le seuil obsolète du code de version ne se déclenchait jamais avec des codes séquentiels (resolves #235)
* Correction : le journal des modifications s’affiche dans la langue de l’application ; la section de la version actuelle est traduite, l’historique plus ancien reste en anglais (resolves #236)
* Correction : l’entrée de la politique de confidentialité de la page À propos ouvre le fichier localisé dans la langue de l’application (resolves #237)
* Correction : la barre d’outils de l’écran principal affiche l’icône colorée de l’application au lieu de la simple variante blanche (resolves #238)

## Version 1.14.0

* Nouveau : la langue de l’application est désormais sélectionnable dans les réglages ; douze langues plus le réglage système, appliqué immédiatement (resolves #223)
* Nouveau : la page À propos s’affiche dans la langue sélectionnée (refs #172)
* Nouveau : la boîte de dialogue des nouveautés est disponible dans dix langues supplémentaires ; la section de la version actuelle est traduite, les nouveautés plus anciennes restent en anglais (refs #172)
* Nouveau : les descriptions de la boutique (titre, texte court et complet) sont disponibles en treize langues (resolves #211)
* Nouveau : le README et la politique de confidentialité sont disponibles sur GitHub en douze langues (refs #213)
* Changement : toutes les images de marque sont générées à partir d’un seul nouveau logo ; les anciennes ressources et noms native_alpha sont entièrement supprimés (refs #210)
* Correction : les paragraphes d’introduction du README de base en anglais sont de nouveau en anglais (refs #227)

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


