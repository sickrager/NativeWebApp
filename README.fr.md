# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

NativeWebApp transforme n'importe quel site web en application web plein écran et sans bordures grâce à la WebView système d'Android. Chaque application web conserve ses propres réglages et peut être lancée depuis un raccourci sur l'écran d'accueil, exactement comme une application native.

Ce projet est un développement indépendant et maintenu d'une base de code open source antérieure, distribué sous le nom de NativeWebApp. Tout le code d'origine est sous licence GNU General Public License v3.0 ; ce projet conserve intégralement la licence et les mentions de copyright d'origine. Les modifications sont documentées dans le [Changelog](changelog.md).

## Langues

Ce README est également disponible dans d'autres langues : [English](README.md), [Deutsch](README.de.md), [Español](README.es.md), [Português (Brasil)](README.pt.md), [Magyar](README.hu.md), [Slovenščina](README.sl.md), [Hrvatski](README.hr.md), [Slovenčina](README.sk.md), [Čeština](README.cs.md), [Italiano](README.it.md), [Українська](README.uk.md).

## Ce qu'elle fait

NativeWebApp affiche un site web par application web dans une fenêtre plein écran et sans bordures propulsée par la WebView système d'Android. Chaque application web est une entrée distincte dans l'application, peut être épinglée dans le lanceur comme raccourci avec sa propre icône en haute résolution et possède sa propre configuration :

* liste d'applications web façon tiroir d'applications : une grille réactive affiche plusieurs applications web par ligne ; toucher la favicon ou le titre ouvre l'application web ; les gestes de balayage suppriment une application web ou ouvrent ses réglages
* liste d'applications web triable : ordre manuel par glisser-déposer, par nom ou par date de création, sélectionnable depuis le menu de l'application
* JavaScript, cookies et cookies tiers
* bloqueur de publicités en option avec des listes de filtres au choix de l'utilisateur (jusqu'à 8 sources)
* conteneur sandbox : l'application web s'exécute dans un processus entièrement séparé, les cookies et les données ne sont donc pas partagés ; plusieurs sessions connectées du même site sont possibles
* user agent, avec une sélection de chaînes user agent de navigateurs actuels qui s'actualise automatiquement une fois par jour directement dans l'application (whatismybrowser.com) et est regroupée par navigateur et par plateforme (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser sur ordinateur et mobile), plus une entrée personnalisée pour la saisie manuelle
* accès à la position, à la caméra et au micro
* mode plein écran par application web : désactivé, les barres d'état et de navigation restent visibles
* mode sombre, mode ordinateur, restauration de session et comportement au démarrage
* protection d'accès biométrique par application web

Autres points forts :

* les favicons sont récupérées automatiquement et peuvent être retéléchargées à tout moment par un appui long sur le titre de l'application web ; une chaîne de repli (téléchargement direct du /favicon.ico et le service d'icônes DuckDuckGo) couvre les sites qui ne servent pas d'icône directement ; les petites icônes sont agrandies à la taille d'affichage
* navigation par gestes multi-touch et le geste retour du système (une page en arrière dans l'historique)
* mode kiosque et mode sombre forcé sur une plage horaire
* recherche dans la page avec navigation entre les correspondances, enregistrement d'une image via le menu contextuel
* Safe Browsing activé par défaut avec un interrupteur par application web et un dialogue d'erreur SSL clair
* configuration de sécurité réseau explicite : le contenu mixte est bloqué par défaut et uniquement autorisé pour les applications web avec consentement HTTP explicite
* l'accès aux fichiers de la WebView est désactivé sauf si l'application web est une cible file:// ; les pages d'erreur intégrées sont servies via l'androidx WebViewAssetLoader
* la liste des applications web (URL et réglages par application) est exclue des sauvegardes ADB et cloud par des règles de sauvegarde explicites
* l'ouverture d'URL externes utilise une comparaison exacte d'hôte (égal ou sous-domaine) ; les liens mailto s'ouvrent via ACTION_SENDTO ; les noms de fichiers téléchargés sont décodés et assainis
* passkeys (WebAuthn) et intégration améliorée avec le gestionnaire de mots de passe

## Versions

Il existe exactement une version de NativeWebApp, et c'est celle compilée depuis ce dépôt. Il n'y a pas d'édition Plus, de variante payante ni de build aux fonctions restreintes ; chaque fonction listée ci-dessus est incluse. L'APK est signée avec un certificat de signature auto-créé et non officiel.

## Téléchargement

Des APK précompilées sont publiées pour chaque version sur la [page GitHub Releases](https://github.com/sickrager/NativeWebApp/releases). La version actuelle est toujours disponible en tant que [dernière version](https://github.com/sickrager/NativeWebApp/releases/latest). Téléchargez son APK, transférez-la sur votre appareil et installez-la (en autorisant l'installation depuis des sources inconnues). L'identifiant de l'application est `com.sickrager.nativewebapp`, elle peut donc être installée à côté de l'application du projet d'origine.

Vous pouvez aussi la compiler vous-même avec Android Studio ou via le flux de travail GitHub Actions inclus (les artefacts apparaissent dans l'onglet « Actions »).

## Prérequis

* Android 17 (niveau d'API 37) ou plus récent
* une WebView système Android à jour ; NativeWebApp repose sur la WebView système et n'embarque pas son propre moteur de navigation

## Différences notables avec l'upstream

* Le moteur natif de blocage des publicités est compilé dans le dépôt avec un alignement de page de 16 Ko (NDK 28), ce qui rend l'application installable sur les appareils modernes de 16 Ko et acceptable pour Google Play.
* Compilations d'APK automatisées via GitHub Actions à chaque push, avec une clé de signature stable et une publication automatique des versions.
* L'intégralité de la base de code a été migrée en Kotlin.

## FAQ

<details>
<summary>Q : Pourquoi aurais-je besoin de cette application si n'importe quel navigateur mobile sait faire pareil ?</summary>
Les navigateurs mobiles ne peuvent généralement créer des raccourcis d'apparence native que si le site web propose un manifeste PWA. La plupart ne le font pas. De plus, il est impossible de configurer des réglages différents par site web dans un navigateur classique.
</details>

<details>
<summary>Q : Puis-je conserver plusieurs sessions connectées du même site ?</summary>
Oui, grâce à la fonction sandbox.
</details>

<details>
<summary>Q : Cette application est-elle un navigateur dédié avec son propre moteur ?</summary>
Non. Elle repose sur la WebView Android intégrée au système. Gardez toujours votre implémentation de WebView à jour.
</details>

<details>
<summary>Q : Existe-t-il une version Plus ou payante avec plus de fonctions ?</summary>
Non. Il n'existe qu'une seule version de NativeWebApp, compilée depuis ce dépôt, et elle contient toutes les fonctions. Des APK précompilées sont disponibles sur la page Releases.
</details>

<details>
<summary>Q : Où puis-je obtenir l'APK ?</summary>
Sur la page GitHub Releases de ce dépôt, ou en la compilant vous-même. Voir la section Téléchargement ci-dessus.
</details>

## Bibliothèques utilisées notables
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (intégrée au dépôt, alignée sur 16 Ko)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) pour les tests

## Licence
NativeWebApp est un logiciel libre : vous pouvez l'utiliser, l'étudier, le partager et l'améliorer à volonté. Il est sous [licence GNU General Public License v3.0](LICENSE), publiée par la Free Software Foundation. Le projet s'appuie sur une base de code open source antérieure sous la même licence, avec les mentions de copyright d'origine préservées ; les modifications sont documentées dans le [changelog](changelog.md). Le module intégré `adblock-client` contient des parties du moteur de blocage des publicités de DuckDuckGo, sous licence Apache License 2.0, avec les mentions de copyright préservées.

## Contrat de licence utilisateur final
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
