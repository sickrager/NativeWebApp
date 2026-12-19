
# NativeWebApp v1.16.1 (Magyar)

A NativeWebApp egy független nyílt forráskódú projekt, GPL-3.0 alatt közzétéve. Az alkalmazásnak csak egy verziója létezik; az előre elkészített APK-k a GitHub kiadási oldalán érhetők el.

## v1.16.1 kiadási jegyzetek

- Javítás: A honosított alkalmazáson belüli changelogok a v1.16.0 után is az előző verziót mutatták; a nyelvi fájlokat mostantól a tároló gyökerében karbantartjuk és a CI csomagolja, így minden nyelv ismét az aktuális szakaszt jeleníti meg (fixes #321)
- Változás: A Detekt és az Android Lint statikus kódelemzése mostantól befagyasztott baseline-okkal fut a CI-ben; az új észrevételek meghiúsítják a buildet, a meglévők a baseline-fájlokban szerepelnek (refs #324)
- Változás: A WebView-képernyő döntési logikáját mostantól hermetikus tesztek fedik le a sandbox és tárolók, a többujjas gesztusok és az ablak-beugrók (window insets) esetén; a logika viselkedésváltozás nélkül, tesztelhető segédosztályokba került (refs #249)

Teljes jegyzetek (angolul): RELEASE_NOTES.md
