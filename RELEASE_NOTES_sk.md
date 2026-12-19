
# NativeWebApp v1.16.1 (Slovenčina)

NativeWebApp je nezávislý open-source projekt, publikovaný pod GPL-3.0. Existuje iba jedna verzia aplikácie; hotové APK sú k dispozícii na stránke vydaní GitHub.

## Poznámky k vydaniu v1.16.1

- Oprava: Lokalizované changelogy priamo v aplikácii po v1.16.0 stále zobrazovali predchádzajúcu verziu; jazykové súbory sa teraz spravujú v koreni repozitára a balí ich CI, takže každý jazyk opäť zobrazuje aktuálnu sekciu (fixes #321)
- Zmena: Statická analýza kódu pomocou Detekt a Android Lint teraz beží v CI so zmrazenými baseline; nové nálezy zlyhajú build a existujúce sú evidované v baseline súboroch (refs #324)
- Zmena: Rozhodovacia logika obrazovky WebView je teraz pokrytá hermetickými testami pre sandbox a kontajnery, viachodové gestá a výrezy okna (window insets); logika bola bez zmeny správania presunutá do testovateľných pomocníkov (refs #249)

Kompletné poznámky (anglicky): RELEASE_NOTES.md
