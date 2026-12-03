# PokéLab 0.1.4-alpha — énergie FE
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
