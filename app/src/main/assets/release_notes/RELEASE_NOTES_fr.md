# NativeWebApp v1.16.0 (Français)

NativeWebApp est un projet open source indépendant, publié sous GPL-3.0. Il n’existe qu’une seule version de l’application ; les APK précompilées sont disponibles sur la page des versions GitHub.

## Notes de version v1.16.0

- Nouveauté : sauvegarde complète chiffrée : toutes les applications web, y compris leurs réglages et leur ordre, ainsi que les réglages globaux peuvent être exportées dans un unique fichier protégé par mot de passe et importées sur le même ou un autre appareil ; la clé est dérivée avec Argon2id, le fichier est chiffré avec AES-256-GCM, les applications web importées sont toujours créées comme nouvelles entrées et conservent leur adresse d'origine (resolves #273)
- Nouveauté : rappels de sauvegarde : lorsque le dernier export de la sauvegarde complète date de plus de 30 jours, l'application affiche une invitation discrète à créer une nouvelle sauvegarde chiffrée ; le rappel peut être désactivé définitivement dans les réglages et les données ne quittent jamais l'appareil (resolves #262)

Notes complètes (anglais) : RELEASE_NOTES.md
