# PokéLab 0.3.1-alpha — radar MK-I
Mod NeoForge indépendant de PokéWorld et PokéSafari. Minecraft 1.21.1, Java 21, NeoForge 21.1.249, Cobblemon 1.7.3. Aucun changement de dépendance cible.
## État
- Build 1 et 2 : compilation CI réussie. Build 3 : 27 vérifications Java réussies, échec de compileJava dû à la signature de ChestMenu.oneRow.
- Build 4 : remplace cet appel par un menu enregistré et un écran client dédiés. Compilation CI réussie, tests en jeu à confirmer.
- Système de recherche, scanner, tablette, établi, terminal, circuit et fiole : implémentés. Le scanner rapporte 25 PR/XP par espèce nouvelle et par joueur.
- Synthétiseur : inventaire 9 cases et progression sauvegardés. Les trois entrées acceptent respectivement fiole, poudre de blaze et redstone. Les cinq cases du bas sont du stockage libre ; la sortie ne permet pas l'insertion. Maj-clic dirige les ingrédients vers leur entrée et le surplus vers le stockage. La barre de progression est synchronisée par DataSlot. Au bout de 200 ticks avec ingrédients valides et place disponible, la machine consomme les trois ingrédients et produit un catalyseur. Pas encore d'incubateur.
- Textures vanilla provisoires, modèles JSON originaux. Pas de code ou ressources tiers redistribués.
## Compiler
Java 21 et Gradle 8.12.1 : `gradle build`. GitHub Actions publie un artefact si compilation réussie. `bash test-core.sh` exécute les vérifications Java pures. Pas de validation Minecraft à ce stade.
## Commandes
- `/pokelab profile`
- `/pokelab research`
- `/pokelab unlock field_scanner`
- `/pokelab test_award <joueur> <points>` (OP niveau 2, prototype)
## Checklist de validation en jeu (à exécuter)
1. Démarrer client et serveur dédié avec les versions cibles.
2. Fabriquer et poser le synthétiseur, ouvrir son écran.
3. Vérifier refus des mauvais ingrédients et insertion interdite dans la sortie, y compris Maj-clic et entonnoir.
4. Vérifier qu'une sortie pleine ou un ingrédient absent n'entraîne aucune consommation ; produire un catalyseur avec les bons ingrédients.
5. Fermer/réouvrir le menu, sauvegarder/redémarrer le monde et vérifier inventaire et progression. Tester deux joueurs sur le même bloc.
6. Casser le bloc : restituer les objets une fois, invalider le menu.
## Suite
Énergie FE, interface de recherche, intégration des œufs et incubation, essaims et radar. Les modifications génétiques doivent demander des ressources de terrain très rares (DESIGN.md). Aucune de ces mécaniques n'est encore jouable.
## Build 5 — Énergie FE
- Générateur thermique : fabriquer, placer à côté du synthétiseur, clic droit avec un charbon ou charbon de bois en main principale. Un combustible donne 800 ticks à 40 FE/t (32 000 FE au total), réservoir 20 000 FE, transfert automatique vers voisins chargés à 80 FE/t au total. Production suspendue si réservoir plein ; pas de consommation supplémentaire pendant la pause. Clic droit main vide : état. Énergie et combustible sauvegardés ; destruction du bloc les perd.
- Synthétiseur : 20 FE/t, 200 ticks soit 4 000 FE/catalyseur. Pause sur manque d'énergie, remise à zéro sur recette invalide ; stockage 20 000 FE ; affichage FE synchronisé. Les anciens blocs démarrent avec 0 FE.
- Capacités FE NeoForge exposées (générateur extraction, synthétiseur réception). Compatibilité avec les autres mods énergétiques à tester. Pas encore de câbles ou batteries séparées. Pas de modification de version cible.
- Test en jeu : produire un catalyseur, vider le générateur, reprendre après recharge, vérifier persistance, tester un consommateur FE externe. Les tests Java purs ne valident pas ces interactions.

## Build 6 — Batteries et câbles
Build 5 : compilation GitHub Actions réussie. Build 6 : compilation CI réussie, tests en jeu à confirmer.
- Batterie : 100 000 FE, entrée sur cinq faces, sortie sur la face avant (vers le joueur lors de la pose). Le panneau doré marque la sortie ; clic droit main vide affiche le stock et la direction. Les FE sont sauvegardés et perdus si le bloc est cassé. Limite de transfert par appel FE : 160 ; sortie automatique totale 160 FE/t.
- Câble de cuivre : recette de 8 câbles, connexions 3D dans six directions, pas de stockage ni de block entity. Les connexions visuelles indiquent les blocs avec block entity, pas la présence effective d'un port FE.
- Générateur et batterie parcourent au maximum 128 câbles chargés par source et par tick ; aucune création ni chargement forcé de chunks. Le réseau est recalculé pendant le transfert, pas de cache de topologie à ce stade. Pas de limite globale par câble ; le débit est limité par source. Les machines sont prioritaires, le surplus du générateur peut charger les batteries. Les batteries ne rechargent pas d'autres batteries PokéLab automatiquement ; les cycles de câbles ne multiplient pas l'énergie.
- Interopérabilité : les sources PokéLab peuvent envoyer vers les block entities FE tierces ; les câbles n'exposent pas encore de capacité FE d'entrée pour les générateurs externes. Brancher un générateur tiers directement à une entrée de batterie ou au synthétiseur. Aucun test avec Mekanism effectué.
- Pour charger puis distribuer : poser la batterie avec une entrée côté générateur/câbles, et la face dorée côté réseau des machines. Les réseaux d'entrée et de sortie peuvent être séparés.
- Tests à effectuer : liaison directe, réseau en T, boucle, batterie vide/pleine, redémarrage, rupture de câble, limite de 128, déchargement de chunk, deux sources, intégration FE tierce et charge serveur. Aucun test Minecraft exécuté.

## Build 7 — Incubateur MK-I
- Un emplacement pour un œuf individuel Cobbreeding, un emplacement catalyseur, interface FR/EN, modèles originaux vide/occupé et actif/inactif. Recette vanilla. Pas de dépendance obligatoire supplémentaire ; sans composants Cobbreeding compatibles, aucun œuf n'est accepté.
- L'adaptateur consulte les composants de registre cobbreeding:timer et cobbreeding:second et ne modifie que timer. L'inspection du JAR 2.4.1 fourni montre un compteur en ticks ; compatibilité 2.2.2/Cobblemon 1.7.3 non validée. Aucun déchiffrement de données génétiques, aucune création de Pokémon, aucune réécriture des IV/nature/talent/shiny. La naissance finale est déléguée à Cobbreeding après récupération de l'œuf.
- 20 FE/t nominal (200 FE par pas de 10 ticks), capacité 20 000 FE. Retire 20 ticks de minuterie par pas (x2 nominal) ou 40 avec catalyseur (x4). Un catalyseur donne 1200 ticks de fonctionnement accéléré (60 s à 20 TPS), stockés dans la machine, consommés seulement durant le traitement. Arrêt sans énergie, sans œuf valide, ou lorsque timer atteint zéro. Pas de chargement forcé de chunks ni traitement hors ligne. Temps affiché = compteur de base, non estimation de la durée machine.
- Équilibrage provisoire : pas encore de verrouillage scientifique effectif sur les recettes ou de configuration. L'incubateur ne modifie aucun trait. Vérifier en jeu la compatibilité des composants et l'éclosion finale, les transferts, la conservation de l'œuf et les données de sauvegarde avant toute utilisation en production.

## Build 8 — Incubateurs MK-II et MK-III
Build 7 : compilation CI réussie. Build 8 : compilation CI réussie.
- MK-I inchangé : 1 œuf, x2/x4, 20 FE/t par œuf, stockage 20 000 FE.
- MK-II : 3 œufs, x4/x6, 30 FE/t par œuf (90 FE/t à pleine charge), stockage 60 000 FE.
- MK-III : 6 œufs, x8/x12, 40 FE/t par œuf (240 FE/t à pleine charge), stockage 120 000 FE.
- Le catalyseur accélère le lot durant 60 secondes de traitement, pas chaque œuf individuellement. Les œufs sont traités séparément ; le curseur de priorité tourne lorsqu'une partie du lot manque d'énergie. Aucun FE consommé pour les œufs prêts. Les deux mots de synchronisation FE préservent les valeurs au-delà de 32767.
- Migration MK-I : même identifiant de bloc et de block entity, mêmes indices NBT (0 œuf, 1 catalyseur), nouvelles cases et menu selon le tier. Aucune migration des traits des œufs. Recettes d'amélioration consommant une machine vide du tier précédent ; énergie/objets perdus si la machine est cassée selon comportement normal (les objets sont déposés). Les modèles ont des plateformes distinctes mais un seul œuf représentatif en état occupé ; pas de rendu individuel des œufs.
- Vérification requise en jeu : anciennes sauvegardes, 3/6 œufs différents, manque d'énergie, boost, sauvegarde du curseur, extraction de tous les œufs, compatibilité réelle Cobbreeding 2.2.x avec Cobblemon 1.7.3. Les recherches ne verrouillent pas encore les crafts. Aucun changement de version cible ni de données génétiques.

## Build 9 — Scanner embryonnaire et cryoconservateur
- Scanner : clic droit en main principale avec un œuf compatible en main secondaire. Requiert EMBRYO_SCAN (coût 180 PR, XP 250, prérequis INCUBATION) sauf mode créatif. Rapport dans le chat : nom affiché de l'objet, compteur de base arrondi en secondes, prêt/en développement. Pas de décodage de l'espèce cachée, des IV, de la nature, du talent ou du shiny. Aucun gain de recherche répétable. Pas de mutation de l'œuf.
- Cryoconservateur : stockage passif spécialisé de 18 œufs individuels, menu personnalisé, compteur stockés/prêts, indicateur vert sous les œufs prêts, Maj-clic, sauvegarde NBT complète, restitution à la destruction. Pas de consommation FE ni de tick, et pas de mécanisme de gel supplémentaire par rapport à un coffre ordinaire (les œufs Cobbreeding n'incubent pas normalement en inventaire de bloc). Aucun filtrage des traits, aucune perte volontaire de données ni transformation. Pas de verrouillage scientifique du stockage.
- Inspection locale du JAR Cobbreeding 2.4.1 : signatures de composants NAME, TIMER, SECOND, EGG_INFO, POKEMON_PROPERTIES, VERSION, classes PokemonEgg et EggUtilities ; seules les données publiques timer/second et le nom affiché sont utilisés. Aucun code tiers copié. Compatibilité 2.2.2 NeoForge pour Cobblemon 1.7 à vérifier en jeu.
- Tests Java ajoutés pour arrondi et bornes de slots. Tests en jeu requis : refus des objets ordinaires, insertion/retrait, conservation exacte de tous les composants, sauvegarde/reprise, destruction, scanner verrouillé/déverrouillé et œufs prêts. Compilation Build 9 réussie.

## Build 10 — Écologie : premiers essaims
- Un essaim actif maximum dans l'Overworld. Premier essai automatique après 24 000 ticks (20 min à 20 TPS), durée 12 000 ticks (10 min), délai de 20 min après la fin, nouvelle tentative après 60 s si aucun terrain adapté. Les événements et compteurs utilisent le temps de jeu, pas le temps hors ligne. Sauvegarde NBT (espèce, biome, centre, expiration, prochaine vague, budget, activation).
- Centre à 24–64 blocs horizontalement d'un joueur non créatif/non spectateur. Liste de biomes vanilla et espèces terrestres courantes, choix selon pluie et nuit. Ce n'est pas encore une intégration aux tables de spawn Cobblemon ou aux datapacks ; pas d'espèces légendaires, de bonus shiny/IV, de rarités custom, ni de dimensions supplémentaires.
- Jusqu'à 3 Pokémon par vague de 400 ticks, plafond de 24 apparitions réussies sur l'événement entier. Aucun chunk forcé ; terrain de surface chargé, même biome, sol solide, air, test de collision, frontière du monde, joueur à 96 blocs et pas à moins de 10 blocs. Création via PokemonProperties, niveau 5–20. Pas de suppression forcée des Pokémon à la fin (comportement sauvage normal), pas de récompense supplémentaire. Équilibrage et tests en jeu requis.
- Commandes : /pokelab swarm status (ECOLOGY, sauf créatif ; portée 512 blocs, espèce, distance par tranche de 128, temps restant) ; /pokelab swarm start (OP2, joueur survie dans Overworld) ; /pokelab swarm stop (OP2) ; /pokelab swarm automatic on|off (OP2 ; sauvegardé, off ne termine pas l'événement courant). Pas encore de radar physique, de réseau ni d'interface animée. Le modèle d'état est disponible pour les futurs radars.
- Références : JAR Cobblemon 1.8.4 fourni, signatures PokemonProperties.Companion.parse(String) et createEntity(Level) ; compilation CI Build 10 réussie sur la version cible. JAR cobblemon_outbreaks 1.1.2 fourni, inventaire de classes (OutbreakManager, OutbreakState, SpawnResolver, TimerConfig, BiomeFilterConfig, PokemonSpawner) ; architecture fonctionnelle uniquement, pas de copie de code/ressources. Tests Java purs de sélection et bornes ; aucun test Minecraft.

## Build 11 — Radar MK-I
- Bloc avec antenne et indicateur actif, menu FR/EN dédié, portée horizontale 512 blocs depuis la station, consommation 100 FE par seconde de jeu (5 FE/t nominal), réservoir 20 000 FE et réception FE. Consomme tant que chargé et alimenté, même sans interface ouverte ; pas encore d'interrupteur.
- Accès au menu : RADAR_I déverrouillé (ou mode créatif). Radar alimenté : rafraîchissement toutes les 20 ticks. Le serveur lit uniquement l'essaim déjà enregistré de l'Overworld. Aucun scan de chunks ou d'entités. Données menu : statut, code espèce, décalages arrondis par pas de 32 blocs, tranche de distance de 128 blocs, durée restante, météo globale de la dimension, FE. Hors portée ou panne : aucune donnée de signal. Pas de coordonnées absolues envoyées.
- Écran : balayage animé côté client, anneaux, point pulsant, orientation nord fixe, espèce, distance approximative, durée, météo et barre FE. Pas de carte de terrain, ni de prévisions météo. Un seul signal possible car un seul essaim actif. Modèle vanilla provisoire ; antenne statique en jeu. Pas de radar MK-II/III ni de relais à ce stade. Tests Java purs de portée et quantification, validation Minecraft et compilation Build 11 à confirmer.
- Décision utilisateur : revoir ultérieurement les machines liées aux œufs. Aucun changement de leur code dans Build 11 ; conserver les identifiants et sauvegardes pendant la réflexion. Ne pas considérer les incubateurs, cryoconservateur ou scanner embryonnaire comme une conception définitive.
