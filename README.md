# PokéLab 0.1.2-alpha — socle expérimental
Projet NeoForge indépendant de PokéWorld et PokéSafari. Minecraft 1.21.1, Java 21, NeoForge 21.1.249, Cobblemon 1.7.3 requis au lancement. Aucun code PokéSafari importé.

## État
- Noyau Java : XP, PR, niveaux, technologies, prérequis, dépenses uniques.
- Intégration NeoForge écrite mais non compilée : commandes, sauvegarde NBT par UUID dans les données de l'Overworld, textes FR/EN.
- Les machines, événements Cobblemon, essaims, textures, recettes et GUI ne sont PAS implémentés. Les déblocages ne donnent aucun objet pour le moment.
- Seul un opérateur peut attribuer les points de test. À supprimer ou désactiver dans la version publique.

## Compiler
Installer Java 21 et Gradle 8.12.1, puis `gradle build`. Le workflow GitHub inclus fait la compilation et fournit le JAR si le workflow réussit. Pas de wrapper fourni. `bash test-core.sh` teste uniquement le cœur Java sans dépendances. Aucun test Minecraft ou serveur n'a été exécuté.

## Commandes prévues (après compilation et validation)
- `/pokelab profile`
- `/pokelab research`
- `/pokelab unlock field_scanner`
- `/pokelab test_award <joueur> <points>` (OP niveau 2)

## Équilibrage
Voir DESIGN.md. Les coûts sont provisoires et codés en dur dans ce prototype ; externalisation des paramètres avant la première version jouable.

## Build 2 — Field research
Six contenus enregistrés : scanner, tablette, établi, terminal, circuit, fiole. Recettes et modèles provisoires utilisant des textures vanilla. Scanner sur un Pokémon : 25 PR/XP par espèce unique et par joueur, contrôle serveur de distance, visibilité et cooldown. Les observations sont sauvegardées dans les mêmes données NBT. Tablette, établi et terminal affichent des informations dans le chat ; pas encore de GUI ou de traitement de machine. Les modifications génétiques et les essaims restent à implémenter. Cobblemon 1.7.3 est la cible, pas 1.8.x.

## Build 3 — Thermal synthesis
Prototype de synthétiseur : fabrication sur l'établi vanilla, clic droit pour ouvrir l'inventaire 9 cases. En partant de la gauche : fiole de prélèvement (case 1), poudre de blaze (case 2), redstone (case 3). La case 9 reçoit le catalyseur thermique après 200 ticks (10 s à 20 TPS). Les cases 4 à 8 sont du stockage libre ; aucun automatisme de tri. Le traitement se met à zéro si les ingrédients ou la place de sortie manquent. Inventaire et progression NBT, modèle 3D original en textures vanilla et état lumineux. Pas encore d'énergie FE, de verrouillage de recherche, de GUI personnalisée ni de connexion à un incubateur. Ne pas utiliser ce catalyseur pour modifier des IV. Les deux tests Java purs ne constituent pas une validation du comportement en jeu.
