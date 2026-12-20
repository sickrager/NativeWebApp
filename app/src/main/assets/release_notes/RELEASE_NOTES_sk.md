
# NativeWebApp v1.16.6 (Slovenčina)

NativeWebApp je nezávislý open-source projekt, publikovaný pod GPL-3.0. Existuje iba jedna verzia aplikácie; hotové APK sú k dispozícii na stránke vydaní GitHub.

## Poznámky k vydaniu v1.16.6

- Oprava: WebView teraz prijíma úplný tok dotykových udalostí; stabilné ID ukazovateľov, dominancia smeru a potlačenie pinch gesta zabraňujú falošnej navigácii späť a dvojitému vykonaniu gest, pričom horizontálna navigácia dvoma a tromi prstami zostáva zachovaná (refs #351)
- Zmena: Vertikálne obnovenie dvoma prstami je nahradené potiahnutím jedným prstom nadol na začiatku stránky pomocou existujúceho nastavenia obnovenia; viditeľné tlačidlá zoomu sú skryté a indikátor obnovenia sa ukončí po dokončení načítania stránky, pri chybe hlavného rámca a pri načítaní na 100 % (refs #351)

Kompletné poznámky (anglicky): RELEASE_NOTES.md
