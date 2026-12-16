# NativeWebApp v1.15.2 (Slovenščina)

NativeWebApp je vzdrževani cep (fork) projekta Native Alpha (cylonid), objavljen pod GPL-3.0. Obstaja samo ena različica aplikacije; vnaprej izdelane datoteke APK so na voljo na strani izdaj GitHub.

## Opombe o izdaji v1.15.2
- Novo: ko se glavna vsebina strani ne naloži (na primer brez povezave), aplikacija namesto prazne strani prikaže lokalizirano stran z napako in gumbom za ponovni poskus; napake posameznih pod-virov se ne upoštevajo (resolves #264)
- Novo: favikone se shranjujejo v predpomnilnik za sedem dni; predpomnjen ikon se prikaže takoj, neuspešna osvežitev obdrži prejšnjega, ob izklopu spletne aplikacije pa se njen predpomnilnik izbriše (resolves #250)
- Novo: seja spletne aplikacije se obnovi, ko je Android proces v ozadju končal; stran se nadaljuje tam, kjer je končala, hladen zagon pa še vedno odpre osnovni naslov (resolves #247)
- Sprememba: TalkBack: gumb za dodajanje, navigacija nazaj in ploščice spletnih aplikacij naznanijo lokalizirane oznake, ploščica izgovori ime spletne aplikacije, gumbi za iskanje na strani pa izpolnjujejo najmanjšo mero 48dp (resolves #251)
- Sprememba: okrepitev CI: objava zahteva prost tag, izpolnjen razdelek dnevnika sprememb in odprto izdajo-issue; vsak zagon preveri pariteto ključev, oznak mest in CDATA prevodnih datotek (resolves #283)

Popolne opombe (angleško): RELEASE_NOTES.md
