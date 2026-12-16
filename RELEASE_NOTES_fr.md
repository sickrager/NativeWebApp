# NativeWebApp v1.15.3 (Français)

NativeWebApp est un fork maintenu de Native Alpha (cylonid), publié sous GPL-3.0. Il n’existe qu’une seule version de l’application ; les APK précompilées sont disponibles sur la page des versions GitHub.

## Notes de version v1.15.3
- Changement : l'application ne verrouille plus l'orientation de l'écran en mode portrait ; sur téléphones, tablettes et pliables, elle suit l'orientation de l'appareil, et la rotation conserve la session de l'application web, car les changements d'orientation sont gérés sans redémarrer l'activité (resolves #263)
- Correction : les téléchargements d'URL blob: aboutissent désormais ; auparavant ils échouaient silencieusement car le DownloadManager du système ne peut pas récupérer les URL blob internes au navigateur. Le blob est lu dans la page via JavaScript et enregistré dans Téléchargements ; les fichiers de plus de 64 Mo sont rejetés et un message s'affiche lorsque JavaScript est désactivé pour l'application web (resolves #265)
- Nouveau : disposition à deux volets sur les écrans étendus (840dp ou plus, p. ex. tablettes et pliables en paysage) : les tuiles restent à gauche, balayer une tuile vers la droite ouvre ses paramètres dans le volet droit, la toucher ouvre toujours l'application web ; sur les écrans plus petits, l'application conserve sa disposition à un seul volet inchangée (resolves #260)

Notes complètes (anglais) : RELEASE_NOTES.md
