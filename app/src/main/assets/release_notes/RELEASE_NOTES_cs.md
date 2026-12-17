# NativeWebApp v1.16.0 (Čeština)

NativeWebApp je nezávislý open-source projekt, publikovaný pod GPL-3.0. Existuje pouze jedna verze aplikace; předpřipravené APK jsou k dispozici na stránce vydání GitHub.

## Poznámky k vydání v1.16.0

- Nové: šifrovaná úplná záloha: všechny webové aplikace včetně jejich nastavení a pořadí plus globální nastavení lze exportovat do jednoho souboru chráněného heslem a importovat na stejném nebo jiném zařízení; klíč je odvozen pomocí Argon2id, soubor je šifrován AES-256-GCM, importované webové aplikace se vždy vytvoří jako nové položky a zachovají svou původní adresu (resolves #273)
- Nové: připomínky záloh: pokud poslední export úplné zálohy proběhl před více než 30 dny, aplikace zobrazí diskrétní upozornění k vytvoření nové šifrované zálohy; připomínku lze v nastavení trvale vypnout a data nikdy neopustí zařízení (resolves #262)

Kompletní poznámky (anglicky): RELEASE_NOTES.md
