# NativeWebApp v1.15.3 (Hrvatski)

NativeWebApp je održavani fork programa Native Alpha (cylonid), objavljen pod GPL-3.0. Postoji samo jedna verzija aplikacije; unaprijed izgrađene APK datoteke dostupne su na GitHub stranici izdanja.

## Napomene o izdanju v1.15.3
- Promjena: aplikacija više ne zaključava orijentaciju zaslona u portretnom načinu; na telefonima, tabletima i preklopnim uređajima prati orijentaciju uređaja, a okretanje zaslona čuva sesiju web-aplikacije jer se promjene orijentacije obrađuju bez ponovnog pokretanja aktivnosti (resolves #263)
- Ispravak: preuzimanja s blob: URL-ova sada se dovršavaju; prije su tiho sljedeći jer sustavni DownloadManager ne može dohvatiti blob URL-ove interne za preglednik. Blob se čita unutar stranice putem JavaScripta i sprema u mapu Preuzimanja; datoteće veće od 64 MB odbijaju se, a kada je JavaScript onemogućen za web-aplikaciju prikazuje se napomena (resolves #265)
- Novo: raspored s dva okna na proširenim zaslonima (840dp i više, npr. tableti i preklopni uređaji u pejzažnom načinu): pločice ostaju lijevo, prijelaz prstom preko pločice udesno otvara njene postavke u desnom oknu, a dodir i dalje otvara web-aplikaciju; na manjim zaslonima aplikacija zadržava dosadašnji raspored s jednim oknom (resolves #260)

Potpune napomene (na engleskom): RELEASE_NOTES.md
