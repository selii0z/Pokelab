# Scanner embryonnaire V2 — conception
Décision utilisateur : remplacer l'objet d'analyse portable par une véritable machine permettant de déposer plusieurs œufs, lancer une analyse par bouton, attendre un cycle animé, puis sélectionner un œuf et consulter ses statistiques à droite. Désactiver l'affichage gratuit des statistiques dans l'inventaire. Les autres machines à œufs restent à revoir.

## Proposition d'interface (paramètres provisoires)
- 18 emplacements à gauche (une unité par case), inventaire du joueur en dessous, panneau de détail à droite.
- Bouton Analyser ; cycle de 5 secondes par lot à 20 TPS, lumière et balayage de la chambre. Proposition initiale : 20 FE/t pendant le cycle, soit 400 FE/s et 2 000 FE sur 5 s. Valeurs à équilibrer.
- Au départ, informations génétiques masquées. Après réussite, clic sur un œuf pour afficher son rapport individuel : modèle du Pokémon si réalisable, espèce, forme, sexe, nature, talent (caché ou non), shiny, six IV /31, total /186, pourcentage, nombre d'IV parfaits, temps d'éclosion, capacités héritées si disponibles. Un champ indisponible reste inconnu, jamais inventé ou obtenu par un nouveau tirage.
- Couleurs des IV, indicateur d'œuf analysé et sélection visuelle. Pas de modification génétique par cette machine.
- Recherche EMBRYO_SCAN requise ; pas de gain répétable de PR. Les autres paramètres d'équilibrage restent ouverts.

## Confidentialité et intégration
- Cible inchangée : Minecraft 1.21.1, NeoForge 21.1.249, Cobblemon 1.7.3. Vérifier la version exacte de Cobbreeding en service (2.2.2 envisagée).
- Config Cobbreeding : conserver/activer eggEncryptionEnabled=true sur le serveur après sauvegarde. Ne jamais effacer les clés de chiffrement. Vérifier la migration des anciens œufs non chiffrés ; ne pas supposer qu'un redémarrage suffit.
- Si MoreCobblemonTweaks est installé, désactiver son affichage enrichi des œufs et les indicateurs shiny/IV. La désactivation client seule ne constitue pas un contrôle d'accès.
- Utiliser l'API ou l'intégration serveur de la version cible pour lire les données d'origine en lecture seule. Pas de clé envoyée au client, pas de déchiffrement global de l'objet, pas de Pokémon généré pour simuler des valeurs manquantes. La machine doit échouer proprement si format inconnu. Vérifier le contrat réel de l'API avant de coder.
- Résultats accessibles uniquement dans le menu autorisé et pour les œufs effectivement présents et analysés. Liaison du rapport à l'état exact des données embryonnaires (hors compteur d'éclosion si approprié). À l'insertion/remplacement, invalider le résultat de la case ; ne jamais réutiliser les données de l'ancien œuf. Pendant le cycle, bloquer les mouvements des cases et les extractions automatisées, ou invalider immédiatement le lot en cas de changement. Contrôles serveur, portée de menu et technologie requise. Sauvegarder la progression si possible sans exposer de données privées dans les composants synchronisés. Pas de promesse de protection contre la mémorisation de rapports déjà révélés.
- Conservation de tous les composants de l'œuf, vérification de l'éclosion originale, redémarrage, interruption de courant, destruction, deux joueurs, échanges d'œufs, et tests de contournement par mod client.

## État
Conception uniquement, aucune implémentation ou modification de configuration serveur dans ce commit. Garder les machines existantes en pause et leurs identifiants de sauvegarde jusqu'à la migration.

## Références publiques
- https://gitlab.com/ludichat/Cobbreeding — option eggEncryptionEnabled.
- https://modrinth.com/mod/cobbreeding/version/2.2.2 — version Cobblemon 1.7.
- https://github.com/JustAHuman-xD/MoreCobblemonTweaks/blob/1.21.1/README.md — infobulles enrichies.
- https://github.com/RapidMesck/cobblemon_incubator — référence d'interface et lecture de données d'œufs. Ne pas présumer que l'API de la branche actuelle est compatible.


## Prototype Build 13
Machine, cycle, menu et adaptateur optionnel ajoutés. Rapports volatils, invalidation de tout le lot si changement d'œuf. Modèles provisoires. Les informations non prises en charge (aperçu 3D, talent caché, capacités héritées) restent à développer. Aucune modification du serveur ni validation en jeu. La lecture a été vérifiée sur les signatures du JAR 2.4.1 fourni, pas sur le JAR cible 2.2.2.

## Build 14
Prototype enrichi : aperçu de présentation via PokemonItem, quatre capacités enregistrées (origine héritée non certifiée), nombre d'IV parfaits, conservation des rapports des autres cases après retrait d'un œuf. Vérification de l'API optionnelle de Cobbreeding 2.2.2 par compilation. Toujours à tester en jeu.

## Build 15
Persistance du cycle et du masque de rapports, reconstruction côté serveur sans stocker les champs déchiffrés, talent caché diagnostiqué si non ambigu, quatre phases de balayage sur le modèle de bloc et état de pause FE dans le menu. Build 14 compilé ; Build 15 à confirmer. Test en jeu et réglage des infobulles toujours nécessaires.

## Build 16
Filtre d'infobulle et audit administrateur ajoutés. Le chiffrement natif reste indispensable ; voir EGG_PRIVACY.md pour le déploiement et les limites. Aucun changement automatique de configuration ou migration d'œufs.
