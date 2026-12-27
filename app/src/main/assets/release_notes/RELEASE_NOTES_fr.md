
# NativeWebApp v1.17.8 (Français)

NativeWebApp est un projet open source indépendant, publié sous GPL-3.0. Il n’existe qu’une seule version de l’application ; les APK précompilées sont disponibles sur la page des versions GitHub.

## Notes de version v1.17.8

- Correction : lorsque le test natif de cible renvoie UNKNOWN_TYPE, un mécanisme DOM alternatif limité est ajouté pour l’appui long sur une image ; seuls l’élément visuellement atteint et ses images descendantes dotées d’un rectangle visible contenant le point de contact sont pris en compte, et seules les URL HTTP(S) sont acceptées ; la détection native des images ainsi que les téléchargements PDF et blob: existants restent inchangés, et l’effet réel doit encore être confirmé sur l’appareil (refs #389)

Notes complètes (anglais) : RELEASE_NOTES.md
