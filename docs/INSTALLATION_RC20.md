# PokéLab 1.0 RC20 — installation et premiers essais

Version candidate : 1.0.0-rc.20 (Build 85). Ce n'est pas une version stable. Le JAR n'est proposé qu'après réussite du workflow de compilation et des vérifications statiques. Les essais Minecraft restent à réaliser.

## Environnement de référence

| Composant | Version cible |
|---|---|
| Minecraft Java Edition | 1.21.1 |
| Java | 21 |
| NeoForge | 21.1.249 |
| Cobblemon pour NeoForge | 1.7.3 |
| PokéLab | 1.0.0-rc.20 |
| Cobbreeding NeoForge (optionnel, pour les oeufs) | 2.2.2 |

Cobblemon et les dépendances exigées par celui-ci doivent être installés séparément. Cobbreeding est compilé comme dépendance optionnelle, pas inclus dans le JAR, et ses fonctions doivent être testées séparément. N'installez pas simultanément deux versions de PokéLab. Les autres mods ne sont pas inclus ; leur compatibilité n'est pas certifiée.

## Installation sur un profil de test

1. Créer une instance dédiée aux versions ci-dessus, sans remplacer le profil principal.
2. Sur GitHub (dépôt privé selii0z/Pokelab), ouvrir Actions, le workflow du commit RC20 réussi, puis Artifacts > pokelab-1.0-rc20.
3. Extraire le ZIP. Dans le dossier mods, copier uniquement pokelab-1.0.0-rc.20.jar et les JAR requis des dépendances. Les fichiers texte ne sont pas des mods.
4. Si souhaité, vérifier le SHA-256 du JAR contre SHA256SUMS.txt. Linux/macOS : sha256sum (ou shasum -a 256 sur macOS) ; Windows PowerShell : Get-FileHash .\pokelab-1.0.0-rc.20.jar -Algorithm SHA256. La somme assure l'intégrité de la copie, pas l'absence de bugs.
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

## Essai prioritaire : machines verticales
Sur un monde de test neuf, placer un cryoconservateur et un extracteur ADN sous un plafond libre. Vérifier deux blocs, accès par les deux parties, inventaire commun. Essayer de poser sous un plafond occupé : refus attendu sans consommation de l'objet. Vérifier la casse par le haut et par le bas en survie avec un outil adapté, contenu relâché une seule fois et un seul objet machine ; en créatif, aucun objet machine supplémentaire. Vérifier également l'explosion, les pistons, les remplacements de blocs, le redémarrage avec contenu et les cycles de production. Faire une sauvegarde séparée avant l'essai sur une copie d'un ancien monde. Les anciens blocs gardent leur apparence compacte ; les reposer pour obtenir la version haute. Ne pas utiliser sur le monde principal tant que ces scénarios restent non validés.

## Analyseur horizontal : essais complémentaires
Poser l'analyseur dans les quatre directions, en gardant les deux cellules libres et dans le même chunk (F3+G pour afficher les bordures). À cheval sur une bordure, la pose doit être refusée ; déplacer l'installation d'une case ou changer son orientation. Ouvrir les deux parties et vérifier qu'elles présentent les mêmes 18 emplacements, sans deuxième inventaire. Alimenter la partie principale, lancer un scan avec des oeufs et les recherches requises, vérifier le rapport, les phases d'animation et la récupération des oeufs. Casser alternativement chaque moitié avec l'outil adapté, puis vérifier le nombre d'objets et le contenu. Tester deux analyseurs voisins d'orientations différentes, redémarrage, explosion et pistons. N'effectuer ces essais que sur un monde de test sauvegardé. Les anciens analyseurs compacts ne sont pas agrandis automatiquement. Pas de prise en charge garantie de WorldEdit, des miroirs de structures ou des commandes de pose par moitié.

## Essai des équipements 2x2
Poser un nouveau générateur thermique et un incubateur MK-III dans un monde de test. Chaque appareil occupe quatre cellules au sol. Le coin avant gauche (écran principal) contient les données et le port FE : raccorder les câbles à ce bloc, pas à une partie secondaire. Les quatre parties doivent donner accès au même appareil ; le générateur accepte le charbon sur chaque partie, l'incubateur ouvre le même inventaire de six oeufs. Les autres niveaux d'incubateur restent compacts. Vérifier les quatre orientations, les obstacles, les frontières de chunks (F3+G), puis la consommation de carburant et l'incubation. Enregistrer et recharger le monde. Casser alternativement les quatre parties de chaque appareil, avec et sans outil adapté, en survie et en créatif ; vérifier le butin et les contenus. Tester les explosions, les pistons et deux structures adjacentes. Les anciennes installations restent compactes ; vider puis casser et reposer pour obtenir les grands modèles. Ne pas utiliser les prototypes multiblocs sur un monde de production avant ces essais. Les vérifications vanilla d'interaction ne garantissent pas la compatibilité avec tous les mods de protection ou outils de modification de monde.

## Essai des structures 2x2x2
Poser le cristalliseur et le radar MK-III sur une surface de 2x2 avec deux blocs de hauteur libres, dans un même chunk. Vérifier les quatre orientations et les huit points d'interaction. Les câbles et les interfaces d'automatisation se raccordent au coin avant gauche du niveau inférieur, seul port de la machine. Alimenter, lancer une recette ou une détection autorisée et vérifier le changement d'aspect de la console et du module supérieur. Essayer de poser avec un obstacle sur chaque cellule et au sommet du monde. Vérifier les permissions, le stockage, la sauvegarde, les explosions et la casse par chacune des huit parties. Les radars MK-I/II et les installations anciennes restent compacts. Tester uniquement sur un monde sauvegardé et jetable ; ne pas déployer sur un serveur de production avant les essais critiques.

## Repères visuels
Le petit éclair sur la face avant du bloc principal identifie l'ancre FE. Vert = actif ; orange = inactif, pas nécessairement en panne. Les quatre menus de production indiquent des causes d'attente et les principaux boutons disposent d'une infobulle. Vérifier la lisibilité et la concordance avec les états réels.

## Essai orientation et MK-III
Poser chaque instrument directionnel face à chacune des quatre directions. Vérifier que les modèles et les parties s'alignent. Poser un nouveau MK-III avec un bloc libre au-dessus : deux cellules verticales, menu de six œufs par chaque partie, port FE en bas. Les anciennes installations carrées restent carrées : les vider avant de les casser et les reposer. Vérifier la casse des anciens et nouveaux formats. Vérifier les 18 objets du mod en inventaire, en main, au sol et dans les guides de production. Les ingrédients vanilla restent des objets vanilla. La police Minecraft reste inchangée. Les tests de rendu et de conservation des données restent manuels.

## Finitions graphiques
Vérifier les symboles de l'accueil à différentes échelles GUI, les onglets sélectionnés, les quantités et infobulles du guide de production, les nouveaux détails de l'extracteur et du cryoconservateur, les cinq objets remodelés. Le rendu des icônes est à valider avec les shaders et le pack de ressources du joueur.

## Essai des vitrages
Observer le MK-III vertical (vide, occupé, actif), l'analyseur horizontal (inactif, phases de scan) et l'extracteur vertical dans les quatre orientations, de près et à distance, avec puis sans shaders. Vérifier la visibilité des supports et du noyau à travers les vitres. Si un shader introduit un artefact de tri ou une disparition de la vitre, noter son nom et envoyer une capture. Les anciens formats compacts et carrés sont inchangés. Les valeurs d'énergie dans six menus sont regroupées par milliers. Les tests de ressources ne remplacent pas un essai du moteur de rendu.

## Essai des effets ambiants
Observer les repères FE inactifs et actifs, ainsi que les cinq familles de machines en fonctionnement réel (avec alimentation et ingrédients requis). Le voyant vert pulse ; l'orange reste fixe. Les poussières sont des accents ambiants locaux, dépendants des réglages de particules et de l'échantillonnage Minecraft. Vérifier qu'elles s'arrêtent lorsque l'état actif disparaît. Contrôler le balayage des rapports et l'absence de débordement à différentes échelles GUI. Tester avec puis sans shaders ; aucun éclairage émissif spécifique n'est ajouté. Les vérifications multiblocs restent nécessaires.

## Essai de la typographie
Ouvrir les quinze écrans, les tuiles OS et les menus de production. Vérifier les accents français, la lisibilité des chiffres FE, les titres longs (retour au texte standard si nécessaire), les différentes échelles GUI et la langue anglaise. Les textes courants et la police du jeu ne sont pas remplacés. Vérifier aussi les précédents changements graphiques et la conservation des contenus multiblocs sur une copie de monde.

## Essai des finitions mécaniques
Observer les textures d'acier et graphite sur les quatre machines retravaillées, leurs raccords entre cellules et leur contraste sous shaders. Alimenter l'incubateur MK-III vertical, l'analyseur horizontal et l'extracteur vertical ; vérifier les bandes internes animées lorsque leurs états actifs sont affichés, puis leur retour au modèle statique. Les parties supérieures restent statiques. Les animations sont des textures et non des pièces mobiles ou un éclairage émissif. Vérifier également l'orientation et la conservation des contenus lors de la casse sur une copie de monde.

## Essai de la gamme industrielle
Comparer les finitions de l'établi, des terminaux, des stations et des machines de production. Vérifier les animations ambrées du générateur et du synthétiseur, roses du purificateur et dorées des machines paléontologiques, uniquement en fonctionnement réel. Les dimensions et les mécanismes sont inchangés. Tester avec puis sans shaders ; aucun éclairage émissif supplémentaire n'est ajouté. Les vérifications de placement et destruction sur une copie du monde restent nécessaires.

## Essai des équipements énergétiques
Poser les trois batteries dans les quatre directions, vérifier l'entrée sur les faces non avant et la sortie en façade. Charger/décharger chaque batterie, comparer le panneau et la valeur exacte par clic droit. Le panneau affiche vide, quatre tranches (jusqu'à 25, 50, 75, moins de 100 %) et plein exact, avec un délai nominal d'une seconde. Vérifier le retour de la jauge après sauvegarde/rechargement d'un monde et le comportement des anciennes batteries. Les câbles cuivre/violet ont des raccords statiques : aucun flux réel n'est affiché. Vérifier les intersections et les coins de câble, le rendu des objets et la compatibilité avec les shaders. Faire ces essais sur une copie sauvegardée du monde.

## Essai des façades
Observer les écrans avant en veille puis pendant une recette ou un cycle réel. Vérifier la lisibilité des pictogrammes, les animations, les quatre orientations et les repères FE. Les courbes décoratives ne sont pas des mesures numériques ; seules les jauges des batteries indiquent la charge stockée. Les façades du terminal et du contrôleur restent statiques. Tester avec puis sans shaders et vérifier les précédents changements sur une copie sauvegardée du monde.
