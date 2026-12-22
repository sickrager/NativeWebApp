
# NativeWebApp v1.17.0 (Français)

NativeWebApp est un projet open source indépendant, publié sous GPL-3.0. Il n’existe qu’une seule version de l’application ; les APK précompilées sont disponibles sur la page des versions GitHub.

## Notes de version v1.17.0

- Changement : les web apps utilisent désormais des profils WebView distincts via AndroidX Multi-Profile au lieu de la sandbox de processus précédente. Comme cette mise à jour démarre chaque web app avec un profil vierge, les cookies et les données des sites doivent être reconstruits une seule fois ; vous devrez peut-être vous reconnecter. Les réglages de vos web apps restent inchangés (refs #246)

Notes complètes (anglais) : RELEASE_NOTES.md
