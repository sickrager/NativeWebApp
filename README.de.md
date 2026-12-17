# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

NativeWebApp verwandelt jede Website mit der Android-System-WebView in eine rahmenlose Vollbild-Web-App. Jede Web-App behält ihre eigenen Einstellungen und lässt sich über eine Verknüpfung auf dem Startbildschirm starten, genau wie eine native App.

Dieses Projekt ist eine unabhängige, kontinuierlich gepflegte Weiterentwicklung einer früheren Open-Source-Codebasis und wird als NativeWebApp vertrieben. Der gesamte ursprüngliche Code steht unter der GNU General Public License v3.0; dieses Projekt behält die Lizenz und die ursprünglichen Urheberrechtshinweise vollständig bei. Änderungen sind im [Changelog](changelog.md) dokumentiert.

## Sprachen

Dieses README ist auch in anderen Sprachen verfügbar: [English](README.md), [Español](README.es.md), [Português (Brasil)](README.pt.md), [Magyar](README.hu.md), [Slovenščina](README.sl.md), [Hrvatski](README.hr.md), [Slovenčina](README.sk.md), [Čeština](README.cs.md), [Italiano](README.it.md), [Français](README.fr.md), [Українська](README.uk.md).

## Funktionen

NativeWebApp zeigt jede Website als eigene Web-App in einem rahmenlosen Vollbildfenster an, das von der Android-System-WebView bereitgestellt wird. Jede Web-App ist ein eigener Eintrag in der App, kann mit ihrem eigenen hochauflösenden Icon als Verknüpfung im Launcher angeheftet werden und bringt ihre eigene Konfiguration mit:

* Web-App-Liste im App-Drawer-Stil: ein reaktionsfähiges Raster zeigt mehrere Web-Apps pro Zeile; ein Tipp auf das Favicon oder den Titel öffnet die Web-App; Wischgesten entfernen eine Web-App oder öffnen ihre Einstellungen
* sortierbare Web-App-Liste: manuelle Reihenfolge per Drag-and-drop, nach Name oder nach Erstellungsdatum, im App-Menü wählbar
* JavaScript, Cookies und Drittanbieter-Cookies
* opt-in-Werbeblocker mit selbst wählbaren Filterlisten (bis zu 8 Quellen)
* Sandbox-Container: die Web-App läuft in einem vollständig getrennten Prozess, Cookies und Daten werden nicht geteilt; mehrere gleichzeitige Anmeldungen auf derselben Website sind möglich
* User Agent, einschließlich einer Auswahl aktueller Browser-Kennungen, die einmal täglich automatisch direkt in der App aktualisiert wird (whatismybrowser.com) und nach Browser und Plattform gruppiert ist (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser auf Desktop- und Mobilplattformen), plus ein eigener Eintrag für manuelle Eingaben
* Zugriff auf Standort, Kamera und Mikrofon
* Vollbildmodus je Web-App: wenn deaktiviert, bleiben Status- und Navigationsleiste sichtbar
* Dunkelmodus, Desktop-Modus, Sitzungswiederherstellung und Startverhalten
* biometrische Zugriffssperre je Web-App

Weitere Highlights:

* Favicons werden automatisch geladen und können jederzeit über einen Langdruck auf den Titel der Web-App neu geladen werden; eine Rückfallkette (direkter /favicon.ico-Abruf und der DuckDuckGo-Icon-Dienst) deckt Websites ab, die kein Icon direkt ausliefern; kleine Icons werden auf die Anzeigegröße hochskaliert
* Navigation über Multitouch-Gesten und die System-Zurück-Geste (eine Seite zurück in der Chronik)
* Kiosk-Modus und zeitgesteuerter erzwungener Dunkelmodus
* Seitensuche mit Treffernavigation, Bild speichern über das Kontextmenü
* Safe Browsing standardmäßig aktiviert mit Schalter je Web-App und eindeutigem SSL-Fehlerdialog
* explizite Netzwerksicherheitskonfiguration: Mixed Content wird standardmäßig blockiert und nur für Web-Apps mit ausdrücklicher HTTP-Zustimmung erlaubt
* WebView-Dateizugriff deaktiviert, sofern die Web-App kein file://-Ziel ist; mitgelieferte Fehlerseiten werden über den androidx WebViewAssetLoader ausgeliefert
* die Web-App-Liste (URLs und Einstellungen je Web-App) wird über explizite Backup-Regeln von ADB- und Cloud-Backups ausgeschlossen
* das Öffnen externer URLs nutzt einen exakten Host-Vergleich (gleich oder Subdomain); mailto-Links öffnen sich über ACTION_SENDTO; Dateinamen von Downloads werden dekodiert und bereinigt
* Passkeys (WebAuthn) und verbesserte Passwortmanager-Integration

## Versionen

Es gibt genau eine Version von NativeWebApp, und zwar die aus diesem Repository. Es gibt keine Plus-Edition, keine kostenpflichtige Variante und keinen funktionsbeschränkten Build; jede oben genannte Funktion ist enthalten. Die APK ist mit einem selbst erstellten, inoffiziellen Signaturzertifikat signiert.

## Download

Vorgefertigte APKs werden für jedes Release auf der [GitHub-Releases-Seite](https://github.com/sickrager/NativeWebApp/releases) veröffentlicht. Die aktuelle Version ist immer als [letztes Release](https://github.com/sickrager/NativeWebApp/releases/latest) verfügbar. Laden Sie die APK herunter, übertragen Sie sie auf Ihr Gerät und installieren Sie sie (Installation aus unbekannten Quellen erlauben). Die Application-ID ist `com.sickrager.nativewebapp`, die App lässt sich also parallel zur App des ursprünglichen Projekts installieren.

Alternativ bauen Sie die App selbst mit Android Studio oder über den mitgelieferten GitHub-Actions-Workflow (Artifacts erscheinen unter dem Tab „Actions").

## Voraussetzungen

* Android 17 (API-Level 37) oder neuer
* eine aktuelle Android-System-WebView; NativeWebApp setzt auf die System-WebView und bringt keine eigene Browser-Engine mit

## Wesentliche Unterschiede zum Upstream

* Die native Werbeblock-Engine wird im eigenen Repository mit 16-KB-Seitenausrichtung gebaut (NDK 28); die App ist damit auf modernen 16-KB-Geräten installierbar und für Google Play akzeptabel.
* Automatisierte APK-Builds über GitHub Actions bei jedem Push, mit stabilem Signaturschlüssel und automatischer Release-Veröffentlichung.
* Die gesamte Codebasis wurde nach Kotlin migriert.

## FAQ

<details>
<summary>F: Wofür brauche ich diese App, wenn jeder mobile Browser dasselbe kann?</summary>
Mobile Browser können Verknüpfungen mit nativem Aussehen meist nur dann anlegen, wenn die Website ein PWA-Manifest anbietet. Die meisten Websites tun das nicht. Außerdem lassen sich in einem normalen Browser keine unterschiedlichen Einstellungen je Website konfigurieren.
</details>

<details>
<summary>F: Kann ich mehrere gleichzeitige Anmeldungen auf derselben Website behalten?</summary>
Ja, mit der Sandbox-Funktion.
</details>

<details>
<summary>F: Ist diese App ein eigener Web-Browser mit eigener Browser-Engine?</summary>
Nein. Sie nutzt die im System integrierte Android-WebView. Halten Sie Ihre WebView-Implementierung immer aktuell.
</details>

<details>
<summary>F: Gibt es eine Plus- oder kostenpflichtige Version mit mehr Funktionen?</summary>
Nein. Es gibt nur eine Version von NativeWebApp, gebaut aus diesem Repository, und sie enthält jede Funktion. Vorgefertigte APKs sind auf der Releases-Seite verfügbar.
</details>

<details>
<summary>F: Wo erhalte ich die APK?</summary>
Über die GitHub-Releases-Seite dieses Repositorys oder durch einen eigenen Build. Siehe den Abschnitt „Download" oben.
</details>

## Wesentliche verwendete Bibliotheken
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (im Repository integriert, 16-KB-ausgerichtet)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) für Tests

## Lizenz
NativeWebApp ist Freie Software: Sie dürfen sie nach Belieben nutzen, untersuchen, weitergeben und verbessern. Sie steht unter der [GNU General Public License v3.0](LICENSE), veröffentlicht von der Free Software Foundation. Das Projekt baut auf einer früheren Open-Source-Codebasis unter derselben Lizenz auf, wobei die ursprünglichen Urheberrechtshinweise erhalten bleiben; Änderungen sind im [Changelog](changelog.md) dokumentiert. Das integrierte Modul `adblock-client` enthält Teile der Werbeblock-Engine von DuckDuckGo, lizenziert unter der Apache License 2.0, mit erhaltenen Urheberrechtshinweisen.

## Endnutzer-Lizenzvertrag
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
