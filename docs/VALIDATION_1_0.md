# PokéLab — protocole de validation 1.0
Statut initial : à exécuter. Une compilation CI ne constitue pas un test Minecraft.
Cible : Minecraft 1.21.1, Java 21, NeoForge 21.1.249, Cobblemon 1.7.3. Ajouter Cobbreeding 2.2.2 seulement pour les tests d'intégration prévus séparément. Utiliser un monde jetable, une sauvegarde et deux comptes pour le multijoueur. Conserver les logs et la version du JAR.

| ID | Essai | Résultat attendu | Statut |
|---|---|---|---|
| E01 | Générateur chargé, récepteur automatique et extracteur externe durant les mêmes ticks | Somme des sorties <= 80 FE/t, conservation des FE | À faire |
| E02 | Alterner extraction simulée, réelle, plusieurs appels et nouveau tick | Simulation sans consommation, plafond réinitialisé chaque tick | À faire |
| E03 | Batterie : plusieurs entrées et sorties, transfert autonome simultané | Budgets entrants et sortants respectés séparément selon tier | À faire |
| E04 | Conserver une référence FE, casser/remplacer le bloc, décharger son chunk | Ancienne référence incapable d'ajouter ou retirer des FE tant que l'entité n'est pas valide | À faire |
| E05 | Réorienter une batterie avec un outil compatible sans remplacer son entité | Référence conservée : rôle actualisé ; face neutre non transférable | À faire |
| E06 | Contrôleur : sélectionner machine, modifier réseau et remplacer machine | Identité stable pour machine existante, ancienne sélection invalide après remplacement | À faire |
| E07 | Réseau cyclique et limite 128 câbles, monde avec chunks non chargés | Pas de duplication FE ni chargement forcé, limites respectées | À faire |
| A01 | Capacité d'objet mise en cache, couper l'accès tuyaux et changer le rôle de face | Toute opération désormais non autorisée refusée, y compris simulation | À faire |
| A02 | Essayer insertion dans sortie, extraction depuis entrée, index invalides | Aucun déplacement | À faire |
| A03 | Deux joueurs et un tuyau sur machine, Maj-clic, fermeture et destruction | Conservation exacte des objets, aucune sortie dupliquée | À faire |
| S01 | Menu ouvert, autre joueur retire l'accès, puis tentative de clic | Action rejetée côté serveur | À faire |
| S02 | Journal/contrôleur physique ouvert, téléportation vers même position autre dimension | Session invalide, pas de commande distante | À faire |
| S03 | Détruire ou remplacer le terminal/contrôleur et tenter un clic | Menu invalide si bloc absent ; vérifier remplacement identique séparément | À faire |
| M01 | Générateur, synthétiseur, nettoyeur, purificateur, extracteur, cristalliseur, station fossile | Recettes/rapports attendus, coûts FE exacts, aucune production si conditions invalides | À faire |
| M02 | Panne FE au milieu d'un cycle puis recharge ; sortie pleine | Reprise conforme aux règles, aucune consommation ou production supplémentaire | À faire |
| M03 | Sauvegarde/rechargement avec inventaires et cycles | Inventaires et FE conservés ; cycles restaurés ou réinitialisés selon règles documentées | À faire |
| R01 | Nouvelle partie survie : scanner, PR/XP, recherches, recettes, recettes verrouillées le cas échéant | Progression cohérente, aucun contournement des conditions | À faire |
| C01 | Client et serveur dédié avec dépendances cibles, deux joueurs | Démarrage sans erreur, menus synchronisés | À faire |
| C02 | Mod d'énergie externe, entonnoir, tuyaux compatibles | Transferts selon contrat FE et restrictions réelles des machines | À faire |
| P01 | Nombreuses machines et câbles, mesurer MSPT et débit | Mesures consignées, identifier goulots sans seuil arbitraire | À faire |

Les tests des références conservées nécessitent un petit mod de test ou un harnais d'intégration capable de conserver l'objet de capacité, pas seulement un tuyau ordinaire. Ne pas marquer réussi sans observation. Pour un échec, indiquer version, étapes, résultat attendu/réel, logs et gravité. La version stable exige au minimum validation des scénarios critiques de conservation, sécurité et démarrage dédié, ainsi que correction des régressions bloquantes. Machines à oeufs : chantier séparé, aucune modification dans ce build.

### Build 62 — essais de reprise
Pour chaque nettoyeur, purificateur, extracteur (deux recettes), cristalliseur (trois recettes) et station fossile : interrompre à mi-cycle en retirant l'alimentation, noter progression et FE, quitter/recharger ou décharger/recharger le chunk. Vérifier la reprise au même compteur, sans dépense hors ligne, et l'obtention d'une seule sortie (ou rapport fossile) après les ticks restants. Vérifier aussi un cycle sauvegardé à zéro, un changement d'entrée, une sortie occupée et un cycle déjà terminé. Pour le rapport fossile terminé, le rechargement exige une nouvelle analyse. Tester les anciennes sauvegardes et, sur une copie de monde, un tag de cycle invalide. Les objets des copies de validation NBT ne doivent jamais être récupérables par un inventaire ou déposés. Statut de tous ces essais : à faire.

### Build 63 — progression survie
Créer un joueur neuf sans commandes OP : fabriquer scanner et tablette depuis les matériaux vanilla, observer une première espèce (+25 XP/PR), rescanner le même Pokémon et une autre forme de la même espèce (pas de nouveau gain de découverte), acheter FIELD_SCANNER, continuer jusqu'à BIOLOGY et ENGINEERING. Vérifier les missions sur espèces distinctes, les doubles clics de réclamation, les prérequis, l'achat sans PR suffisants, les sauvegardes et deux comptes indépendants. Sur un serveur de test isolé, simuler un recul de calendrier UTC puis le retour à la date initiale. Vérifier le refus des scans spectateur et l'absence de crash sur une copie de sauvegarde avec balances NBT invalides. Vérifier l'accès aux technologies et ressources rares en survie, y compris les dépendances Cobblemon. Tous les essais Minecraft restent à faire.

### Build 64 — sessions multijoueurs et intégration Cobblemon
Démarrer un serveur dédié de test aux versions cibles et deux clients A/B. Vérifier : profils et équipes séparés ; station génétique avec deux joueurs et deux Pokemon ; échange, dépôt PC, changement de slot, combat, KO, Pokemon sorti, fermeture, mort et changement de dimension avant confirmation ; une confirmation rejetée ne consomme pas de réactif ; confirmation valide consomme un seul réactif et augmente un seul IV de 1, dans les limites existantes ; double clic, expiration, budget transmis à l'autre propriétaire par échange. Spectromètre : deux sessions, changement d'équipe pendant analyse, fermeture et téléportation, récompense unique par espèce et joueur. Radar et station fossile : remplacer le bloc pendant ouverture, vérifier fermeture et refus des anciens clics ; menu de station fossile partagé, Maj-clic simultané sans duplication. Radio : spectateur, distance, autre dimension, cible déchargée et remplacée. Vérifier aussi chargement d'un registre génétique invalide sur copie de sauvegarde (modifications bloquées). Les stations génétique/chromatique n'ont pas d'identité de placement persistante : tester séparément remplacement par bloc identique. Essais de crash/rollback et de mods externes toujours requis. Ne pas utiliser les données Pokemon d'un serveur de production. Tous ces essais restent à faire.
