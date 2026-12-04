# Raid Dens 0.11.7 — qualification statique du JAR fourni

Fichier inspecté : cobblemonraiddens-neoforge-0.11.7+1.21.1.jar.
SHA-256 : a609597d9d63b8314527201ee361ff7398256325b2303eee408602e3dda092c1.
Inspection locale par javap -p -c ; aucune exécution du mod ni publication du JAR tiers.

## Métadonnées
Minecraft 1.21.1 ; NeoForge >=21.1.214 ; Cobblemon >=1.7.0 ; GeckoLib >=4.7.0.
Les versions ciblées de PokéLab satisfont les trois premières contraintes. GeckoLib
et la configuration effective du serveur restent à confirmer.

## Chemin natif
NeoForgeBlocks enregistre cobblemonraiddens:raid_crystal_block, NeoForgeItems
enregistre cobblemonraiddens:raid_shard. RaidShardItem limite la pile à 1,
porte un composant RAID_ENERGY (défaut 0), et son use transforme un fragment
suffisamment chargé en ModBlocks.getRaidCrystalBlock().asItem().getDefaultInstance().
Il est donc inutile de reproduire le bloc, son interface, son combat ou un UUID.
La sortie PokéLab doit être exactement un objet natif neuf sans BLOCK_ENTITY_DATA.

RaidCrystalBlock : état par défaut is_active=true, can_reset=true,
cycle_mode=config, is_natural=true, raid_type=stellar, tier initial TIER_ONE.
getStateForPlacement passe is_natural=false pour un joueur sans matériaux infinis.
En absence de données de bloc, il sélectionne les valeurs initiales selon le mode
de cycle. RaidCrystalBlockEntityNeoForge installe le ticker natif.
RaidCrystalBlockEntity.tick génère le boss si actif, type non NONE et boss absent/invalide ;
generateRaidBoss consulte RaidRegistry et émet les événements natifs. generateRandom
utilise les poids de tier natifs de la dimension et le mode de cycle.
L'UUID est créé par le constructeur de la BlockEntity. Ne pas l'injecter.

Le compteur de victoires peut désactiver le cristal. Le ticker continue de vérifier
CAN_RESET, reset_time positif et absence de raid en cours pour générer un nouveau boss.
Le mode de cycle effectif CONFIG délègue à RaidConfig.cycle_mode.
RaidConfig par défaut : reset_mode=GAME_TIME, reset_time=7200 secondes,
cycle_mode=ALL, required_energy=100. RaidResetContext convertit le délai en ticks
pour GAME_TIME. Deux heures à 20 TPS, sauf modification de configuration.
Aucune modification globale ne sera imposée par PokéLab.
RaidCrystalBlockEntity.saveAdditional stocke raid_cleared, reset_context, uuid,
raid_bucket, raid_boss et is_open si applicable. La reprise d'un combat en cours
n'est pas démontrée par cette sauvegarde.

## Limites et validation requise
La présence du chemin natif n'est pas une validation en jeu. Vérifier la pose en survie,
boss/tier selon les tables du serveur, victoire/défaite, recharge naturelle, deux joueurs,
redémarrage entre raids, casse/repose (getDrops sauvegarde le bloc dans l'objet non naturel),
et configuration réelle reset_time/reset_mode/cycle_mode. Une configuration sans reset
ou sans changement de tier ne peut pas garantir le renouvellement souhaité.
Les fragments peuvent avoir des charges différentes : décision d'équilibrage et
éligibilité des composants à établir. IDs SAPHXR et recette finale non encore qualifiés.

## Passe 15
Ajout d'un adaptateur de sortie native sans dépendance de compilation au JAR tiers.
Vérifie version exacte, identité bloc-item, pile du fragment et propriétés d'état
par défaut, refuse une sortie avec données de BlockEntity. L'adaptateur est branché
sur la fabrication de sortie, mais la politique de production demeure désactivée.
La CI de la passe 14 a réussi. Le JAR tiers n'est pas ajouté au dépôt.

## Passe 16 — qualification des composants

Le JAR fourni est relu localement : NeoForgeComponents enregistre raid_energy avec Codec.INT, RaidShardItem définit le défaut à 0. Le source PokeContracts main (arbre 9875723a792ad89bc2f786d8dea024aa66235093) déclare les IDs cristal_chromatique et noyau_perfection comme ExceptionalRewardItem avec piles de 1. Cela confirme le registre source, pas la version effectivement installée ni les effets des objets. LabContent déclare les deux réactifs natifs. Politique conservatrice provisoire : seules les piles correspondant exactement aux composants du défaut natif sont admissibles ; fragments chargés ou de charge inconnue protégés. Adaptateur registre sans lien de classe optionnelle, aperçu des quantités admissibles et protégées dans le menu, predicate de préflight serveur sur les piles réelles préparé mais pas encore branché au lancement. Le choix de charge zéro doit être confirmé dans l'équilibrage final. Aucun changement de PokeContracts ou de Raid Dens. Production toujours fermée.

## Passe 17

Le moteur est raccordé au contrôleur avec deux options serveur expérimentales, toutes deux fausses par défaut. L'adaptateur natif n'est utilisé que sous autorisation explicite ; cette autorisation ne démontre ni reset permanent ni succès du test de placement. Vérifier les réglages réels avant activation.
