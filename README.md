# Crystalium Faction — mod PvP Faction (Forge 1.20.1)

Mod de contenu pour un serveur PvP Faction moddé : un minerai end-game (le **Crystalium**), son équipement, des outils de raid et de farm. Tout a été conçu en se mettant à la place d'un joueur qui cherche à dupliquer.

- **Minecraft** 1.20.1, **Forge** 47.4+ (testé sur 47.4.29)
- À installer **côté serveur ET côté client** (nouveaux blocs, items et interfaces).
- Compatible serveurs hybrides (Arclight/Mohist) pour utiliser un plugin Factions : toutes les casses de blocs passent par le chemin vanilla, donc les protections de claim s'appliquent.

## Contenu

| Élément | Détails |
|---|---|
| **Minerai de Crystalium** (+ variante abîmes) | Abîmes (Y -64 → 0) : dose normale, ≈ 70 % du diamant. Y 1 → 10 : moitié de cette densité. Voir *Génération des minerais*. Pioche en diamant minimum. Lâche du *Crystalium brut* (Fortune OK). |
| Lingot / pépite / bloc / brut / bloc brut | Conversions 9 ↔ 1 classiques. Le bloc sert de base de balise. |
| **Outils en Crystalium** | Épée 8,5 dégâts, hache 10,5, pioche/pelle/houe. Palier au-dessus de la netherite, 2800 de durabilité, résistants au feu. |
| **Marteau en Crystalium** | Mine en 3×3 (accroupi : 1 seul bloc). 8400 de durabilité, 1 point d'usure par bloc. Recette : 3 blocs de Crystalium en haut, 2 bâtons. |
| **Armure en Crystalium** | Protection de la netherite, robustesse 3,5, 15 % de résistance au recul. Set complet : Célérité I + Vitesse I. |
| **Pomme en Crystalium** | Régénération II 10 s, Absorption III 2 min, Résistance I et Résistance au feu 1 min. Cooldown de 30 s (configurable). |
| **Broyeur à Crystalium** | Machine à combustible : 1 Crystalium brut (ou minerai) → 2 poudres, qui se cuisent en lingots. Fonctionne avec des hoppers (dessus : entrée, côtés : combustible, dessous : sortie). |
| **Sacoche en Crystalium** | 27 emplacements, s'ouvre au clic droit depuis la main principale. |
| **Obsidienne renforcée** | Encaisse 4 points de dégâts d'explosion (fissures visibles). TNT normale : 1 point, TNT en Crystalium : 2. Ne peut pas être poussée par un piston, immunisée au Wither et au dragon. |
| **TNT en Crystalium** | Explosion de puissance 5 (TNT : 4), 2 points de dégâts sur l'obsidienne renforcée. |

### Nouveaux minerais (v1.1)

| Minerai | Où | Sert à |
|---|---|---|
| **Azurite** (+ abîmes) | Overworld, Y -64 → 10. Pioche en fer. Lâche 1-2 Azurites (Fortune OK). | **Circuits en Azurite** (2 Azurite + 2 redstone + 1 lingot d'or → 2 circuits), nécessaires à toutes les nouvelles machines. Bloc de balise, paiement de balise. |
| **Ignium** (pierre, abîmes, Nether) | Overworld Y -64 → 10, et Nether Y 10 → 117. Pioche en fer. Brille légèrement. | **Combustible** : 1 cristal = 2 charbons (3200 ticks), bloc = 9 cristaux. Alliage **Ignacier**. |
| **Nébulite** (pierre, abîmes, End) | Overworld Y -64 → 10, et End. Pioche en diamant. | **Lingot de Nébulite** (fonderie : 2 éclats + 1 lingot d'or) pour l'équipement, et alliage **Crystalium infusé**. |

### Nouvelles machines (v1.1)

Toutes acceptent les hoppers : dessus = entrée, côtés = combustible, dessous = sorties.

| Machine | Recette | Fonction |
|---|---|---|
| **Fonderie** | Briques du Nether, 2 circuits, fourneau, cristal d'Ignium | 2 entrées → 1 alliage, ordre des emplacements libre :<br>• 1 Crystalium + 2 Nébulite → **Crystalium infusé**<br>• 1 fer + 1 Ignium → **Ignacier**<br>• 1 obsidienne + 3 pépites de Crystalium → **Obsidienne renforcée** (moins cher qu'à l'établi : la machine des défenseurs) |
| **Tamiseur** | Ficelle, 2 circuits, tonneau, Ignacier | Gravier / sable / sable des âmes → drops aléatoires. Gravier : silex, pépites de fer, Azurite (5 %), pépite de Crystalium (0,5 %). Sable des âmes : quartz, or, Ignium, verrues. Couplé au broyeur (pierre → gravier → sable), ça fait une **farm de ressources renouvelable** à partir d'un générateur de cobble. |
| **Collecteur** | Hopper, Ignacier, circuit, perle de l'Ender | Aspire les items au sol (rayon 4) dans **son propre chunk** et les pousse dans le coffre en dessous. Idéal sous une farm à mobs ou une farm de cultures. |

Le **broyeur** traite aussi désormais : pierre → gravier, gravier → sable, minerai d'Azurite → 3 Azurites, minerais d'Ignium et de Nébulite → ×2, bâton de Blaze → 3 poudres.

**Épée en Crystalium infusé** : 2 lingots de Crystalium infusé au-dessus d'une épée en Crystalium. 9,5 dégâts, 3600 de durabilité, enflamme la cible 3 s. C'est la meilleure arme du serveur.

Toutes les recettes sont dans `src/main/resources/data/crystalium/recipes/` (sous-dossiers `alloying/`, `sifting/`, `crushing/` pour les machines). Elles se modifient par datapack.

## Nouveautés v1.2

### Génération des minerais

Tous les minerais du mod existent en **pierre** et en **abîmes (deepslate)** dans l'Overworld, et apparaissent **à partir de la couche 10 et en dessous**.

Valeurs vanilla de référence, relues dans le code de Minecraft 1.20.1 (`OrePlacements`) :
- **Diamant** : 7 filons de 4 (dont la moitié tombe sous la bedrock, donc 3,5 utiles), 4 filons enterrés de 8 (2 utiles), et 1 grand filon de 12 tous les 9 chunks (0,06 utile). Total : ≈ **30,7 blocs par chunk** (≈ 5,56 filons).
- **Fer souterrain** : 10 filons de 9 et 10 petits filons de 4. Total : ≈ **130 blocs par chunk**. Le plafond demandé (80 %) est donc ≈ **104 blocs**.

| Minerai | Zone | Filons / chunk × taille | ≈ blocs / chunk | Comparaison |
|---|---|---|---|---|
| **Crystalium** | Y -64 → 0 | 5,33 × 4 | ≈ 21,3 | **70 % du diamant** (dose normale) |
| **Crystalium** | Y 1 → 10 | 0,4 × 4 | ≈ 1,6 | même densité par couche **× 0,5** |
| **Azurite** | Y -64 → 10 | 8 × 7 | ≈ 56 | 43 % du fer |
| **Ignium** | Y -64 → 10 | 6 × 5 | ≈ 30 | 23 % du fer |
| **Nébulite** | Y -64 → 10 | 8 × 4 | ≈ 32 | 25 % du fer |

Ces chiffres sont calculés à partir des paramètres de génération, pas mesurés en jeu. Les valeurs sont dans `data/crystalium/worldgen/placed_feature/` et se modifient par datapack.

Changement d'identifiants : l'Ignium du Nether s'appelle désormais `nether_ignium_ore`, et la Nébulite de l'End `end_nebulite_ore`. Les identifiants `ignium_ore` et `nebulite_ore` désignent maintenant les versions en pierre. Dans un monde créé en v1.1, les blocs déjà générés dans le Nether et l'End s'afficheront avec la texture « pierre », mais lâchent toujours le bon minerai.

### Outils et armures pour chaque minerai

Ordre de protection et de puissance :

**fer < Azurite < diamant < Ignium < netherite < Nébulite < Crystalium < Crystalium infusé**

| Matériau | Outils (durabilité / vitesse) | Armure (bottes, jambières, plastron, casque / robustesse) | Bonus |
|---|---|---|---|
| **Azurite** (gemme) | 600 / 7 | 2, 5, 7, 2 / 1,0 | aucun |
| **Ignium** (lingot d'Ignacier) | 1900 / 8,5 | 3, 6, 8, 3 / 2,5 | set complet : Résistance au feu |
| **Nébulite** (lingot de Nébulite) | 2800 / 10 : **identique au Crystalium** | 3, 6, 8, 3 / 3,5 : **identique au Crystalium** | **casque seulement : Vision nocturne** |
| Crystalium | 2800 / 10 | 3, 6, 8, 3 / 3,5 | set complet : Célérité I + Vitesse I |

Chaque minerai a aussi son **marteau 3×3** (3 blocs du matériau en haut, 2 lingots et 2 bâtons). La durabilité vaut 3 fois celle du palier.

**Fortune et Toucher de soie s'appliquent sur les 9 blocs** du marteau, pas seulement sur celui du centre : chaque bloc est cassé par le chemin vanilla avec l'outil en main. Deux tests le vérifient. Avec Fortune III sur 45 blocs, on obtient environ 99 bruts au lieu de 51 si seul le centre en profitait. Avec Toucher de soie, on obtient 9 minerais et 0 brut.

### Bush d'XP

- Se trouve dans les **grottes des abîmes** (Y ≤ 0, sur de la roche). Le mod en place 3,33 par chunk, soit **60 % des ≈ 5,56 filons de diamant par chunk**.
- Se trouve aussi dans les **fermes des villages** (5 types de villages) : environ 8 % du blé est remplacé par un bush d'XP mûr.
- Pousse **sur n'importe quel bloc** (terre, pierre, verre, terre labourée…) et **à n'importe quelle luminosité**, en **3 étapes**.
- Vitesse : celle de la patate en conditions optimales (21 random ticks en moyenne), **+20 %**, soit 17,5 random ticks en moyenne. Un test mesure ce rythme sur 300 pousses.
- Clic droit quand il est mûr : **3 XP**, soit 60 % des 5 XP d'un zombie. Il redevient jeune. 5 % de chance de donner un bush en plus (configurable).

### Utilitaires

| Objet | Fonction |
|---|---|
| **X-block** | Une fois posé, révèle au poseur, et à lui seul, les minerais dans un rayon de 12 blocs, **à travers les murs**, pendant 30 s. Ensuite il se désintègre. Usage unique : le casser ne rend rien. Ne révèle jamais les coffres ni les machines. Recette : 4 Azurites autour d'un verre teinté, donne 2 X-blocks. |
| **Détecteur de base** (le « unclaim finder ») | Tenu en main, il affiche chaque seconde un **pourcentage d'activité** (coffres, machines…) calculé sur les 5×5 chunks autour du joueur. Aucune direction : il faut se déplacer pour trouver la base. Ne charge jamais de chunk. 1200 secondes d'utilisation. |
| **Deltaplane** | Tenu en main pendant une chute : on plane vers l'avant à environ 1,6 bloc/s de descente. Accroupi : on replie les ailes. Pas de dégâts de chute en planant. |
| **Ascenseur** | Sauter dessus téléporte sur l'ascenseur suivant au-dessus (même colonne, 24 blocs max). S'accroupir fait descendre. Il faut 2 blocs libres au-dessus de la destination. |
| **Bâtons de soin / vitesse / saut** | Soin instantané II (recharge 60 s), Vitesse II 15 s (recharge 45 s), Saut II 15 s (recharge 45 s). 32 utilisations chacun. |

### Livres

- **Livre de recettes Crystalium** : un écran qui liste **toutes les recettes du mod** : établi, four, haut fourneau, broyeur, fonderie et tamiseur, avec les pourcentages du tamiseur. Cliquer sur un ingrédient ouvre sa recette, clic droit pour revenir. La liste est lue en direct depuis les recettes du serveur, donc elle reste juste même si un datapack les modifie. Recette : livre + Azurite.
- **Guide Crystalium** : un livre écrit d'introduction (minerais et couches, paliers, bonus, marteaux, machines, faction, bush d'XP, utilitaires). Il est donné **une seule fois** à chaque joueur à sa première connexion, avec le livre de recettes. Désactivable dans la config.

## Configuration

Fichier `world/serverconfig/crystalium-server.toml`, généré au premier lancement :

- `hammer.enabled`, `hammer.hardnessRatio`
- `armor.setBonus`
- `apple.cooldownSeconds`
- `raid.vanillaExplosionHits`, `raid.crystaliumTntHits`
- `backpack.enabled` : coupe l'ouverture des sacoches sans redémarrer, si un problème apparaît en production.
- `collector.radius`, `collector.sameChunkOnly`
- `xpBush.xpPerHarvest` (3), `xpBush.extraBushChance` (0,05)
- `xBlock.radius` (12), `xBlock.seconds` (30)
- `books.giveOnFirstJoin` (true)

Pour modifier les recettes du broyeur, utilisez un datapack au format `crystalium:crushing`. **Ne créez jamais de boucle** (par exemple lingot → 2 poudres → 2 lingots) : ce serait une duplication infinie « légale ».

## Compiler

Prérequis : JDK 17.

```bash
./gradlew build
```

Le jar est généré dans `build/libs/crystalium-1.2.0.jar`.

## Tests anti-dupe automatisés

Les scénarios de duplication sont rejoués sur un vrai serveur Minecraft (GameTest) :

```bash
./gradlew runGameTestServer
```

34 tests couvrent :
- la sacoche jetée pendant qu'elle est ouverte, l'emplacement verrouillé de la sacoche et le changement de slot de hotbar ;
- le broyeur cassé puis reposé avec le menu ouvert, et le traitement du broyeur ;
- les fissures de l'obsidienne et la TNT dans l'eau ;
- les règles du marteau et le cooldown de la pomme ;
- la fonderie avec les emplacements inversés, et la fonderie sans la quantité complète d'ingrédients ;
- le shift-clic qui ne doit jamais remplir une sortie ;
- le tamiseur aux sorties pleines, et le tamiseur en fonctionnement normal ;
- deux collecteurs sur le même item, et la zone du collecteur limitée à son chunk ;
- la cohérence du combustible Ignium ;
- **v1.2** : la Fortune et le Toucher de soie sur les 9 blocs du marteau, le marteau en Azurite trop faible pour le Crystalium, l'ordre des paliers, l'égalité des stats Nébulite/Crystalium, les bonus d'armure (dont la vision nocturne retirée avec le casque) ;
- **v1.2** : la récolte unique du bush d'XP, sa vitesse de pousse mesurée sur 300 pousses dans le noir, son support (y compris la terre labourée des villages) et son drop ;
- **v1.2** : le X-block (il révèle le minerai mais jamais le coffre, se désintègre, ne drop rien), l'ascenseur (destination, cooldown, destination bouchée), les livres donnés une seule fois, le livre de recettes, le cooldown des bâtons, le détecteur de base, le deltaplane face à un client modifié, la génération et les fermes des villages.

Voir [ANTI_DUPE.md](ANTI_DUPE.md) pour le détail de chaque vecteur.

## Textures

Toutes les textures sont originales, générées par `tools/generate_assets.py`. Ce script génère aussi tous les JSON : modèles, loot tables, recettes, tags, worldgen et traductions FR/EN. Il supprime d'abord les fichiers qu'il a générés lors de l'exécution précédente, pour ne laisser aucun fichier périmé. Pour changer un élément, modifiez le script puis relancez-le :

```bash
python3 tools/generate_assets.py
```

Remplacer un PNG à la main fonctionne aussi, mais il sera écrasé à la prochaine exécution du script.
