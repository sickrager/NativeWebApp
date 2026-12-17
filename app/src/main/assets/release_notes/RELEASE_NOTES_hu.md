# NativeWebApp v1.16.0 (Magyar)

A NativeWebApp egy független nyílt forráskódú projekt, GPL-3.0 alatt közzétéve. Az alkalmazásnak csak egy verziója létezik; az előre elkészített APK-k a GitHub kiadási oldalán érhetők el.

## v1.16.0 kiadási jegyzetek

- Új: titkosított teljes biztonsági mentés: az összes webalkalmazás a beállításaikkal és sorrendjükkel együtt, valamint a globális beállítások egy jelszóval védett fájlba exportálhatók, és ugyanazon vagy másik eszközön importálhatók; a kulcs Argon2id segítségével származik, a fájl AES-256-GCM titkosítással védett, az importált webalkalmazások mindig új bejegyzésként jönnek létre, és megtartják eredeti címüket (resolves #273)
- Új: biztonsági mentési emlékeztetők: ha az utolsó teljes biztonsági mentési export 30 napnál régebbi, az alkalmazás diszkrét figyelmeztetést jelenít meg új titkosított mentés készítéséhez; az emlékeztető a beállításokban tartósan kikapcsolható, és az adatok sosem hagyják el az eszközt (resolves #262)

Teljes jegyzetek (angolul): RELEASE_NOTES.md
