# NativeWebApp v1.15.2 (Čeština)

NativeWebApp je udržovaný fork projektu Native Alpha (cylonid), publikovaný pod GPL-3.0. Existuje pouze jedna verze aplikace; předpřipravené APK jsou k dispozici na stránce vydání GitHub.

## Poznámky k vydání v1.15.2
- Nové: když se hlavní obsah stránky nepodaří načíst (například offline), aplikace místo prázdné stránky zobrazí lokalizovanou chybovou stránku s tlačítkem pro nový pokus; chyby jednotlivých dílčích zdrojů se ignorují (resolves #264)
- Nové: favikony se ukládají do mezipaměti na sedm dní; uložená ikona se zobrazí okamžitě, neúspěšná aktualizace ponechá předchozí a při deaktivaci webové aplikace se její mezipaměť vymaže (resolves #250)
- Nové: relace webové aplikace se obnoví, když Android proces na pozadí ukončil; stránka pokračuje tam, kde skončila, studený start stále otevírá základní adresu (resolves #247)
- Změna: TalkBack: tlačítko přidání, navigace zpět a dlaždice webových aplikací oznamují lokalizované popisky, dlaždice vysloví název webové aplikace a tlačítka hledání na stránce splňují minimum 48dp (resolves #251)
- Změna: posílení CI: vydání vyžaduje volný tag, vyplněnou sekci seznamu změn a otevřený issue vydání; každé spuštění ověřuje paritu klíčů, zástupných symbolů a CDATA překladových souborů (resolves #283)

Kompletní poznámky (anglicky): RELEASE_NOTES.md
