# NativeWebApp v1.15.2 (Hrvatski)

NativeWebApp je održavani fork programa Native Alpha (cylonid), objavljen pod GPL-3.0. Postoji samo jedna verzija aplikacije; unaprijed izgrađene APK datoteke dostupne su na GitHub stranici izdanja.

## Napomene o izdanju v1.15.2
- Novo: kada se glavni sadržaj stranice ne može učitati (na primjer izvan mreže), aplikacija umjesto prazne stranice prikazuje lokaliziranu stranicu s pogreškom i gumbom za ponovni pokušaj; pogreške pojedinačnih podresursa se zanemaruju (resolves #264)
- Novo: favikone se pohranjuju u predmemoriju sedam dana; predmemorirana ikona pojavljuje se odmah, neuspješno osvježavanje zadržava prethodnu, a isključivanjem web-aplikacije briše se njezina predmemorija (resolves #250)
- Novo: sesija web-aplikacije se obnavlja kad je Android proces u pozadini prekinuo; stranica se nastavlja tamo gdje je stala, hladno pokretanje i dalje otvara osnovnu adresu (resolves #247)
- Promjena: TalkBack: gumb za dodavanje, navigacija unatrag i pločice web-aplikacija najavljuju lokalizirane oznake, pločica izgovara ime web-aplikacije, a gumbi za traženje u stranici ispunjavaju minimum od 48dp (resolves #251)
- Promjena: ojačanje CI-a: objava zahtijeva slobodan tag, popunjen odjeljak evidencije promjena i otvoreni issue izdanja; svako pokretanje provjerava paritet ključeva, rezerviranih mjesta i CDATA datoteka prijevoda (resolves #283)

Potpune napomene (na engleskom): RELEASE_NOTES.md
