# NativeWebApp v1.16.0 (Slovenčina)

NativeWebApp je nezávislý open-source projekt, publikovaný pod GPL-3.0. Existuje iba jedna verzia aplikácie; hotové APK sú k dispozícii na stránke vydaní GitHub.

## Poznámky k vydaniu v1.16.0

- Nové: šifrovaná úplná záloha: všetky webové aplikácie vrátane ich nastavení a poradia plus globálne nastavenia možno exportovať do jedného súboru chráneného heslom a importovať na tom istom alebo inom zariadení; kľúč je odvodený pomocou Argon2id, súbor je šifrovaný AES-256-GCM, importované webové aplikácie sa vždy vytvoria ako nové položky a zachovajú si svoju pôvodnú adresu (resolves #273)
- Nové: pripomienky záloh: ak posledný export úplnej zálohy prebehol pred viac než 30 dňami, aplikácia zobrazí diskrétné upozornenie na vytvorenie novej šifrovanej zálohy; pripomienku možno v nastaveniach trvalo vypnúť a údaje nikdy neopustia zariadenie (resolves #262)

Kompletné poznámky (anglicky): RELEASE_NOTES.md
