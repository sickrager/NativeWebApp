
# NativeWebApp v1.16.1 (Français)

NativeWebApp est un projet open source indépendant, publié sous GPL-3.0. Il n’existe qu’une seule version de l’application ; les APK précompilées sont disponibles sur la page des versions GitHub.

## Notes de version v1.16.1

- Correction : les changelogs localisés dans l’application affichaient encore la version précédente après v1.16.0 ; les fichiers de langue sont désormais maintenus à la racine du dépôt et regroupés par la CI, si bien que chaque langue affiche à nouveau la section actuelle (fixes #321)
- Changement : l’analyse statique du code avec Detekt et Android Lint s’exécute désormais dans la CI avec des bases de référence figées ; les nouveaux constats font échouer la compilation et les constats existants sont suivis dans les fichiers de base (refs #324)
- Changement : la logique de décision de l’écran WebView est désormais couverte par des tests hermétiques pour le sandbox et les conteneurs, les gestes multipoints et les insets de fenêtre ; la logique a été extraite vers des helpers testables sans changement de comportement (refs #249)

Notes complètes (anglais) : RELEASE_NOTES.md
