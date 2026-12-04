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
