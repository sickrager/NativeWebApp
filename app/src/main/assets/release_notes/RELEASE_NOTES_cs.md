
# NativeWebApp v1.16.1 (Čeština)

NativeWebApp je nezávislý open-source projekt, publikovaný pod GPL-3.0. Existuje pouze jedna verze aplikace; předpřipravené APK jsou k dispozici na stránce vydání GitHub.

## Poznámky k vydání v1.16.1

- Oprava: Lokalizované changelogy přímo v aplikaci po v1.16.0 stále zobrazovaly předchozí verzi; jazykové soubory se nyní spravují v kořeni repozitáře a sestavuje je CI, takže každý jazyk opět zobrazuje aktuální sekci (fixes #321)
- Změna: Statická analýza kódu pomocí Detekt a Android Lint nyní běží v CI se zmrazenými baselines; nové nálezy sestavení ukončí, stávající nálezy jsou evidovány v baseline souborech (refs #324)
- Změna: Rozhodovací logika obrazovky WebView je nyní pokryta hermetickými testy pro sandbox a kontejnery, vícedotyková gesta a výřezy okna (window insets); logika byla bez změny chování přesunuta do testovatelných pomocníků (refs #249)

Kompletní poznámky (anglicky): RELEASE_NOTES.md
