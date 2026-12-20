
# NativeWebApp v1.16.6 (Čeština)

NativeWebApp je nezávislý open-source projekt, publikovaný pod GPL-3.0. Existuje pouze jedna verze aplikace; předpřipravené APK jsou k dispozici na stránce vydání GitHub.

## Poznámky k vydání v1.16.6

- Oprava: WebView nyní obdrží úplný tok dotykových událostí; stabilní ID ukazatelů, dominance směru a potlačení pinch gesta zabraňují falešné navigaci zpět a dvojitému provedení gest, zatímco horizontální navigace dvěma a třemi prsty zůstává zachována (refs #351)
- Změna: Vertikální obnovení dvěma prsty je nahrazeno obnovením tažením jedním prstem dolů na začátku stránky pomocí stávajícího nastavení obnovení; viditelná tlačítka zoomu jsou skryta a indikátor obnovení se ukončí po dokončení načítání stránky, při chybě hlavního rámce a při načtení na 100 % (refs #351)

Kompletní poznámky (anglicky): RELEASE_NOTES.md
