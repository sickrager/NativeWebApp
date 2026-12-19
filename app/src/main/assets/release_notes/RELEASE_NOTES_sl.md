
# NativeWebApp v1.16.1 (Slovenščina)

NativeWebApp je neodvisen odprtokodni projekt, objavljen pod GPL-3.0. Obstaja samo ena različica aplikacije; vnaprej izdelane datoteke APK so na voljo na strani izdaj GitHub.

## Opombe o izdaji v1.16.1

- Popravek: Lokalizirani dnevniki sprememb v aplikaciji so po v1.16.0 še vedno prikazovali prejšnjo različico; jezikovne datoteke se zdaj vzdržujejo v korenu repozitorija in jih združi CI, zato vsak jezik znova prikaže trenutni razdelek (fixes #321)
- Sprememba: Statična analiza kode z Detekt in Android Lint zdaj poteka v CI z zamrznjenimi osnovnimi vrednostmi (baseline); nove najdbe ustavijo gradnjo, obstoječe pa so zabeležene v datotekah baseline (refs #324)
- Sprememba: Odločitvena logika zaslona WebView je zdaj pokrita s hermetičnimi testi za sandbox in vsebnike, večprstne geste in vstavke oken (window insets); logika je bila brez spremembe delovanja prenesena v preskusljive pomočnike (refs #249)

Popolne opombe (angleško): RELEASE_NOTES.md
