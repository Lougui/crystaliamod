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

Toutes les recettes sont dans `src/main/resources/data/crystalium/recipes/`.

## Configuration

Fichier `world/serverconfig/crystalium-server.toml`, généré au premier lancement :

- `hammer.enabled`, `hammer.hardnessRatio`
- `armor.setBonus`
- `apple.cooldownSeconds`
- `raid.vanillaExplosionHits`, `raid.crystaliumTntHits`
- `backpack.enabled` : coupe l'ouverture des sacoches sans redémarrer, si un problème apparaît en production.

Pour modifier les recettes du broyeur, utilisez un datapack au format `crystalium:crushing`. **Ne créez jamais de boucle** (par exemple lingot → 2 poudres → 2 lingots) : ce serait une duplication infinie « légale ».

## Compiler

Prérequis : JDK 17.

```bash
./gradlew build
```

Le jar est généré dans `build/libs/crystalium-1.0.0.jar`.

## Tests anti-dupe automatisés

Les scénarios de duplication sont rejoués sur un vrai serveur Minecraft (GameTest) :

```bash
./gradlew runGameTestServer
```

Neuf tests couvrent : la sacoche jetée pendant qu'elle est ouverte, l'emplacement verrouillé de la sacoche, le changement de slot de hotbar, le broyeur cassé puis reposé avec le menu ouvert, le traitement du broyeur, les fissures de l'obsidienne, la TNT dans l'eau, les règles du marteau et le cooldown de la pomme.

Voir [ANTI_DUPE.md](ANTI_DUPE.md) pour le détail de chaque vecteur.

## Textures

Toutes les textures sont originales, générées par `tools/generate_assets.py`. Ce script génère aussi tous les JSON : modèles, loot tables, recettes, tags, worldgen et traductions FR/EN. Pour changer un élément, modifiez le script puis relancez-le :

```bash
python3 tools/generate_assets.py
```

Remplacer un PNG à la main fonctionne aussi, mais il sera écrasé à la prochaine exécution du script.
