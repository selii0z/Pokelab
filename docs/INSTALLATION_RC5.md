# PokéLab 1.0 RC5 — installation et premiers essais

Version candidate : 1.0.0-rc.5 (Build 70). Ce n'est pas une version stable. Le JAR n'est proposé qu'après réussite du workflow de compilation et des vérifications statiques. Les essais Minecraft restent à réaliser.

## Environnement de référence

| Composant | Version cible |
|---|---|
| Minecraft Java Edition | 1.21.1 |
| Java | 21 |
| NeoForge | 21.1.249 |
| Cobblemon pour NeoForge | 1.7.3 |
| PokéLab | 1.0.0-rc.5 |
| Cobbreeding NeoForge (optionnel, pour les oeufs) | 2.2.2 |

Cobblemon et les dépendances exigées par celui-ci doivent être installés séparément. Cobbreeding est compilé comme dépendance optionnelle, pas inclus dans le JAR, et ses fonctions doivent être testées séparément. N'installez pas simultanément deux versions de PokéLab. Les autres mods ne sont pas inclus ; leur compatibilité n'est pas certifiée.

## Installation sur un profil de test

1. Créer une instance dédiée aux versions ci-dessus, sans remplacer le profil principal.
2. Sur GitHub (dépôt privé selii0z/Pokelab), ouvrir Actions, le workflow du commit RC5 réussi, puis Artifacts > pokelab-1.0-rc5.
3. Extraire le ZIP. Dans le dossier mods, copier uniquement pokelab-1.0.0-rc.5.jar et les JAR requis des dépendances. Les fichiers texte ne sont pas des mods.
4. Si souhaité, vérifier le SHA-256 du JAR contre SHA256SUMS.txt. Linux/macOS : sha256sum (ou shasum -a 256 sur macOS) ; Windows PowerShell : Get-FileHash .\pokelab-1.0.0-rc.5.jar -Algorithm SHA256. La somme assure l'intégrité de la copie, pas l'absence de bugs.
5. Lancer le jeu, vérifier PokéLab dans la liste des mods, créer un monde neuf jetable. Vérifier les logs en cas d'erreur.
6. Pour un serveur dédié de test, installer les mêmes versions des mods des deux côtés et démarrer sous Java 21. Ne pas utiliser un monde de production, en particulier pour la génétique.
7. Avant toute migration d'un ancien monde, arrêter le serveur et copier le monde entier et ses données/configurations, y compris les données Pokemon et les sauvegardes PokéLab. Tester la migration sur une copie. Ne pas rétrograder le monde modifié sans restauration de sauvegarde.

## Parcours rapide (survie)

- Fabriquer un circuit scientifique, puis un scanner de terrain et une tablette scientifique.
- Scanner une première espèce vivante à moins de 5 blocs : +25 XP / PR. Répéter sur la même espèce : aucun gain de découverte supplémentaire.
- Ouvrir la tablette, acheter les recherches au fur et à mesure. Utiliser les missions permanentes et récurrentes.
- Poser générateur thermique et synthétiseur côte à côte. Clic droit avec charbon sur le générateur. Insérer fiole, poudre de blaze et redstone dans les entrées du synthétiseur. Attendre 200 ticks alimentés (10 s à 20 TPS), vérifier un catalyseur et une consommation de 4 000 FE.
- Étendre avec des câbles et une batterie, face avant de la batterie vers le réseau consommateur. Ouvrir le contrôleur après la recherche Ingénierie.
- Suivre ensuite le protocole VALIDATION_1_0.md. Les recherches, matériaux et machines rares peuvent être essayés en créatif sur un second monde de test ; cela ne valide pas leur accessibilité en survie.

## Conditions pour déclarer la 1.0 stable

Démarrage client et serveur dédié réussi, progression survie, conservation des objets et de l'énergie, recettes, sessions multijoueurs, limites génétiques, reprise des cycles après redémarrage, compatibilité cible des oeufs et régressions critiques validées. Documenter séparément les mods tiers testés et les mesures de performance. Compilation et tests Java/Python seuls ne suffisent pas.

## Signaler un problème

Version précise du JAR, versions des mods, client/serveur, étapes de reproduction, résultat attendu/réel, capture éventuelle, extrait de latest.log ou crash-report (retirer données sensibles). Indiquer si le problème se produit sur un monde neuf ou migré. Conserver une copie du monde avant d'essayer un correctif.
