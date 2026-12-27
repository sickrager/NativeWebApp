
# NativeWebApp v1.17.8 (Magyar)

A NativeWebApp egy független nyílt forráskódú projekt, GPL-3.0 alatt közzétéve. Az alkalmazásnak csak egy verziója létezik; az előre elkészített APK-k a GitHub kiadási oldalán érhetők el.

## v1.17.8 kiadási jegyzetek

- Javítás: Ha a natív találatvizsgálat UNKNOWN_TYPE értéket ad, a kép hosszú érintéséhez korlátozott DOM-alapú tartalékmechanizmus kapcsolódik; csak a vizuálisan eltalált elemet és annak leszármazott képeit veszi figyelembe látható, az érintési pontot tartalmazó téglalappal, és csak HTTP(S) URL-címeket fogad el; a natív képfelismerés, valamint a PDF- és a meglévő blob:-letöltések változatlanok maradnak, a tényleges hatást még a készüléken kell megerősíteni (refs #389)

Teljes jegyzetek (angolul): RELEASE_NOTES.md
