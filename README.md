# Crystalium Faction — mod PvP Faction (Forge 1.20.1)

Mod de contenu pour un serveur PvP Faction moddé : un minerai end-game (le **Crystalium**), son équipement, des outils de raid et de farm. Tout a été conçu en se mettant à la place d'un joueur qui cherche à dupliquer.

- **Minecraft** 1.20.1, **Forge** 47.4+ (testé sur 47.4.29)
- À installer **côté serveur ET côté client** (nouveaux blocs, items et interfaces).
- Compatible serveurs hybrides (Arclight/Mohist) pour utiliser un plugin Factions : toutes les casses de blocs passent par le chemin vanilla, donc les protections de claim s'appliquent.

## Contenu

| Élément | Détails |
|---|---|
| **Minerai de Crystalium** (+ variante abîmes) | Y -112 → 16 (pic vers -48), 4 filons de 4 par chunk, 60 % des blocs exposés à l'air sont supprimés (anti-xray léger). Pioche en diamant minimum. Lâche du *Crystalium brut* (Fortune OK). |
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
| **Azurite** (+ abîmes) | Overworld, Y -32 → 64, commun. Pioche en fer. Lâche 1-2 Azurites (Fortune OK). | **Circuits en Azurite** (2 Azurite + 2 redstone + 1 lingot d'or → 2 circuits), nécessaires à toutes les nouvelles machines. Bloc de balise, paiement de balise. |
| **Ignium** | Nether, Y 10 → 117, dans la netherrack. Pioche en fer. Brille légèrement. | **Combustible** : 1 cristal = 2 charbons (3200 ticks), bloc = 9 cristaux. Alliage **Ignacier**. |
| **Nébulite** | End, dans la pierre de l'End, rare. Pioche en diamant. | Alliage **Crystalium infusé**, le matériau le plus rare du serveur. |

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

## Configuration

Fichier `world/serverconfig/crystalium-server.toml`, généré au premier lancement :

- `hammer.enabled`, `hammer.hardnessRatio`
- `armor.setBonus`
- `apple.cooldownSeconds`
- `raid.vanillaExplosionHits`, `raid.crystaliumTntHits`
- `backpack.enabled` : coupe l'ouverture des sacoches sans redémarrer, si un problème apparaît en production.
- `collector.radius`, `collector.sameChunkOnly`

Pour modifier les recettes du broyeur, utilisez un datapack au format `crystalium:crushing`. **Ne créez jamais de boucle** (par exemple lingot → 2 poudres → 2 lingots) : ce serait une duplication infinie « légale ».

## Compiler

Prérequis : JDK 17.

```bash
./gradlew build
```

Le jar est généré dans `build/libs/crystalium-1.1.0.jar`.

## Tests anti-dupe automatisés

Les scénarios de duplication sont rejoués sur un vrai serveur Minecraft (GameTest) :

```bash
./gradlew runGameTestServer
```

17 tests couvrent :
- la sacoche jetée pendant qu'elle est ouverte, l'emplacement verrouillé de la sacoche et le changement de slot de hotbar ;
- le broyeur cassé puis reposé avec le menu ouvert, et le traitement du broyeur ;
- les fissures de l'obsidienne et la TNT dans l'eau ;
- les règles du marteau et le cooldown de la pomme ;
- la fonderie avec les emplacements inversés, et la fonderie sans la quantité complète d'ingrédients ;
- le shift-clic qui ne doit jamais remplir une sortie ;
- le tamiseur aux sorties pleines, et le tamiseur en fonctionnement normal ;
- deux collecteurs sur le même item, et la zone du collecteur limitée à son chunk ;
- la cohérence du combustible Ignium.

Voir [ANTI_DUPE.md](ANTI_DUPE.md) pour le détail de chaque vecteur.

## Textures

Toutes les textures sont originales, générées par `tools/generate_assets.py`. Ce script génère aussi tous les JSON : modèles, loot tables, recettes, tags, worldgen et traductions FR/EN. Pour changer un élément, modifiez le script puis relancez-le :

```bash
python3 tools/generate_assets.py
```

Remplacer un PNG à la main fonctionne aussi, mais il sera écrasé à la prochaine exécution du script.
