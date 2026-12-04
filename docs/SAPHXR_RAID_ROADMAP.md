# Cristallisation exceptionnelle — feuille de route (après RC20)

## Base et périmètre

Branche dev/saphxr-raid-crystallization, issue de RC20 (main 3e214a782a3efdcf239b5aa86d5759efb50434ff). Le JAR RC20 stable reste inchangé pendant les essais. Aucun changement de SAPHXR/PokeContracts ou de Raid Dens, aucune modification de récompenses, de taux, de tables de loot, de progression existante ou d'objets déjà distribués. Le catalogue expérimental n'est pas raccordé à une machine : pas de recette active, pas de nouveau bloc ni de dépendance obligatoire dans cette étape.

## Identifiants et vérification de version

SAPHXR : le dépôt selii0z/PokeContracts, src/main/java/fr/pokecontracts/PokeContracts.java, enregistre pokecontracts:cristal_chromatique et pokecontracts:noyau_perfection. Vérifier également l'artefact effectivement installé et les éventuelles données/components nécessaires aux effets des récompenses ; produire les objets authentiques, ne pas créer de copies, ni simuler une réclamation de contrat.

Raid Dens : les registres NeoForge de la branche master upstream (gradle.properties : 0.14.4+1.21.1, Cobblemon minimal 1.8.2) confirment cobblemonraiddens:raid_crystal_block (bloc et BlockItem) et cobblemonraiddens:raid_shard. Ce n'est pas une preuve de compatibilité avec notre Cobblemon 1.7.3. Relever le nom/version du JAR Raid Dens effectivement installé dans AllTheMons, sa metadata NeoForge et son registre ; vérifier les dépendances (notamment GeckoLib). Ne pas mettre à jour le modpack ou ajouter une dépendance obligatoire sans accord.

Sources upstream :
- https://github.com/necro50n3/cobblemon-raiddens/blob/master/gradle.properties
- https://github.com/necro50n3/cobblemon-raiddens/blob/master/neoforge/src/main/java/com/necro/raid/dens/neoforge/blocks/NeoForgeBlocks.java
- https://github.com/necro50n3/cobblemon-raiddens/blob/master/neoforge/src/main/java/com/necro/raid/dens/neoforge/items/NeoForgeItems.java
- https://github.com/necro50n3/cobblemon-raiddens/wiki/The-Raid-Den-Block
- https://github.com/necro50n3/cobblemon-raiddens/wiki/Configuration

## Recette provisoire demandée : une pierre native

1 cristal chromatique, 1 noyau de perfection, 8 fragments de raid, 4 blocs d'améthyste, 2 blocs de diamant. Aucun remplacement par raidite sans validation. Les coûts FE et durées du catalogue sont des valeurs de développement non approuvées. Le cristal et le noyau ont des recettes de brouillon coûteuses (Master Balls, blocs de netherite/émeraude, étoiles du Nether, fragments et réactifs PokéLab) ; équilibrage à définir ensemble avant activation. Distinguer fragment non chargé et chargé : aucune règle de consommation de composants de charge n'est décidée.

## Phase 1 — Adaptateur native / qualification (prioritaire)

Le wiki historique indique que la pose du bloc brut peut ne pas générer de raid. Dans la source upstream 0.14.4, RaidCrystalBlock.getStateForPlacement marque la pose survie is_natural=false ; le bloc par défaut est is_active=true, can_reset=true, cycle_mode=config. RaidCrystalBlockEntity.tick génère le boss avec le registre natif et la sélection/configuration du mod ; la sauvegarde native gère le contexte de reset. Ce comportement est version-dépendant. Ne pas écrire de NBT deviné, UUID partagé, ni changer arbitrairement is_natural : le code natif utilise cette propriété pour les drops et les clears. Si la version installée supporte la pose native correcte, sortir son BlockItem par défaut sans hook. Sinon utiliser un adaptateur ciblé et testé, limité aux pierres de PokéLab (marqueur de provenance si nécessaire), jamais aux dens naturels et aux autres objets.

Critères bloquants : placement survival normal avec permissions, boss natif valide sans clic admin, poids/configuration des tiers et types natifs, règles de clés et récompenses natives, disponibilité dans base fermée, coopération native, renouvellement positif selon reset/cycle du serveur, pierre présente après victoire et échec, conservation du boss/UUID/clears/reset après redémarrage et déchargement du chunk. Ne pas promettre la reprise d'un combat en cours après redémarrage : tester le comportement natif, éviter les joueurs coincés, et garantir au minimum le retour à un état utilisable. Ne pas modifier globalement can_break, cycle_mode, reset_time, cap, règles de clés ou d'accès. Un reset désactivé ou cycle figé par config est une incompatibilité à signaler, pas une raison de contourner la configuration. Contrôler démarrage sans mods facultatifs et erreurs de version. Tester sur copie de monde et serveur dédié avec deux joueurs.

## Phase 2 — Machine de haut niveau (proposition)

Une chambre de cristallisation exceptionnelle distincte du cristalliseur courant est recommandée. Celui-ci n'a que 3 entrées et 1 sortie, buffer 30 000 FE et arrivée 160 FE/t ; les recettes longues à 60 FE/t dépassent 65 535 ticks et le transport vanilla des ContainerData ne doit pas servir de valeur longue non découpée. Préserver slots, filtres, recettes et saves existants. La capacité exacte de la chambre, son coût, ses dimensions et sa recherche sont à valider. Afficher grille de dépôt, liste des quantités, énergie, progression et estimation du temps, bouton de démarrage, résultat natif et avertissement de dépendance. Prévoir plusieurs pages ou un stockage adapté : RaidShardItem upstream 0.14.4 est non empilable, la pierre nécessite alors au minimum 12 slots et les brouillons de cristal/noyau au moins 69 si les autres ingrédients tiennent dans une pile chacun (davantage si d'autres sont non empilables). Vérifier limites dans le registre réel.

Moteur serveur : résolution optionnelle par registre, absence d'objet = indisponible (jamais air), identité et composants des stacks, contrôle de recherche/permissions, instantané de recette approuvée, verrouillage des entrées en cours de cycle, consommation FE par tick, pause sans énergie, progression longue persistante et synchronisation sans troncature, sortie unique si réservée, consommation atomique des quantités et production au même commit d'inventaire, refus d'automatisation tant que non testée, récupération sûre après arrêt/casse/déchargement. Interdire changement de recette actif et débit partiel. Préserver la comptabilité des contrats SAPHXR. Tester insuffisance, composant changé, sortie pleine, conflit multijoueur, reprise, redémarrage, casse, transfert et absence d'items.

## Phase 3 — Équilibrage et publication

Valider recettes du cristal et du noyau, règles de fragments, coûts FE, temps (20 TPS nominal), place dans l'arbre de recherche, accès coopération, recettes et risque de farm avant activation. Garder la recette pierre provisoire intacte. Tester d'abord l'adaptateur de pose et cycle indépendamment des coûts ; puis bout en bout production -> pose -> victoire/échec -> renouvellement -> redémarrage. N'activer les recettes qu'après validation explicite des dépendances, de la pose native et de l'équilibrage ; aucun JAR stable expérimental annoncé comme fonctionnel avant cela.

## État de cette passe

Catalogue expérimental conservé. Ajout du calcul de capacité minimale selon limites d'empilement et d'une garde explicite d'approbation/version avant toute intégration future. Tests du coût exact de la pierre et des cas non empilables. Pas de machine ni adaptateur de pose livré à ce stade. Le test du moteur de jeu n'est pas effectué.

## Passe suivante — noyau de cycle exceptionnel

`ExceptionalCycle` est un moteur de planification Java pur : allocation déterministe multi-emplacements, filtrage optionnel des composants, empreinte complète des entrées, verrou de recette approuvée et de dépendances, validation du snapshot et des débits lors de la reprise, pause sans énergie, proposition de coût par tick, plan de remplacement complet des entrées et résultat natif unique à la fin. Deux mots de 16 bits transportent les compteurs int sans troncature (progression et futures valeurs FE). Les tests couvrent les fragments non empilables, les piles excédentaires, les composants modifiés, le manque d'énergie, une sortie occupée, un registre absent, la modification de la recette approuvée et des snapshots invalides.

Limites : les snapshots sont des valeurs Java immuables, pas encore des données NBT persistées. Les méthodes ne débitent ni FE ni ItemStack ; la machine devra implémenter une mutation serveur unique, empêcher les accès concurrents, sérialiser la recette et les stacks complets, vérifier les limites et composants réels, vider le cycle au commit et garantir que le snapshot ne peut jamais être retiré ni dupliqué. Le calcul pur revalide toutes les entrées pour chaque étape ; avant utilisation en production, éviter les allocations inutiles via verrouillage des slots, révision d'inventaire et contrôle complet aux transitions sensibles. Aucun test de reprise réelle sur serveur, aucune activation de recette et aucun adaptateur Raid Dens dans cette passe. RC20 main et SAPHXR inchangés.

## Passe 3 — point de reprise et format NBT expérimental

ExceptionalCheckpoint conserve uniquement version, identifiant de recette, progression et empreinte SHA-256 des paramètres, entrées ordonnées, composants et allocations. La reprise reconstruit les allocations à partir de l'inventaire réel et des règles approuvées ; elle refuse les différences. ExceptionalCheckpointNbt encode et lit ces quatre champs avec contrôle des types. L'empreinte détecte les incohérences, pas une modification malveillante de la sauvegarde. Aucun inventaire secondaire n'est créé. Les tests Java purs couvrent reprise longue, données modifiées, changement de recette, dépendance absente et checkpoint périmé après consommation.

À raccorder : l'empreinte canonique des ItemStack réels, la sauvegarde conjointe de l'inventaire/FE/cycle dans le block entity, le verrouillage, les permissions et la transaction serveur unique. Distinguer cycle absent, cycle bloqué temporairement et données invalides ; ne jamais détruire les ingrédients en cas de refus. Le codec NBT n'est pas encore testé en jeu. Aucune recette ni bloc activé et aucun changement RC20/main/SAPHXR.

## Passe 4 — stockage serveur Minecraft expérimental

ExceptionalChamberStorage possède 108 entrées et une sortie séparée, un buffer provisoire de 5 M FE, une arrivée de 1 000 FE/t par appel (le futur adaptateur devra limiter le débit total par tick), des ItemStack copiés et des empreintes NBT ordonnées. Les entrées sont verrouillées pendant un cycle ; le résultat natif est résolu via le registre. Le tick n'encode pas chaque pile : il revalide les données aux transitions et remplace l'inventaire puis efface la réservation avant notification. Le checkpoint et les FE sont sauvegardés avec le stockage réel. Une dépendance indisponible bloque la reprise sans supprimer le cycle ; l'annulation explicite conserve les entrées mais ne rembourse pas les FE. Aucune capacité d'automatisation exposée.

Limites : pas encore de BlockEntity, bloc, menu ou permission réellement raccordés. Toutes les méthodes sont réservées au serveur et nécessitent un appelant validant accès, recette, règles de composants, limites de débit et cycle de vie. Le chargement vanilla des piles avec des registres manquants n'est pas garanti sans perte et devra être qualifié ; ne pas retirer les mods d'un monde actif. Tester en jeu la canonicalisation, les sauvegardes, la reprise, les deux joueurs et les mutations. Le modèle 3x3x3 et l'équilibrage restent provisoires ; aucune recette activée.

## Passe 5 — géométrie 3x3x3 et base multibloc

ExceptionalChamberFootprint définit 27 cellules sur trois niveaux, contrôleur unique en façade au centre du niveau inférieur (part 2), quatre orientations, volume limité à un chunk. ExceptionalChamberBlockBase prépare la vérification d'espace, hauteur, bordure, collision et permission vanilla de placement, la résolution du contrôleur, le contrôle d'intégrité et le nettoyage du volume. Une pose interrompue garde un bloc compact inerte quand le contrôleur existe toujours. Tests purs de géométrie, inversion, orientations et limites de chunks, notamment négatives.

La base reste abstraite et non enregistrée. Avant utilisation réelle : ajouter BlockEntity unique, bloc concret et item, ressources/loot (aucun drop satellite, un seul bloc récupéré même en cassant la coque), protection des 27 cellules via l'événement de casse et intégration des claims, comportement explosion, vérification de la pose sous modifications concurrentes, récupération du bloc compact et tests en jeu. La production, les menus et capacités doivent refuser une structure incomplète. Aucun changement de RC20/main ni recette activée.

## Passe 6 — bloc et contrôleur expérimental enregistrés

Bloc pokelab:exceptional_chamber et BlockEntity unique en part 2, stockage NBT réel et MachineAccess existant (propriétaire, confiance, partage, commandes). Inspection depuis toute cellule valide, message de statut seulement. Casse manuelle limitée au contrôleur pour éviter contournement des permissions et drops multiples ; résistance élevée aux explosions et piston bloqué. Inventaire détaché avant drops ; aucune copie du checkpoint distribuée. Ressources provisoires vanilla, item accessible par /give en environnement de test, aucune recette ni onglet créatif ajouté. Compteur de registre expérimental ajusté à 30 blocs/48 items, recettes inchangées. Aucun ticker, capacité FE, menu ni activation de fabrication. Les claims tiers, explosions modifiées, démontage, récupération du fallback et le comportement de la BlockEntity lors de changement de part exigent des tests réels. Version de métadonnées RC20 héritée : ne pas installer cet artefact comme RC20 stable, prévoir version expérimentale distincte avant diffusion.

## Passe 7 — menu expérimental et interface

Menu enregistré côté serveur/client ; deux pages de 54 entrées, sortie distincte, inventaire joueur, sélection de catalogue locale à la session, affichage FE/progression sur deux mots de 16 bits. Les clics simples gauche/droite sur les entrées sont traités explicitement sur copies avec validation serveur ; sortie en extraction seule. Slots invisibles et actions hors accès refusées. Transferts rapides, drag, double-clic et autres modes bloqués pour cette passe ; aucune recette activée, aucun bouton start fonctionnel. UI provisoire via LabUi, texte des ingrédients issu des IDs techniques, durée non approuvée non affichée. Tester synchronisation des pages, click prediction, deux joueurs, fermeture/retrait des permissions, conservation du curseur et redémarrage en jeu avant publication. Pas de connexion FE ni de ticker pour le moment.

## Passe 8 — port FE et correction de la CI

La CI de la passe 7 s'est arrêtée sur le compteur fixe de 15 écrans du test de police. Le test exige maintenant 16 écrans, dont ExceptionalChamberScreen, et conserve toutes les vérifications de titres. La chambre expose un port FE d'entrée en façade et sous le contrôleur, sans extraction ni item handler. Le propriétaire doit autoriser l'accès externe via les permissions existantes (pipes_on). Budget partagé 1000 FE/t, simulation sans débit, vérification de structure, thread serveur, permission et validité des capacités mises en cache. Tests de budget ajoutés. Ticker enregistré avec garde fermée : aucune production ni reprise tant que la politique d'approbation n'existe pas. Le menu rejette aussi les indices de slot hors limites. Les câbles et générateurs existants sont conservés sans changement. Tester les deux faces, câbles basiques/avancés, reprise, modification des permissions, et retrait du contrôleur en jeu. Aucun JAR stable annoncé ; modèles et recettes toujours provisoires.

## Passe 9 — première géométrie détaillée de la chambre

27 modèles locaux, fallback compact et item distinct, 112 correspondances de base avec les quatre rotations ; couches translucides séparées pour les cellules périphériques des trois étages. Armature sombre, console avec marqueur FE, émetteurs, cristal d'améthyste suspendu et deux anneaux polygonaux fixes. Textures Minecraft et atlas PokéLab existants ; aucune texture binaire ni animation nouvelle. Test statique de correspondances, limites des éléments et transparence. Collision volontairement pleine sur les 27 cellules pour protéger l'espace réservé ; vérifier l'aspect des parois, les coutures et la sélection en jeu. Anneaux rotatifs, texture lumineuse active et son à traiter séparément ; aucune fabrication activée. La CI de la passe 8 a réussi.

## Passe 10 — animations client alimentées

Le cristal statique de la cellule 14 est remplacé par un rendu client du contrôleur unique : sept sections facettées, rotation et lévitation lorsque la réserve FE est positive, repos fixe sinon. Les deux anneaux polygonaux fixes restent les rails structurels ; deux couronnes de segments lumineux tournent en sens opposés à l'intérieur quand la chambre est alimentée. Une propriété powered sur le contrôleur, actualisée au plus toutes les 10 ticks, suffit à synchroniser l'état ; aucune donnée d'inventaire ou NBT privée envoyée. Éclairage du contrôleur et rendu lumineux des éléments mobiles. Aucun coût FE pour cet aperçu esthétique, aucune fabrication active. Test Java pur des phases, bornes et repos ; vérifier le rendu réel, transparence, frustum et performances (jusqu'à 31 rendus de petits blocs par chambre alimentée, distance 40). Les rails fixes sont conservés intentionnellement. Sons, particules, textures dédiées et recette restent à faire. CI passe 9 réussie.

## Passe 11 — ambiance de veille alimentée

Console originale 16x16, atlas animé 16x128 à 8 images, modèle du contrôleur alimenté avec connecteur FE animé. Particules locales (3 toutes les 4 ticks, soit 15/s à 20 TPS), uniquement depuis le contrôleur complet alimenté. Deux événements sonores dédiés réutilisant conduit/améthyste vanilla, volume faible, sous-titres FR/EN, configuration ambiance existante ; hum toutes les 160 ticks, tintement décalé toutes les 320 ticks. Pas de son de démarrage/fin de recette tant qu'aucune fabrication réelle n'est activée. Tests de cadence et PNG, mise à jour des contrôles de ressources et de sons. Aucun fichier audio original ; textures originales de console uniquement. Les effets ne consomment pas de FE, ne génèrent pas de particules serveur et ne déclenchent pas de progression. CI passe 10 réussie ; vérification en jeu du rendu, des particules, du son et de la charge client toujours nécessaire.

## Passe 12 — catalogue et diagnostic d'ingrédients

Affichage des quantités par ID présentes sur les 108 entrées, jamais le curseur ni la sortie. Couleurs selon quantité/ID résolu, infobulles avec manque, nom localisé depuis le registre, compteur des emplacements, statut des IDs y compris sortie. Estimation explicitement provisoire de 120 min à 60 FE/t (8 640 000 FE) pour chaque recette, sans pourcentage de production fictif. Le guide purement informatif ne certifie pas les composants et ne déverrouille aucune recette. Écran élargi à 348 px, 252 px de haut, conservation du menu et des gardes serveur. Tests purs des estimations et des IDs manquants. Compilation passe 11 réussie. Vérifier affichage et infobulles en jeu, notamment à grande échelle d'interface ; les transferts rapides restent désactivés.

## Passe 13 — confirmations et récupération

Jetons de confirmation par session, à usage unique et sans réutilisation, expirant après 200 ticks. Annulation/récupération accessible uniquement au propriétaire ou administrateur d'une chambre intacte avec cycle verrouillé, nouvelle vérification des droits et de la révision de réservation à la confirmation. Invalidation sur changement de recette/page, fermeture, changement d'inventaire ou cycle, expiration. Annulation conserve les entrées, perd progression et FE dépensés. Récupération possible pour checkpoint invalide. Politique pure de décision de lancement préparée, mais aucun chemin de démarrage autorisé : enabled() reste false, le bouton de fabrication reste désactivé et le ticker bloque la reprise non qualifiée. Pas de confirmation de démarrage active ni de reprise de production réelle. Tests de jetons et règles; tests multijoueurs et UI en jeu nécessaires. Les métadonnées RC20 héritées ne constituent pas une nouvelle version stable.

## Passe 14 — transfert rapide et premier test en jeu

Maj-clic explicite côté menu : fusion sur composants identiques avant cases libres, dépôt sur les 108 entrées, extraction uniquement depuis la page visible, aucun dépôt en sortie, garde d'accès/verrouillage et curseur vide. Plan pur testé sur cas déterministes et aléatoires. Le glisser-déposer, le double clic et les swaps de barre restent désactivés. Jetons de confirmation bornés à 32..127 comme EditConfirmation existant pour compatibilité transport. Guide de test expérimental ajouté ; tester d'abord le JAR de passe 12 déjà compilé si la CI récente n'a pas terminé. Pas de tri global, ni de fabrication active. Vérifier conservation, prédiction client, permissions et redémarrage en jeu avant diffusion.

## Passe 15 — JAR Raid Dens fourni

Voir docs/RAID_DENS_0_11_7.md. Le chemin natif de génération et de reset est identifié dans 0.11.7, sans réimplémenter les raids. Sortie native conditionnée à la version et à la forme du registre. Pas d'activation de recette avant qualification des composants et validation. CI passe 14 réussie.

## Passe 16 — composants et protection des ingrédients

Voir qualification Raid Dens. Préflight de composants natifs et affichage des quantités admissibles, test pur de la politique. Les recettes restent provisoires ; aucun fragment chargé n'est consommable dans la politique conservatrice. Pas encore de lancement de cycle ; la vérification des versions installées et de la configuration de reset demeure nécessaire.

## Passe 17 — raccordement expérimental du cycle

Configuration SERVER dédiée pokelab-exceptional-server.toml ; enabled=false et allowNativeRaidTest=false par défaut. Les recettes restent provisoires à 120 min / 60 FE/t. Lancement par jeton à usage unique, accès configurateur, recherche BIOCHEMISTRY+CHROMATOLOGY, curseur vide, sortie libre, composants admissibles et FE initiales, révision de réservation. Vérification des dépendances natives, Raid Dens 0.11.7 et présence de PokeContracts, sans prétendre qualifier la version installée de celui-ci. Le test de pierre native exige le second opt-in ; ce n'est pas une preuve de fonctionnement de la pose ou du reset. Reprise via checkpoint, pause si config/productionHeld/dépendances/FE, consommation exacte, sortie native et sons réels de démarrage/fin. Recherche validée au lancement, pas de joueur connecté requis ensuite. Le menu synchronise état, recette active, progression et raisons de refus. Aucun changement de config globale Raid Dens. Tests en jeu indispensables, production principale non recommandée. L'activation par défaut demeure interdite.

## Passe 18 — progression survie

Nouvelle technologie EXCEPTIONAL_CRYSTALLIZATION (2500 PR, 16000 XP, prérequis CHROMATOLOGY, BIOCHEMISTRY, ENGINEERING), ajoutée en fin d'enum pour conserver les indices existants. La fabrication exceptionnelle exige cette recherche ; la recette de la chambre à l'établi reste accessible selon le modèle vanilla du reste du mod, sans verrou de craft individuel. Recette proposée : 2 blocs de netherite, 1 verre teinté, 2 circuits scientifiques, 1 cristalliseur chromatique, 2 blocs d'améthyste, 1 bloc de diamant. Wiki, planificateur et arbre de fabrication, onglet créatif, tag pioche. Bouton Wiki spécifique 19 afin d'éviter le conflit avec LINK=108. Tests de recherche et Wiki étendus ; CI et rendu en jeu à confirmer. Coûts provisoires et activation serveur toujours désactivée par défaut.

## Passe 19 — états visuels de production

Cinq états visuels calculés depuis le stockage serveur après le tick : éteint, veille violette (15 particules/s), fabrication magenta/blanc (40/s, rotation doublée), pause ambre sans particules, sortie prête verte (4/s même sans FE). Propriété visual bornée 0..4, uniquement contrôleur, transitions transmises par blockstate, pas de données privées ni de packets spécifiques. Le statut prêt découle de la sortie réelle et survit au rechargement. Les effets ne consomment pas de FE. Console réutilise ses deux textures, éclairage adapté, sons de veille/travail et sons de départ/fin de passe 17. Test pur de cadence, état et mouvement. Aucun changement de recettes ou activation par défaut. Vérification du rendu et de la charge en jeu requise.

Correctif passe 19 : la CI passe 18 s'est arrêtée sur CraftingPlanTest (ancienne limite de cinq types de matériaux). La recette exceptionnelle en comporte six, dans la limite du protocole existant (9). Le panneau du planificateur utilise des lignes de 18 px pour en afficher six sans chevaucher les boutons ; note masquée à six lignes. Le test vérifie explicitement les six types et les quantités de netherite/cristalliseur. Validation CI à confirmer.

## Passe 20 — préparation alpha et audit ciblé

CI du correctif passe 19 réussie (47429976910). Version distincte 1.1.0-alpha.1, artefact CI dédié avec guide de validation. Recettes provisoires inchangées : 6 h / 25 920 000 FE / 136 fragments pour la chaîne complète. Préflight serveur évite les contrôles de stock si verrouillé ou non autorisé ; sortie SAPHXR par instance native par défaut ; état terminé reconstruit après chargement et remis au repos après extraction. Protection du contrôleur sans BE, récupération admin des cellules orphelines. Test pur de chaîne des trois recettes, fragments chargés, reprise et sortie exacte. Pas de test Minecraft effectué. Activation config false par défaut et main RC20 intact ; validation réelle de la version de PokeContracts et du renouvellement Raid Dens reste indispensable.

## Alpha.2 — accès naturel en survie

Les trois recettes sont autorisées par défaut sous les mêmes contrôles serveur. Nouveau fichier pokelab-crystallization-server.toml : l'ancien opt-in alpha.1 ne s'applique plus ; options administrateur facultatives. Entrée FE en réception seule ouverte à la pose, bouton ON/OFF réservé au propriétaire/admin (aussi pour chambres existantes). Recherche et recettes inchangées, aucune commande obligatoire. Les autres machines et les réglages natifs Raid Dens sont inchangés. Validation Minecraft toujours nécessaire.
