# PokéLab — test expérimental de la chambre exceptionnelle

Ne pas utiliser ce JAR sur le monde principal. Copier le monde et la configuration,
remplacer (ne pas cumuler) le JAR PokéLab sur le client et le serveur de test.
Minecraft 1.21.1 / NeoForge 21.1.249 / Cobblemon 1.7.3.
Les métadonnées RC20 sont héritées : identifier le build par son commit CI.

1. Activer les commandes, puis `/give @s pokelab:exceptional_chamber`.
2. Poser sur une surface plane avec un volume 3x3x3 libre dans un seul chunk (F3+G).
   Contrôleur en façade au centre inférieur. Essayer aussi une obstruction.
3. Vérifier les quatre orientations, les vitres, le cristal, la console et les collisions.
4. Ouvrir le menu, déposer des objets ordinaires sans valeur, passer aux deux pages.
   Après la passe 14: Maj-clic depuis l'inventaire joueur remplit les piles compatibles
   puis les cases libres sur les deux pages. Maj-clic depuis la page visible rend les
   objets au joueur; vérifier inventaire plein, piles partielles, objets non empilables
   et composants différents. Le curseur doit être vide; drag/hotbar/double clic non pris en charge.
5. Pour l'énergie, relever les coordonnées exactes du contrôleur inférieur en façade,
   utiliser `/pokelab machine X Y Z pipes_on` en tant que propriétaire, puis raccorder
   un générateur ou une batterie à la façade ou au dessous. Vérifier la montée de FE,
   l'animation et les sons, ainsi que l'effet de pipes_off.
6. Fermer puis rouvrir, quitter la zone, redémarrer le serveur; vérifier conservation
   des objets et de la réserve FE. À deux joueurs, vérifier droits privés, partage,
   retrait des permissions pendant un menu ouvert et absence de duplication.
7. Démonter uniquement le contrôleur (outil correct, survie) et compter les objets
   rendus. Vérifier que la coque disparaît. Ne pas essayer sur la base de production.

La production reste volontairement verrouillée. Aucun test de vrai raid n'est
possible avec ce build. Envoyer capture, coordonnées, logs et version exacte de
Raid Dens si un problème apparaît. Ne pas replacer ce monde de test dans la sauvegarde principale.
