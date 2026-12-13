# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-9.0-red)
![SDK](https://img.shields.io/badge/SDK-35-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

NativeWebApp turns any website into a borderless, full-screen web app using the Android System WebView. Every web app keeps its own settings (JavaScript, cookies, adblock, permissions, dark mode, and more) and can be launched from a home screen shortcut.

This project is a maintained fork of [Native Alpha](https://github.com/cylonid/NativeAlphaForAndroid) by cylonid, renamed to NativeWebApp. All original code is licensed under the GNU General Public License v3.0; this fork retains the license and the original copyright notices in full.

## Features
* Shows any website in a borderless full-screen window using Android System WebView.
* Home screen shortcuts with automatically retrieved, high-resolution icons.
* Per-web-app settings: JavaScript, cookies, adblock filter lists, location/camera/microphone access, user agent, and more.
* Navigation via multi-touch gestures.
* Opt-in adblock with user-selectable filter lists.
* Sandbox containers: web apps are loaded in fully separated processes, cookies and data are not shared.
* Kiosk mode, biometric access protection per web app, time-span force dark mode.

## Notable differences to upstream
* Native adblock engine is built in-repo with 16 KB page-size alignment (NDK 28), making the app installable on modern 16 KB devices and acceptable for Google Play.
* Automated APK builds via GitHub Actions on every push.

## Download
No prebuilt binaries are published. Build it yourself with Android Studio or via the included GitHub Actions workflow (artifacts appear under the "Actions" tab). The GitHub release is functionally equivalent to the Plus version.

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
<summary>Q: What is the minimum Android version?</summary>
Android 9 and newer.
</details>

## Notable used libraries
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (vendored in-repo, 16 KB aligned)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) for testing

## License
NativeWebApp is Free Software: you can use, study, share and improve it at will. It is licensed under the [GNU General Public License v3.0](LICENSE), as published by the Free Software Foundation. NativeWebApp is based on [Native Alpha for Android](https://github.com/cylonid/NativeAlphaForAndroid) by cylonid; modifications are documented in the [changelog](changelog.md). The vendored `adblock-client` module contains portions of DuckDuckGo's ad-block engine, licensed under the Apache License 2.0, with copyright notices preserved.

## End User License Agreement
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
