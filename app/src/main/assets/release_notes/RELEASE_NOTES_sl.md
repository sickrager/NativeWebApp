# NativeWebApp v1.16.0 (Slovenščina)

NativeWebApp je neodvisen odprtokodni projekt, objavljen pod GPL-3.0. Obstaja samo ena različica aplikacije; vnaprej izdelane datoteke APK so na voljo na strani izdaj GitHub.

## Opombe o izdaji v1.16.0

- Novo: šifrirana popolna varnostna kopija: vse spletne aplikacije skupaj z njihovimi nastavitvami in vrstnim redom ter globalne nastavitve je mogoče izvoziti v eno z geslom zaščiteno datoteko in uvoziti na isti ali drugi napravi; ključ je izpeljan z Argon2id, datoteka je šifrirana z AES-256-GCM, uvožene spletne aplikacije se vedno ustvarijo kot novi vnosi in obdržijo svoj prvotni naslov (resolves #273)
- Novo: opomniki za varnostne kopije: če je bil zadnji izvoz popolne varnostne kopije pred več kot 30 dnevi, aplikacija prikaže diskretno opozorilo, naj se ustvari nova šifrirana varnostna kopija; opomnik je v nastavitvah mogoče trajno izklopiti, podatki nikoli ne zapustijo naprave (resolves #262)

Popolne opombe (angleško): RELEASE_NOTES.md
