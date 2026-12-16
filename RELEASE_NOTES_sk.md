# NativeWebApp v1.15.3 (Slovenčina)

NativeWebApp je udržiavaný fork projektu Native Alpha (cylonid), publikovaný pod GPL-3.0. Existuje iba jedna verzia aplikácie; hotové APK sú k dispozícii na stránke vydaní GitHub.

## Poznámky k vydaniu v1.15.3
- Zmena: aplikácia už nezamyká orientáciu obrazovky na portrét; na telefónoch, tabletoch a skladacích zariadeniach sa riadi orientáciou zariadenia a otočenie obrazovky zachováva reláciu webovej aplikácie, pretože zmeny orientácie sa spracúvajú bez reštartu aktivity (resolves #263)
- Oprava: sťahovanie z blob: URL teraz prebehne úspešne; predtým potichu zlyhávalo, pretože systémový DownloadManager nedokáže získať URL blob interné pre prehliadač. Blob sa načíta priamo na stránke pomocou JavaScriptu a uloží do priečinka Na stiahnutie; súbory nad 64 MB sa odmietajú a keď má webová aplikácia zakázaný JavaScript, zobrazí sa upozornenie (resolves #265)
- Nová funkcia: dvojpanelové rozloženie na rozšírených obrazovkách (840dp a viac, napr. tablety a skladacie zariadenia na šírku): dlaždice zostávajú vľavo, potiahnutie dlaždice doprava otvorí jej nastavenia v pravom paneli a klepnutie na ňu naďalej otvára webovú aplikáciu; na menších obrazovkách si aplikácia zachováva doterajšie jednopanelové rozloženie (resolves #260)

Kompletné poznámky (anglicky): RELEASE_NOTES.md
