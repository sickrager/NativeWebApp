# NativeWebApp v1.6.0

First stable release of NativeWebApp, a fork of Native Alpha (cylonid), published under GPL-3.0.

## Highlights since Native Alpha v1.5.2

- New application ID com.sickrager.nativewebapp; installable alongside the original app
- 16 KB page-size support (NDK 28, vendored adblock-client)
- Robust adblock initialization: a failing engine no longer crashes the app
- Crash fixes: web app launch, biometric toggle, image/download saving, long-tap context menu, settings save screen, sandbox restart loops
- Context menu: save image; new find-in-page search bar with match navigation and counting
- Security: Safe Browsing enabled by default with a per-web-app switch; SSL error dialog names the affected page
- Passkeys (WebAuthn) via the native androidx.webkit Credential Manager integration; explicit WebView autofill for password managers
- Dependency updates: jsoup 1.24.1, androidx.webkit 1.14.0
- CI builds with a stable signing key; releases published on the GitHub Releases page

## Wichtiger Hinweis / Important note

NativeWebApp ist ein Hobbyprojekt. Die Software wird ohne Garantie und ohne Gewährleistung bereitgestellt (GPL-3.0, "as is"). Die APK ist mit einem selbst erzeugten, nicht offiziellen Signaturzertifikat signiert.

NativeWebApp is a hobby project. The software is provided "as is", without warranty of any kind. The APK is signed with a self-created, unofficial signing certificate.
