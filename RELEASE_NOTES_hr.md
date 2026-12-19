
# NativeWebApp v1.16.1 (Hrvatski)

NativeWebApp je neovisni projekt otvorenog koda, objavljen pod GPL-3.0. Postoji samo jedna verzija aplikacije; unaprijed izgrađene APK datoteke dostupne su na GitHub stranici izdanja.

## Napomene o izdanju v1.16.1

- Ispravak: Lokalizirani changelogovi unutar aplikacije nakon v1.16.0 i dalje su prikazivali prethodnu verziju; jezične datoteke sada se održavaju u korijenu repozitorija i pakira ih CI, pa svaki jezik ponovno prikazuje trenutnu sekciju (fixes #321)
- Promjena: Statička analiza koda pomoću Detekta i Android Lint alata sada se izvodi u CI-ju sa zamrznutim baselineovima; novi nalazi prekidaju build, a postojeći se prate u baseline datotekama (refs #324)
- Promjena: Logika odlučivanja WebView zaslona sada je pokrivena hermetičkim testovima za sandbox i spremnike, višedodirne geste i umetke prozora (window insets); logika je bez promjene ponašanja izdvojena u pomoćne module koji se mogu testirati (refs #249)

Potpune napomene (na engleskom): RELEASE_NOTES.md
