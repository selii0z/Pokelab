# PokéLab 1.1.0-alpha.1 — validation expérimentale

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

## Activation volontaire
Démarrer une fois le monde de test pour générer la configuration. Arrêter.
Dans serverconfig/pokelab-exceptional-server.toml du monde de test :
```toml
[exceptionalCrystallization]
enabled = true
allowNativeRaidTest = true
```
Les deux valeurs sont false par défaut. La seconde autorise seulement le test
du véritable cristal natif ; elle ne change pas la configuration Raid Dens.
Vérifier que le reset natif est permis, que reset_time est positif et que
cycle_mode correspond au renouvellement souhaité.

## Recherche et construction
La recette d'établi est dans le Wiki ; production exige Cristallisation
exceptionnelle (16000 XP, 2500 PR, Chromatologie + Biochimie + Ingénierie).
Pour accélérer le test, un opérateur peut utiliser
/pokelab test_award <joueur> 25000
puis débloquer les technologies via le journal (ou /pokelab unlock <technologie>).
La commande /give @s pokelab:exceptional_chamber permet de tester la pose.
Volume libre 3x3x3 dans un seul chunk (F3+G), façade accessible.
Tester les quatre orientations et les obstructions.
Autoriser l'alimentation par /pokelab machine X Y Z pipes_on (coordonnées du
contrôleur) puis raccorder câble ou batterie à sa façade ou sous lui.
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

Une copie jetable peut utiliser /tick sprint 144000t pour accélérer une recette,
si le serveur supporte cette commande, que la chambre reste chargée et alimentée.
Ne pas l'utiliser sur le monde principal ; le sprint accélère tout le serveur,
pas seulement la chambre. Les délais réels de raid peuvent différer.

Aucun test en jeu n'est marqué réussi avant observation. Les mods tiers ne sont
pas embarqués dans le JAR. Le fonctionnement permanent du raid et l'équilibrage
restent à valider. En cas d'échec, conserver logs et sauvegarde ; ne pas remplacer
le monde principal par la copie.
