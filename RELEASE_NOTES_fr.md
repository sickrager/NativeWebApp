# NativeWebApp v1.15.2 (Français)

NativeWebApp est un fork maintenu de Native Alpha (cylonid), publié sous GPL-3.0. Il n’existe qu’une seule version de l’application ; les APK précompilées sont disponibles sur la page des versions GitHub.

## Notes de version v1.15.2
- Nouveau : lorsque le contenu principal d’une page ne peut pas être chargé (par exemple hors ligne), l’application affiche une page d’erreur localisée avec un bouton « Réessayer » au lieu d’une page vide ; les erreurs des sous-ressources sont ignorées (resolves #264)
- Nouveau : les favicons sont mis en cache pendant sept jours ; l’icône en cache s’affiche instantanément, une actualisation échouée conserve la précédente et la désactivation d’une web app efface son cache (resolves #250)
- Nouveau : la session d’une web app est restaurée lorsqu’Android a terminé le processus en arrière-plan ; la page reprend là où elle s’était arrêtée, un démarrage à froid ouvre toujours l’adresse de base (resolves #247)
- Modification : TalkBack : le bouton d’ajout, la navigation retour et les tuiles des web apps annoncent des libellés localisés, la tuile prononce le nom de la web app et les boutons de recherche dans la page respectent le minimum de 48dp (resolves #251)
- Modification : durcissement de la CI : une publication exige un tag libre, une section de journal des modifications remplie et une issue de publication ouverte ; chaque exécution vérifie la parité des clés, des espaces réservés et des CDATA des fichiers de traduction (resolves #283)

Notes complètes (anglais) : RELEASE_NOTES.md
