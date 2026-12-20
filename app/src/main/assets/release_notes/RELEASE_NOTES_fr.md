
# NativeWebApp v1.16.6 (Français)

NativeWebApp est un projet open source indépendant, publié sous GPL-3.0. Il n’existe qu’une seule version de l’application ; les APK précompilées sont disponibles sur la page des versions GitHub.

## Notes de version v1.16.6

- Correction : la WebView reçoit désormais le flux tactile complet ; les identifiants de pointeur stables, la dominance de direction et la suppression du pincement empêchent les retours en arrière erronés et les actions de geste en double, tandis que la navigation horizontale à deux et trois doigts est conservée (refs #351)
- Changement : le rechargement vertical à deux doigts est remplacé par un glissement vers le bas à un doigt en haut de la page avec le paramètre de rechargement existant ; les boutons de zoom visibles sont masqués et l’indicateur d’actualisation se termine à la fin du chargement, en cas d’erreur de la frame principale et à 100 % (refs #351)

Notes complètes (anglais) : RELEASE_NOTES.md
