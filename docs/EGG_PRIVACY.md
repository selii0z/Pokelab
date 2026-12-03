# Confidentialité des œufs — déploiement
Cible : Minecraft 1.21.1 / NeoForge 21.1.249 / Cobblemon 1.7.3 / Cobbreeding 2.2.2.
## Configuration serveur
1. Arrêter le serveur et sauvegarder le monde **et l'intégralité** de config/cobbreeding, y compris les clés existantes.
2. Modifier uniquement le champ eggEncryptionEnabled à true dans config/cobbreeding/main.json. Ne pas remplacer le fichier entier. Ne pas changer ou supprimer les clés.
3. Démarrer sur une copie de test. Utiliser /pokelab eggprivacy status (OP2). Cette commande lit la configuration chargée via l'API du fournisseur.
4. Produire un nouvel œuf, puis /pokelab eggprivacy inspect avec l'œuf en main. Le diagnostic inspecte seulement la présence de composants, jamais leur contenu. Si le composant pokemon_properties est présent, même en présence de egg_info, considérer la confidentialité comme non acquise.
5. Tester également plusieurs anciens œufs. Aucun changement de leur format n'est effectué par PokéLab. Si certains sont non chiffrés, conserver la sauvegarde et prévoir une migration testée séparément ; ne pas détruire ou réécrire ces œufs à l'aveugle.
## Client
- PokéLab remplace l'infobulle des œufs reconnus par un nom générique et une indication d'utiliser l'analyseur. Cela masque les informations usuelles et peut aussi retirer les lignes de rareté, de type, de temps et de mod. Les autres objets ne sont pas filtrés.
- Si MoreCobblemonTweaks est installé, désactiver dans ses réglages Enhanced Egg Lore, Shiny Egg Indicator et les indicateurs IV parfaits disponibles. Vérifier la version exacte avant toute modification JSON. Le filtre PokéLab s'exécute à priorité LOWEST, mais un autre mod peut intervenir après lui.
- Un client modifié peut contourner le filtre. Seul le chiffrement côté serveur protège le contenu génétique contre une lecture directe des composants. Les informations visibles dans l'apparence d'un œuf ou dans d'autres métadonnées publiques ne sont pas rendues secrètes.
## Test d'acceptation
Client normal : survoler les œufs ne révèle pas les statistiques ; scanner un lot alimenté avec technologie débloquée, comparer les rapports aux Pokémon réellement éclos. Client avec extension d'infobulles : vérifier nom, IV, shiny et talent. Tester un utilisateur non autorisé, la sélection d'un autre œuf, la reconnexion, les anciens œufs, les œufs avec les deux champs. Ne jamais journaliser les propriétés déchiffrées.
## Références
- https://gitlab.com/ludichat/Cobbreeding (eggEncryptionEnabled)
- https://modrinth.com/mod/cobbreeding/version/2.2.2
- https://github.com/JustAHuman-xD/MoreCobblemonTweaks/blob/1.21.1/README.md
- Inspection locale du JAR 2.4.1 fourni : signatures publiques de Config, Cobbreeding et PokemonEgg ; extractProperties lit pokemon_properties en priorité ou egg_info. Les signatures sont vérifiées par la CI sur 2.2.2 ; noms de composants et comportement à confirmer en jeu.
