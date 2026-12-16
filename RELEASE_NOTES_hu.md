# NativeWebApp v1.15.3 (Magyar)

A NativeWebApp a Native Alpha (cylonid) karbantartott forkja, GPL-3.0 alatt publikálva. Az alkalmazásnak csak egy verziója létezik; az előre elkészített APK-k a GitHub kiadási oldalán érhetők el.

## v1.15.3 kiadási jegyzetek
- Változás: az alkalmazás többé nem rögzíti a képernyő tájolását álló módban; telefonokon, táblagépeken és hajlítható eszközökön követi az eszköz tájolását, és a képernyő elforgatása megőrzi a webalkalmazás munkamenetét, mert a tájolásváltás aktivitás-újraindítás nélkül kerül kezelésre (resolves #263)
- Javítás: a blob: URL-ek letöltései most befejeződnek; korábban csendben meghiúsultak, mert a rendszer DownloadManagere nem tudja lekérni a böngészőn belüli blob URL-eket. A blob a JavaScript segítségével az oldalon belül kerül kiolvasásra és a Letöltések mappába mentésre; a 64 MB feletti fájlokat elutasítja, és ha a webalkalmazásnál a JavaScript le van tiltva, egy üzenet jelenik meg (resolves #265)
- Újítás: két paneles elrendezés kiterjesztett képernyőkön (840dp és szélesebb, pl. táblagépek és hajlítható eszközök fekvő módban): a csempék bal oldalon maradnak, egy csempét jobbra húzva a beállításai a jobb panelen nyílnak meg, megérintése pedig továbbra is megnyitja a webalkalmazást; kisebb képernyőkön az alkalmazás megtartja a korábbi egypaneles elrendezést (resolves #260)

Teljes jegyzetek (angolul): RELEASE_NOTES.md
