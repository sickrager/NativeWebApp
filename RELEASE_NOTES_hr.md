
# NativeWebApp v1.16.6 (Hrvatski)

NativeWebApp je neovisni projekt otvorenog koda, objavljen pod GPL-3.0. Postoji samo jedna verzija aplikacije; unaprijed izgrađene APK datoteke dostupne su na GitHub stranici izdanja.

## Napomene o izdanju v1.16.6

- Popravak: WebView sada prima cjelokupni tok dodirnih događaja; stabilni ID-ovi pokazivača, dominacija smjera i suzbijanje pinch geste sprječavaju lažnu navigaciju natrag i dvostruke radnje gesti, dok horizontalna navigacija s dva i tri prsta ostaje sačuvana (refs #351)
- Promjena: okomito ponovno učitavanje s dva prsta zamijenjeno je povlačenjem prema dolje jednim prstom na vrhu stranice pomoću postojeće postavke ponovnog učitavanja; vidljive tipke za zumiranje skrivene su, a pokazatelj osvježavanja završava po dovršetku učitavanja stranice, pri pogrešci glavnog okvira i pri 100 % (refs #351)

Potpune napomene (na engleskom): RELEASE_NOTES.md
