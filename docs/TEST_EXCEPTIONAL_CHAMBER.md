# PokéLab 1.1.0-alpha.21 — validation expérimentale

Ce build contient la chambre et les trois fabrications, mais n'est pas certifié
pour un serveur de production. Les contrôles CI ne démarrent pas Minecraft.
Utiliser une copie jetable du monde et une sauvegarde séparée des configs.
Remplacer le seul JAR PokéLab sur le client et le serveur, sans cumuler RC20
et alpha. Ne jamais rétrograder un monde ayant enregistré les nouveaux blocs.

## Environnement
Java 21, Minecraft 1.21.1, NeoForge 21.1.249, Cobblemon 1.7.3.
Raid Dens NeoForge 0.11.7+1.21.1 exact, GeckoLib selon ses dépendances.
PokeContracts avec cristal_chromatique et noyau_perfection enregistrés.
La version de PokeContracts installée et la config de Raid Dens n'ont pas été
fournies ; le test en jeu doit confirmer leur comportement.

## Utilisation sans commandes
Les recettes sont autorisées par défaut, sous réserve de la compatibilité des mods,
des recherches, de l'énergie et des ingrédients. La configuration
pokelab-crystallization-server.toml est générée automatiquement ; aucun réglage
manuel nécessaire. L'ancien fichier pokelab-exceptional-server.toml de l'alpha.1
n'est plus utilisé. Les administrateurs peuvent désactiver les recettes ou la
sortie de raid dans le nouveau fichier s'ils le souhaitent.
Raid Dens conserve sa configuration native ; le renouvellement doit être vérifié
sur le monde de test.

## Recherche et construction
La recette d'établi est dans le Wiki ; production exige Cristallisation
exceptionnelle (16000 XP, 2500 PR, Chromatologie + Biochimie + Ingénierie).
Débloquer la technologie dans le journal scientifique et fabriquer la chambre à l'établi.
Volume libre 3x3x3 dans un seul chunk (F3+G), façade accessible.
Tester les quatre orientations et les obstructions.
Raccorder un câble ou une batterie sur n'importe quelle face extérieure de la chambre.
L'entrée FE est ouverte dès la pose ; le bouton Entrée FE permet au propriétaire
ou à un administrateur de l'activer ou la couper, y compris sur une ancienne chambre.
La production nécessite 60 FE/t, réserve 5 000 000 FE, entrée 1000 FE/t maximum.

## Fabrications et coût provisoire
Cristal : 2 Master Balls, 4 blocs netherite, 4 étoiles du Nether, 16 blocs
émeraude, 64 fragments non chargés, 6 réactifs chromatiques.
Noyau : mêmes ressources, 4 réactifs génétiques au lieu du réactif chromatique.
Pierre : 1 cristal SAPHXR, 1 noyau SAPHXR, 8 fragments non chargés,
4 blocs améthyste, 2 blocs diamant.
Chaque recette : 144000 ticks, 8 640 000 FE. Chaîne complète : 432000 ticks,
25 920 000 FE et 136 fragments non chargés (hors coût de la machine).
Les piles altérées et fragments chargés sont protégés. Pas de tri global ;
Maj-clic fusionne d'abord les piles compatibles, puis cases libres sur deux pages.

## Critères d'acceptation
- Tester le placement/démontage en survie, l'inventaire et les droits à deux joueurs.
- Tester le refus de lancement sans recherche, FE, ingrédients ou avec config false.
- Lancer par double confirmation, retirer l'alimentation, épuiser la réserve, vérifier
  pause sans perte de progression, reconnecter l'alimentation et reprendre.
- Redémarrer pendant un cycle, vérifier inventaire, réserve et progression.
- Confirmer annulation sans perte des ingrédients, sans remboursement FE.
- Finir chacune des trois recettes ; vérifier un seul objet, quantités exactes,
  protection des fragments chargés et sortie occupée empêchant un nouveau départ.
- Poser le cristal natif en survie ; tester boss, difficulté, victoire/défaite,
  coopération, renouvellement selon configuration et redémarrage entre raids.
- Tester aussi les machines RC20 existantes et les profils scientifiques.
- Vérifier les logs serveur/client, les FPS et les TPS.

Aucune commande de triche n'est nécessaire. Le temps de fabrication reste basé
sur les ticks pendant lesquels la chambre est chargée et alimentée.

Aucun test en jeu n'est marqué réussi avant observation. Les mods tiers ne sont
pas embarqués dans le JAR. Le fonctionnement permanent du raid et l'équilibrage
restent à valider. En cas d'échec, conserver logs et sauvegarde ; ne pas remplacer
le monde principal par la copie.

## Alpha.3 — lisibilité et finitions

Police Minecraft native uniforme. Texture métallique partagée redessinée en panneaux lisses, sans vis ni griffures intégrées, avec grilles conservées. Les 54 variantes utilisant cette texture bénéficient de la correction. Les UV de la chambre sont proportionnels aux faces, sauf marquages et consoles. Aucune géométrie ni recette modifiée. Vérifier visuellement les machines avec le pack de ressources et les shaders utilisés en jeu.

## Alpha.4 — entrées FE et radar

Toutes les faces des 16 blocs consommateurs exposent la réserve du contrôleur, y compris les cellules secondaires. Débit partagé par machine et tick, déduplication des contrôleurs dans le routage et la télémétrie. La batterie conserve sa sortie orientée et ses cinq entrées ; aucun changement aux générateurs. Les câbles internes restent passifs ; utiliser un câble FE tiers ou une batterie pour une source externe. Radar : grille statique moins dense, aucun balayage ou pulse clignotant. Test en jeu nécessaire, notamment après reconnexion des câbles tiers.

## Alpha.5 — générateur thermique

Clic droit sur toute cellule du générateur : menu de 4 piles de charbon/charbon de bois, combustion automatique, pause manuelle, réserve 100000 FE (ancienne énergie et combustion préservées), 40 FE/t produits, 80 FE/t sortie max. Arrêt de combustion si réserve pleine, sortie toujours disponible. Temps estimé à 20 TPS hors pauses. Inventaire sauvegardé et rendu à la casse. Aucun nouveau combustible ni automation d'items ajoutés. Vérifier en jeu la pose, le menu, les transferts, la pause, le redémarrage et la casse d'une cellule secondaire.

## Alpha.6 — radar, combustibles et entrées d'objets

Radar : secteur cardinal serveur (8 directions, sur place) et zoom local, aucune coordonnée exacte. Générateur : charbon, charbon de bois, bloc de charbon (8000 ticks), seau de lave (20000 ticks), sortie seau vide et réservoir de lave 8000 mB sauvegardé. Entrée standard NeoForge IFluidHandler sur toutes les cellules du générateur. Entrées IItemHandler pour les machines de traitement, incubation, cryostockage, analyse, fossiles et chambre exceptionnelle. Les machines sécurisées gardent leurs permissions et faces configurées ; les nouvelles entrées d'oeufs et échantillons sont en insertion seule, et les analyses sont bloquées pendant et après un résultat jusqu'à retrait manuel. Chambre : ingrédients qualifiés uniquement, pas d'insertion pendant cycle ni extraction automatique. Test Minecraft avec Create et entonnoirs requis.

## Alpha.7 — essaims groupés

Première vague visée : 10 communs, 8 météo, 4 exceptionnels. Rayon 16 blocs, 12 essais de position par apparition, nouvelle tentative de première vague après 5 s si incomplète. Renforts communs/météo jusqu'à 4 toutes les 30 s, exceptionnels 2. Plafonds observés 12/10/4 et budgets totaux inchangés 24/18/8. Tags distincts par événement, observation en zone chargée à 48 blocs, particule verte discrète toutes les 2 s près des joueurs, compteur radar (-1 si non observé). Les anciens Pokémon non identifiés individuellement ne sont pas inclus. Aucun chunk forcé ni suppression de Pokémon ; les résultats dépendent du terrain et des despawns natifs. Pas de commandes requises.

## Alpha.8 — radar animé

Balayage de 6 secondes par rotation, texture RGBA filtrée, transparence plafonnée à 100/255, signaux fixes dessinés par-dessus. Animation uniquement en fonctionnement (même sans essaim). Validation visuelle Minecraft encore nécessaire.

## Alpha.9 — bonus des essaims

Bonus IV par apparition : commun 5 % (4 IV à 31 minimum), météo 8 % (4), exceptionnel 10 % (5). Propriétés natives Cobblemon 1.7 : min_perfect_ivs, hiddenability=true (tirage indépendant 5 %, si talent disponible), scale_modifier 1.25/0.80 (tirage indépendant 5 %, grand/petit équiprobable). Tirage shiny additionnel conditionnel uniquement si non shiny : 1/(shinyRate-1), plafonné à 1 ; double le taux natif non modifié, ne réduit jamais un shiny déjà créé. Aucune modification du taux global ni d'Astral. Aucun nouveau marqueur visuel du bonus IV. Les addons qui modifient le taux ou la génération peuvent affecter le résultat final. Tests en jeu : capture, sauvegarde, IV réels, talents, taille, compatibilité Astral.

## Alpha.10 — PokéLab OS et tablette

Bureau : mêmes 12 applications, mêmes permissions et favoris, quatre thèmes conservés. Cartes avec ombre discrète, icônes de 21 px, contours atténués, compteurs séparés, dégradés et jauge de progression. Tablette : modèle aminci, texture d'écran 128×112 dédiée avec aperçu statique des 12 tuiles, orientation inventaire et main revue. L'aperçu n'est pas une projection en direct des statistiques personnelles. Aucun bloc tablette supplémentaire ni changement de recette. Rendu à vérifier dans Minecraft à plusieurs échelles d'interface.

## Alpha.11 — nouveau bureau

Disposition 4×3, grandes icônes centrées, libellés complets ajustés à la largeur, tableau de bord niveau/XP/PR/technologies séparé, compteurs de collections en pied. Navigation, favoris, quatre thèmes et dimensions conservés. Aucun changement de progression ni de permissions. Vérifier en jeu la lisibilité et l'échelle.

Radar MK3 : géométrie complète refaite en 32³ unités de modèle, socle continu, métal dédié, antenne à gradins, panneaux 2.25:1 et texture de radar animée dédiée (12 images, 6 secondes). Les 8 cellules conservent leurs identifiants, leurs coordonnées et leurs états. Pas de changement d'énergie ou de recherche. Vérifier les quatre orientations et le rendu avec shaders en jeu.

## Alpha.12 — finition de la tablette

Miniature du bureau 4×3, quatre indicateurs, barre de collections et raccourci Wiki ; texture carrée 128×128 avec zone visible 128×108 et UV adaptées. Libellé PR raccourci. Aucun changement de gameplay. Prévisualisation statique, rendu en jeu non vérifié.

## Alpha.13 — œufs AllTheMons

Adaptateur natif `allthemons:pokemon_egg`, `egg_time` entier en ticks et `species` ResourceLocation, confirmé par les tables de loot publiques AllTheMons et l'intégration MoreCobblemonTweaks 1.21.1. Le timer est réduit sans modifier les autres composants ; l'éclosion reste native (retirer et poser l'œuf mûr selon le fonctionnement AllTheMons). Validation d'insertion par format, un œuf par case, y compris via entonnoir. Scanner embryonnaire : lecture espèce/nature/IV présents uniquement, aucun résultat shiny prédit, aucun talent inventé. Filtre de tooltip cosmétique, pas de chiffrement des composants ATM. Le JAR exact du coremod installé n'a pas été fourni ni inspecté ; essai en jeu nécessaire pour confirmer le décompte et l'éclosion à zéro. Aucun changement de recette ou de vitesse.

## Alpha.14 — suivi individuel des œufs

Compteurs 32 bits par œuf via DataSlot (actualisation serveur à chaque étape de 10 ticks), copie de la pile avant mutation du timer natif, masque de traitement par œuf. Menu 320×226, boutons chrono sous les œufs (sélection sans extraction), panneau individuel avec état, estimation à 20 TPS avec FE continus et catalyseurs présents, temps naturel HH:MM:SS. Pas d'extrapolation côté client, pas de modification des vitesses ni du format de sauvegarde. Tester les trois tiers, plusieurs œufs de durées différentes, coupure FE, catalyseur, shift-clic et reconnexion. L'estimation est conditionnelle ; les ralentissements et la contention peuvent l'allonger.

## Alpha.15 — suivi scanner et cryostockage

Scanner : temps restant du cycle commun de 100 ticks, sélection et navigation entre œufs présents, compteur naturel synchronisé par deux mots de 16 bits, conservation du contrôle d'accès aux rapports génétiques. Cryostockage : panneau de suivi individuel, survol et boutons précédent/suivant, compteur synchronisé pour chaque emplacement, état prêt ou conservation. Aucun changement de durée ni de données génétiques ; conservation passive inchangée. Tests en jeu requis pour le rendu, la navigation et la reprise après coupure de courant.

## Alpha.16 — refonte visuelle, phase 1

Référence artistique validée : terminal métallique anthracite, chanfreins, liserés cyan et ambre, panneaux en retrait, accents des disciplines et états lisibles. Tous les 17 écrans utilisent le châssis commun LabUi ; boutons, jauges et emplacements communs sont restylés. Bureau PokéLab : rail navigable, 12 applications en 3×4, profil niveau/XP/PR, collections et favoris à droite, progression et raccourcis en bas. Les quatre thèmes et les contrôles d'accès restent inchangés. Le panneau machine à distance de la maquette n'est pas implémenté : les collections affichent des données réelles. La miniature de tablette reste celle de l'ancienne disposition pour cette première phase. Police native, dimensions actuelles et logique serveur préservées. Refonte spécifique des dispositions par machine et validation du rendu en jeu à poursuivre.

## Alpha.17 — UI Rework, phase 2 : laboratoire embryonnaire

Incubateurs MK-I/II/III : châssis 340×252, chambres individuelles et témoins de fonctionnement, compteurs synchronisés mis en valeur, aperçu de l'œuf, panneau catalyseur et inventaire repositionné. Scanner : 18 emplacements sur 2 rangées, progression et FE séparés, fiche génétique verte, contrôles et rendu des IV conservés. Cryoconservateur : châssis 320×210, état et aperçu agrandi, compteur de conservation, jauge de remplissage et navigation. Composants communs section, indicator, metric et itemPreview. Aucun changement de recettes, vitesses, logique d'analyse, autorisations ou format de sauvegarde. Validation du rendu Minecraft et des clics nécessaire.

## Alpha.18 — UI Rework, phase 3 : détection et énergie

Correction du test UiStyleTest : deux nouvelles palettes ajoutées en alpha.17, contrôle explicite de leurs couleurs. Radar : écran élargi, graduation circulaire, bandeaux et état du signal, séparation réseau/énergie, conservation du balayage et des fonctions. Générateur : châssis 340×252, combustibles espacés, retour du seau, réserve FE, deux compteurs, jauge de lave et bouton de commande. Contrôleur : réserve, panneaux production/consommation et rangées machines uniformisés. Aucune modification du fonctionnement serveur, des valeurs énergétiques ni des autorisations. Rendu et contrôles à vérifier en jeu.

## Alpha.19 — UI Rework, phase 4 : recherche, génétique et production

Uniformisation des écrans secondaires du journal (recherche, missions, observations, dossiers, collections, planification et wiki) : châssis, cartes, états et jauges. Optimiseur génétique 340×252, six sélecteurs d'équipe, six statistiques et historique réorganisés, confirmation sécurisée conservée. Purificateur, extracteur et cristalliseur 340×252 : slots d'entrée élargis et repositionnés, résultat isolé, panneau de recettes et commandes d'automatisation préservés. Synthétiseur et guide de recettes harmonisés. Correction du contrôle de la ligne des échantillons, désormais traduite. Aucun changement de coûts, recettes, temps de fabrication, permissions ni données sauvegardées. Validation du rendu en jeu nécessaire.

## Alpha.20 — UI Rework, phase 5 : paléontologie et finition

Station fossile et nettoyeur : fenêtres 340×252, nouveaux compartiments, jauges, rapport de l'analyse et configuration des faces. Spectromètre : 340×252, deux chambres de comparaison agrandies et sélecteurs d'équipe harmonisés. Chambre exceptionnelle : tableau des ingrédients et panneau énergétique renforcés, barre de progression réelle ; slots, pages, confirmation et autorisations conservés. Miniature statique de la tablette adaptée à la navigation latérale et aux douze applications du nouveau terminal. Aucun changement de gameplay. La validation visuelle dans Minecraft, notamment à différentes échelles GUI, reste indispensable.

## Alpha.21 — Typographie et JEI

Police Barlow Medium TrueType (SIL OFL, source Google Fonts épinglée, empreinte Git vérifiée, licence incluse). Police appliquée localement aux titres, panneaux, textes, boutons et valeurs des 17 écrans ; libellés complets ajustés à la largeur. Les infobulles natives Minecraft/JEI et les autres mods conservent leur police. Plugin JEI facultatif : sept recettes de production partagées avec le guide, nettoyeur de sédiments et probabilités issues des règles, trois recettes exceptionnelles si leurs objets existent, informations des ressources non fabricables. Clic gauche sur les ressources des guides, wiki et lignes d'ingrédients exceptionnels ouvre JEI lorsqu'il est disponible. Pas de transfert automatique ni de contournement des recherches. Validation Minecraft/JEI nécessaire, notamment chargement de la police, rendu des accents, recettes en serveur et démarrage sans JEI.
