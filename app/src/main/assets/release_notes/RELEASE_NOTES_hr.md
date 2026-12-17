# NativeWebApp v1.16.0 (Hrvatski)

NativeWebApp je neovisni projekt otvorenog koda, objavljen pod GPL-3.0. Postoji samo jedna verzija aplikacije; unaprijed izgrađene APK datoteke dostupne su na GitHub stranici izdanja.

## Napomene o izdanju v1.16.0

- Novo: šifrirana potpuna sigurnosna kopija: sve web aplikacije zajedno s njihovim postavkama i redoslijedom te globalne postavke mogu se izvesti u jednu lozinkom zaštićenu datoteku i uvesti na istom ili drugom uređaju; ključ se izvodi Argon2idom, datoteka je šifrirana AES-256-GCM, uvezene web aplikacije uvijek se stvaraju kao novi unosi i zadržavaju svoju izvornu adresu (resolves #273)
- Novo: podsjetnici za sigurnosne kopije: ako je zadnji izvoz potpune sigurnosne kopije stariji od 30 dana, aplikacija prikazuje diskretni savjet da se stvori nova šifrirana sigurnosna kopija; podsjetnik se u postavkama može trajno isključiti, a podaci nikada ne napuštaju uređaj (resolves #262)

Potpune napomene (na engleskom): RELEASE_NOTES.md
