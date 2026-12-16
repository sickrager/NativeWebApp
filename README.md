# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

NativeWebApp verwandelt jede Website mit der Android-System-WebView in eine rahmenlose Vollbild-Web-App. Jede Web-App behält ihre eigenen Einstellungen und lässt sich über eine Verknüpfung auf dem Startbildschirm starten, genau wie eine native App.

Dieses Projekt ist ein gepflegter Fork von [Native Alpha](https://github.com/cylonid/NativeAlphaForAndroid) von cylonid, umbenannt in NativeWebApp. Der gesamte ursprüngliche Code steht unter der GNU General Public License v3.0; dieser Fork behält die Lizenz und die ursprünglichen Urheberrechtshinweise vollständig bei. Änderungen sind im [Changelog](changelog.md) dokumentiert.

## Languages

This README is also available in other languages: [Deutsch](README.de.md), [Español](README.es.md), [Português (Brasil)](README.pt.md), [Magyar](README.hu.md), [Slovenščina](README.sl.md), [Hrvatski](README.hr.md), [Slovenčina](README.sk.md), [Čeština](README.cs.md), [Italiano](README.it.md), [Français](README.fr.md), [Українська](README.uk.md).

## What it does

NativeWebApp displays one website per web app in a borderless, full-screen window powered by the Android System WebView. Each web app is a separate entry in the app, can be pinned to the launcher as a shortcut with its own high-resolution icon, and carries its own configuration:

* App-drawer-style web app list: a responsive grid shows several web apps per row; tapping the favicon or the title opens the web app; swipe actions remove a web app or open its settings
* sortable web app list: manual order via drag and drop, by name, or by creation date, selectable from the app menu
* JavaScript, cookies and third-party cookies
* opt-in adblock with user-selectable filter lists (up to 8 sources)
* sandbox container: the web app runs in a fully separated process, so cookies and data are not shared; multiple log-in sessions of the same website are possible
* user agent, including a selection of current browser user agent strings that is refreshed automatically once a day directly in the app (whatismybrowser.com) and grouped by browser and platform (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser on desktop and mobile platforms), plus a custom entry for manual input
* location, camera and microphone access
* fullscreen mode per web app: when disabled, the status and navigation bars remain visible
* dark mode, desktop mode, session restore and startup behaviour
* per-web-app biometric access protection

Further highlights:

* favicons are fetched automatically and can be re-downloaded at any time via a long press on the web app title; a fallback chain (direct /favicon.ico download and the DuckDuckGo icon service) covers sites that do not serve an icon directly; small icons are scaled up to the display size
* navigation via multi-touch gestures and the system back gesture (one page back in the history)
* kiosk mode and time-span force dark mode
* find-in-page with match navigation, save image via the context menu
* Safe Browsing enabled by default with a per-web-app switch, and a clear SSL error dialog
* explicit network security configuration: mixed content is blocked by default and only permitted for web apps with explicit HTTP consent
* WebView file access disabled unless the web app is a file:// target; bundled error pages served via the androidx WebViewAssetLoader
* the web app list (URLs and per-web-app settings) is excluded from ADB and cloud backups via explicit backup rules
* external URL opening uses an exact host comparison (equal or subdomain); mailto links open via ACTION_SENDTO; download file names are decoded and sanitised
* passkeys (WebAuthn) and improved password manager integration

## Versions

There is exactly one version of NativeWebApp, and it is the one built from this repository. There is no Plus edition, no paid variant and no feature-restricted build; every feature listed above is included. The APK is signed with a self-created, unofficial signing certificate.

## Download

Prebuilt APKs are published for every release on the [GitHub Releases page](https://github.com/sickrager/NativeWebApp/releases). The current version is always available as the [latest release](https://github.com/sickrager/NativeWebApp/releases/latest). Download its APK, transfer it to your device and install it (allowing installation from unknown sources). The application ID is `com.sickrager.nativewebapp`, so the app can be installed alongside the original Native Alpha.

Alternatively, build it yourself with Android Studio or via the included GitHub Actions workflow (artifacts appear under the "Actions" tab).

## Requirements

* Android 17 (API level 37) or newer
* an up-to-date Android System WebView; NativeWebApp relies on the system WebView and does not ship its own browser engine

## Notable differences to upstream

* Native adblock engine is built in-repo with 16 KB page-size alignment (NDK 28), making the app installable on modern 16 KB devices and acceptable for Google Play.
* Automated APK builds via GitHub Actions on every push, with a stable signing key and automatic release publishing.
* Entire codebase migrated to Kotlin.

## FAQ

<details>
<summary>Q: Why would I need this app if any mobile browser can do the same?</summary>
Mobile browsers usually can only create shortcuts with a native look if the website offers a PWA manifest. Most websites do not. Additionally, you cannot configure different settings per website in a regular browser.
</details>

<details>
<summary>Q: Can I keep multiple log-in sessions of the same website?</summary>
Yes, using the sandbox feature.
</details>

<details>
<summary>Q: Is this app a dedicated web browser with its own browser engine?</summary>
No. It relies on the system built-in Android WebView. Always keep your WebView implementation up to date.
</details>

<details>
<summary>Q: Is there a Plus or paid version with more features?</summary>
No. There is only one version of NativeWebApp, built from this repository, and it contains every feature. Prebuilt APKs are available on the Releases page.
</details>

<details>
<summary>Q: Where do I get the APK?</summary>
From the GitHub Releases page of this repository, or by building it yourself. See the Download section above.
</details>

## Notable used libraries
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (vendored in-repo, 16 KB aligned)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) for testing

## License
NativeWebApp is Free Software: you can use, study, share and improve it at will. It is licensed under the [GNU General Public License v3.0](LICENSE), as published by the Free Software Foundation. NativeWebApp is based on [Native Alpha for Android](https://github.com/cylonid/NativeAlphaForAndroid) by cylonid; modifications are documented in the [changelog](changelog.md). The vendored `adblock-client` module contains portions of DuckDuckGo's ad-block engine, licensed under the Apache License 2.0, with copyright notices preserved.

## End User License Agreement
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
