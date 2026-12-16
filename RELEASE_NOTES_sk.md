# NativeWebApp v1.15.2 (Slovenčina)

NativeWebApp je udržiavaný fork projektu Native Alpha (cylonid), publikovaný pod GPL-3.0. Existuje iba jedna verzia aplikácie; hotové APK sú k dispozícii na stránke vydaní GitHub.

## Poznámky k vydaniu v1.15.2
- Nové: keď sa hlavný obsah stránky nedá načítať (napríklad offline), aplikácia namiesto prázdnej stránky zobrazí lokalizovanú chybovú stránku s tlačidlom na opätovný pokus; chyby jednotlivých čiastkových zdrojov sa ignorujú (resolves #264)
- Nové: favikony sa ukladajú do vyrovnávacej pamäte na sedem dní; uložená ikona sa zobrazí okamžite, neúspešné obnovenie ponechá predošlú a pri deaktivácii webovej aplikácie sa jej vyrovnávacia pamäť vymaže (resolves #250)
- Nové: relácia webovej aplikácie sa obnoví, keď Android proces na pozadí ukončil; stránka pokračuje tam, kde skončila, studené spustenie stále otvára základnú adresu (resolves #247)
- Zmena: TalkBack: tlačidlo pridania, navigácia späť a dlaždice webových aplikácií oznamujú lokalizované popisky, dlaždica vysloví názov webovej aplikácie a tlačidlá hľadania na stránke spĺňajú minimum 48dp (resolves #251)
- Zmena: posilnenie CI: vydanie vyžaduje voľný tag, vyplnenú sekciu zoznamu zmien a otvorený issue vydania; každé spustenie overuje paritu kľúčov, zástupných symbolov a CDATA prekladových súborov (resolves #283)

Kompletné poznámky (anglicky): RELEASE_NOTES.md
