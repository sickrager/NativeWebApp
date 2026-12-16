# NativeWebApp v1.15.3 (Čeština)

NativeWebApp je udržovaný fork projektu Native Alpha (cylonid), publikovaný pod GPL-3.0. Existuje pouze jedna verze aplikace; předpřipravené APK jsou k dispozici na stránce vydání GitHub.

## Poznámky k vydání v1.15.3
- Změna: aplikace už neuzamyká orientaci obrazovky na režim na výšku; na telefonech, tabletech a skládacích zařízeních se řídí orientací zařízení a otočení obrazovky zachovává relaci webové aplikace, protože změny orientace se zpracovávají bez restartu aktivity (resolves #263)
- Oprava: stahování z blob: URL nyní proběhne úspěšně; dříve tiše selhávalo, protože systémový DownloadManager nedokáže získat URL blob interní pro prohlížeč. Blob se načte přímo na stránce pomocí JavaScriptu a uloží do složky Stažené; soubory nad 64 MB se odmítnou a když má webová aplikace zakázaný JavaScript, zobrazí se upozornění (resolves #265)
- Nová funkce: dvoupanelové rozložení na rozšířených obrazovkách (840dp a více, např. tablety a skládací zařízení na šířku): dlaždice zůstávají vlevo, přetažení dlaždice doprava otevře její nastavení v pravém panelu a klepnutí na ni stále otevírá webovou aplikaci; na menších obrazovkách aplikace zachovává dosavadní jednopanelové rozložení (resolves #260)

Kompletní poznámky (anglicky): RELEASE_NOTES.md
