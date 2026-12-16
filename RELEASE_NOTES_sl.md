# NativeWebApp v1.15.3 (Slovenščina)

NativeWebApp je vzdrževani cep (fork) projekta Native Alpha (cylonid), objavljen pod GPL-3.0. Obstaja samo ena različica aplikacije; vnaprej izdelane datoteke APK so na voljo na strani izdaj GitHub.

## Opombe o izdaji v1.15.3
- Sprememba: aplikacija ne zaklene več usmerjenosti zaslona v pokončni način; na telefonih, tablicah in zložljivih napravah sledi usmerjenosti naprave, obračanje zaslona pa ohranja sejo spletne aplikacije, saj se spremembe usmerjenosti obdelujejo brez ponovnega zagona dejavnosti (resolves #263)
- Popravek: prenosi z blob: URL-jev se zdaj dokončajo; prej so tiho spodleteli, ker sistemski DownloadManager ne more pridobiti naslovov blob, notranjih za brskalnik. Blob se prebere znotraj strani s pomočjo JavaScripta in shrani v mapo Prenosi; datoteke nad 64 MB se zavrnejo, ob izklopljenem JavaScriptu za spletno aplikacijo pa se prikazuje opomba (resolves #265)
- Novost: dvopasovna postavitev na razširjenih zaslonih (840dp in več, npr. tablice in zložljive naprave v ležeči usmerjenosti): ploščice ostanejo levo, povlek ploščice desno odpre njene nastavitve v desnem pasu, tapnanje pa še vedno odpre spletno aplikacijo; na manjših zaslonih aplikacija ohranja dosedanjo enopasovno postavitev (resolves #260)

Popolne opombe (angleško): RELEASE_NOTES.md
