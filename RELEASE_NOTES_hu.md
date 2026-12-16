# NativeWebApp v1.15.2 (Magyar)

A NativeWebApp a Native Alpha (cylonid) karbantartott forkja, GPL-3.0 alatt publikálva. Az alkalmazásnak csak egy verziója létezik; az előre elkészített APK-k a GitHub kiadási oldalán érhetők el.

## v1.15.2 kiadási jegyzetek
- Új: ha egy oldal fő tartalma nem tölthető be (például kapcsolat nélkül), az alkalmazás üres oldal helyett honosított hibaoldalt jelenít meg újrapróbálkozás gombbal; a részerőforrások hibái figyelmen kívül maradnak (resolves #264)
- Új: a faviconok hét napig gyorsítótárazódnak; a gyorsítótárazott ikon azonnal megjelenik, a sikertelen frissítés megtartja az előzőt, és egy webalkalmazás kikapcsolásakor a gyorsítótára törlődik (resolves #250)
- Új: a webalkalmazás munkamenete visszaáll, ha az Android a háttérben leállította a folyamatot; az oldal ott folytatódik, ahol abbamaradt, a hideg indítás továbbra is az alapcímet nyitja (resolves #247)
- Változás: TalkBack: a hozzáadás gomb, a vissza navigáció és a webalkalmazás-csempék honosított feliratokat jelentenek be, a csempe a webalkalmazás nevét mondja ki, és az oldalon keresés gombjai megfelelnek az 48dp-es minimumnak (resolves #251)
- Változás: CI-megerősítés: a kiadáshoz szabad tag, kitöltött változásnapló-szakasz és nyitott kiadási issue szükséges; minden futás ellenőrzi a fordítási fájlok kulcs-, helyőrző- és CDATA-paritását (resolves #283)

Teljes jegyzetek (angolul): RELEASE_NOTES.md
