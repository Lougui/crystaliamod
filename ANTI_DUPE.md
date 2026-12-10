# Analyse anti-duplication

Pour chaque ajout, voici comment un joueur essaierait de dupliquer ou d'abuser, et ce qui l'en empêche. Les cas marqués 🧪 sont rejoués automatiquement par `./gradlew runGameTestServer`.

Principe général : **un item ne doit jamais exister à deux endroits à la fois**. Quand un inventaire est vidé, il est *déplacé* (drop puis vidage), jamais *copié*.

---

## 1. Sacoche en Crystalium

C'est l'objet le plus risqué d'un serveur moddé : son contenu vit dans le NBT de l'item, et l'item peut bouger pendant que son interface est ouverte.

| Tentative | Ce qui se passe |
|---|---|
| 🧪 **Jeter la sacoche ouverte avec un client modifié** (paquet `DROP_ITEM`). Le serveur crée une *copie* de la sacoche au sol et laisse une pile à 0 dans la main, au même endroit en mémoire. Si le menu vérifiait seulement « c'est le même objet », il resterait valide : le joueur viderait la sacoche ouverte alors que la copie au sol contient encore tout. | `stillValid` exige le même objet **et** une pile non vide **et** le même slot de hotbar. Le serveur vanilla appelle `stillValid` avant chaque clic. Le test retire volontairement cette vérification pour confirmer que la dupe existe sans elle. |
| 🧪 Changer de slot de hotbar ou passer la sacoche en main secondaire par paquet | La sacoche n'est plus dans la main principale, donc le menu est invalide. |
| 🧪 Clic, shift-clic, double-clic ou Q sur l'emplacement de la sacoche dans son propre menu | Emplacement verrouillé : aucune prise ni dépôt, clic ignoré. |
| 🧪 Touche numérique (1-9) pour échanger avec le slot de la sacoche | Les échanges vers ce bouton de hotbar sont bloqués. |
| 🧪 Mettre une sacoche dans une sacoche, ou une shulker, ou un coffre avec NBT (pick-block) | Refusé : empêche la récursion et les « NBT bombs » qui corrompent un chunk ou bannissent un joueur. |
| Mourir avec la sacoche ouverte | Le contenu est réécrit dans l'item à chaque modification. La sacoche droppée est à jour, et le menu se ferme car la main est vide. |
| Crash ou reboot pendant l'utilisation | Aucun état « en mémoire seulement » : l'item est toujours synchronisé et sauvegardé avec le joueur. |
| Ouvrir depuis la main secondaire | Interdit : une seule main possible, donc un seul slot à verrouiller. |
| Empiler des sacoches | Taille de pile 1, et l'ouverture refuse toute pile ≠ 1. |

Bouton d'urgence : `backpack.enabled = false` dans la config serveur.

## 2. Broyeur à Crystalium

| Tentative | Ce qui se passe |
|---|---|
| 🧪 **Garder le menu ouvert pendant qu'un allié casse la machine et en repose une au même endroit dans le même tick.** Si le menu vérifiait seulement « il y a un broyeur à cette position », il resterait ouvert sur l'ancien inventaire, déjà droppé au sol. | Le menu vérifie qu'il s'agit **exactement du même block entity** (`level.getBlockEntity(pos) == this` et `!isRemoved()`). L'ancien inventaire est aussi vidé au moment du drop. Deux protections indépendantes. |
| Shift-clic qui boucle ou fusionne mal | `quickMoveStack` standard : il retourne une pile vide si rien n'a bougé, donc pas de boucle infinie. |
| Mettre un item dans la sortie, à la main ou par hopper | La sortie refuse toute insertion (slot, handler, faces). |
| Hopper sous la machine qui aspire l'entrée | Le dessous n'expose que la sortie, plus les seaux vides du slot de combustible. |
| Retirer l'entrée pendant le même tick que la fin de la craft | La craft revérifie l'entrée, **consomme d'abord**, puis produit. Tout se passe sur le même thread. |
| Sortie pleine | Pas de craft, l'entrée n'est pas consommée. |
| Seau de lave comme combustible | Le seau vide revient seulement si la pile de combustible est épuisée (comme le four vanilla). |
| **Crash-dupe** : sortir des items de la machine juste avant un crash, la machine n'étant pas marquée « à sauvegarder » | Chaque clic dans le menu force `setChanged()` sur la machine. Les fusions de piles directes ne l'auraient pas déclenché. |
| Récupérer la machine pleine sous forme d'item | Le bloc droppé n'a aucun NBT : le contenu tombe au sol. |
| Boucle de recettes (lingot → poudre → lingot ×2) | Aucune recette ne broie un lingot. Avertissement dans le code et le README pour les admins. |
| NBT forgé (taille d'inventaire modifiée) | La taille est forcée à 3 au chargement. |
| Données de progression envoyées par le client | `ContainerData.set` ignore toute valeur venant du client. |

Depuis la v1.1, ces règles sont dans une **classe de base commune** (`AbstractMachineBlockEntity`, `AbstractMachineMenu`) partagée par le broyeur, la fonderie et le tamiseur. Une protection n'est donc jamais oubliée sur une nouvelle machine.

## 2 bis. Règles communes ajoutées en v1.1

| Tentative | Ce qui se passe |
|---|---|
| 🧪 **Shift-clic qui remplit une sortie.** Piège vanilla : `moveItemStackTo` **fusionne dans une pile identique sans appeler `mayPlace`**. Si le menu vise une plage qui inclut la sortie, un shift-clic de poudre remplit la sortie « interdite ». | Le menu ne vise jamais une plage : il essaie chaque emplacement un par un, et seulement si `mayPlace` l'accepte. |
| Machine qui démarre sans place pour le résultat | Un travail ne démarre que si **tous** les résultats possibles rentrent dans les sorties. |

## 2 ter. Fonderie

| Tentative | Ce qui se passe |
|---|---|
| 🧪 **Inverser les emplacements pour payer moins.** Avec la recette « 1 Crystalium + 2 Nébulite » et les emplacements inversés, un code naïf vérifie « 2 Nébulite en B » mais retire 1 en A et 2 en B. On obtient alors l'alliage pour **une seule Nébulite**. | Le sens est calculé une seule fois (`AlloyRecipe#orientation`) et la consommation utilise ce même résultat. Le test le prouve : avec le bug réintroduit, il échoue (« 2 Nébulites restantes au lieu d'1 »). |
| 🧪 Lancer un alliage sans la quantité complète | Les quantités font partie de la recette : rien ne démarre, et le combustible n'est pas brûlé. |

## 2 quater. Tamiseur

| Tentative | Ce qui se passe |
|---|---|
| 🧪 Sorties presque pleines, pour « retirer au sort » jusqu'à obtenir un bon drop | Le tirage n'a lieu qu'**une fois**, au moment de produire. La machine ne démarre que si la place existe pour le pire cas (tous les drops). Aucun tirage n'est perdu ni rejoué. |
| Influencer l'aléatoire depuis le client | Le tirage se fait côté serveur (`level.random`). |
| Farm infinie trop rentable (générateur de cobble → broyeur → tamiseur) | C'est voulu, mais lent : environ 260 ticks et du combustible par gravier, et 0,5 % de chance d'avoir une pépite de Crystalium. Tous les taux sont modifiables en JSON. |

## 2 quinquies. Collecteur

| Tentative | Ce qui se passe |
|---|---|
| **Voler les drops d'une base voisine** : poser un collecteur contre le mur d'un claim ennemi pour aspirer ses farms | Par défaut, la zone est **coupée aux bords du chunk du collecteur**, l'unité de claim des plugins Factions (`collector.sameChunkOnly`). 🧪 Testé sur des positions en bord de chunk. |
| 🧪 Deux collecteurs, ou un collecteur et un joueur, sur le même item dans le même tick | L'entité est vidée et supprimée immédiatement ; les entités mortes ou vides sont ignorées. Le test vérifie que le total collecté est exactement 10 diamants sur 10. |
| Aspirer les items de présentation ou les items qui viennent d'être jetés | Le délai de ramassage vanilla est respecté. |
| Transfert vers le coffre du dessous | Simulation d'extraction, insertion réelle, puis extraction réelle de **exactement** ce qui a été accepté. |
| Utiliser le collecteur comme stockage, ou y injecter des items | Aucune insertion possible, ni à la main ni par hopper : extraction seulement. |

## 2 sexies. Combustible Ignium

| Tentative | Ce qui se passe |
|---|---|
| 🧪 Compresser / décompresser pour gagner du temps de combustion | Bloc = exactement 9 × le cristal. |
| Durée de combustion qui déborde côté client | Les durées sont envoyées au client sur 16 bits signés (max 32 767) : 28 800 ticks pour le bloc, donc pas de débordement. |

## 3. Marteau 3×3

| Tentative | Ce qui se passe |
|---|---|
| **Casser dans un claim ennemi en visant le bloc d'à côté** | Chaque bloc passe par `ServerPlayerGameMode#destroyBlock`, le chemin vanilla complet : `BlockEvent.BreakEvent` côté Forge, `BlockBreakEvent` côté Bukkit sur serveur hybride. Les protections s'appliquent donc bloc par bloc. Le handler tourne en priorité `LOWEST` et ne s'exécute pas si la casse du centre a été annulée. |
| 🧪 Casser de l'obsidienne (ou de l'obsidienne renforcée) en visant de la pierre | Dureté max = dureté du centre × 2 (configurable). Tag `crystalium:hammer_blacklist` en plus. Bedrock et blocs incassables (dureté < 0) toujours exclus. |
| 🧪 Casser des coffres ou machines en zone (dupe de contenu, bypass de protection de coffre) | Tout bloc avec block entity est ignoré en zone. |
| Récursion (`destroyBlock` relance l'event) | Verrou par joueur. |
| Le marteau casse au milieu de la zone | On s'arrête dès que l'item en main change. |
| Spawn protection / world border | Vérifiés via `Level#mayInteract`. |
| Portes ou plantes hautes en 2 blocs | Gérées par le code vanilla (`playerWillDestroy`) : pas de double drop. |

## 4. Obsidienne renforcée et TNT de raid

| Tentative | Ce qui se passe |
|---|---|
| 🧪 **Canon à eau** : faire exploser la TNT dans l'eau pour abîmer l'obsidienne sans casser son propre canon | L'obsidienne n'est abîmée que si elle figure dans la liste des blocs touchés calculée par l'explosion vanilla. Dans l'eau, cette liste est vide : aucun dégât. |
| Faire exploser de la TNT dans un claim protégé | Le handler tourne en priorité `LOWEST`, après les mods de claim qui filtrent la liste. Un bloc protégé n'y est plus, donc il n'est pas abîmé. |
| Creeper avec `mobGriefing=false` | `interactsWithBlocks()` est faux : aucun dégât. |
| Pousser l'obsidienne ou la TNT au piston (TNT dupers à slime) | `PushReaction.BLOCK` sur les deux blocs. |
| « Réparer » une obsidienne fissurée en la minant puis en la reposant | Une obsidienne fissurée ne redonne que de l'obsidienne vanilla (loot table conditionnée à `cracks=0`). |
| 🧪 Récupérer l'obsidienne détruite en raid | Destruction sans drop. |
| Souffle qui traverse l'obsidienne | Résistance de 12 : environ 3 pas de rayon dans le bloc coûtent ~11 de puissance, plus que le maximum d'une TNT. Le souffle est stoppé. |
| Wither ou dragon | Tags `wither_immune` et `dragon_immune`. |

## 5. Pomme en Crystalium

| Tentative | Ce qui se passe |
|---|---|
| 🧪 Ignorer le cooldown avec un client modifié | Le cooldown est posé **côté serveur**. `ServerPlayerGameMode#useItem` refuse toute utilisation pendant le cooldown, quoi que dise le client. |

## 6. Armure

Les effets sont courts (2 s) et rafraîchis chaque seconde. Retirer une pièce coupe le bonus presque immédiatement : impossible de garder Vitesse en changeant d'armure.

## 7. Contenu v1.2

### Marteaux (tous matériaux)

| Tentative | Ce qui se passe |
|---|---|
| 🧪 « La Fortune ne marche que sur le bloc du milieu » (bug classique) | Chaque bloc de la zone est cassé par `ServerPlayerGameMode#destroyBlock`, qui calcule les drops avec l'outil en main, donc avec ses enchantements. Testé avec Fortune III et Toucher de soie. |
| 🧪 Marteau en Azurite sur du Crystalium | Le palier Azurite est sous le diamant : aucun drop, et le 3×3 ne s'active pas (le centre doit être récoltable). |

### Bush d'XP

| Tentative | Ce qui se passe |
|---|---|
| 🧪 Double récolte (double clic dans le même tick, deux joueurs, macro) | L'état repasse à « jeune » **avant** la création des orbes, et la récolte relit l'état réel du monde. La deuxième récolte ne trouve plus de bush mûr. |
| Engrais / ferme à squelettes pour de l'XP accélérée | Le bush n'accepte pas l'engrais. |
| 🧪 Casser un bush mûr pour gagner de l'XP ou plusieurs bushs | Le casser ne donne qu'un seul bush et aucune XP. Si le support est cassé, il tombe aussi en un seul item. |
| Le pousser au piston | `PushReaction.DESTROY` : il tombe en un seul item. |
| Multiplication infinie | 5 % de chance d'avoir un bush en plus par récolte, réglable à 0. C'est une culture, elle est censée pouvoir s'étendre. |

### X-block

| Tentative | Ce qui se passe |
|---|---|
| 🧪 Le réutiliser (le casser avant qu'il disparaisse) | Loot table vide : il ne rend rien. |
| 🧪 S'en servir pour trouver les coffres d'une base | Il ne révèle que le tag `crystalium:xblock_reveals` (minerais et débris antiques), jamais une block entity. |
| Le pousser au piston pour déplacer l'effet | `PushReaction.BLOCK`. |
| Charger des chunks à distance | Seules les positions déjà chargées sont lues. |
| Client modifié qui demande la liste | Le paquet ne va que du serveur vers **un** joueur, celui qui l'a posé. Le canal n'accepte aucun paquet venant du client. |

Limite assumée : le joueur qui pose le X-block voit les minerais de la zone, y compris dans un claim voisin. Il ne voit jamais les coffres ni les machines.

### Détecteur de base

| Tentative | Ce qui se passe |
|---|---|
| Faire laguer le serveur ou scanner loin en chargeant des chunks | `getChunkNow` : un chunk non chargé est ignoré, jamais chargé. |
| Localiser exactement la base | Seul un pourcentage est affiché, sans direction ni coordonnées. |

### Ascenseur

| Tentative | Ce qui se passe |
|---|---|
| 🧪 Se téléporter dans un mur ou un plafond | La destination doit avoir 2 blocs sans collision au-dessus d'elle. |
| Poser un ascenseur sous une base ennemie pour arriver sur le sien | La source et la destination sont dans la même colonne, donc dans le même chunk. Un claim de faction couvre toute la hauteur du chunk : l'attaquant ne peut pas y poser son bloc. **Attention** : avec un système de claims qui ne protège pas toute la hauteur, ce n'est plus garanti. |
| Spam de saut ou d'accroupissement | Cooldown, et descente sur front montant uniquement (il faut se relever pour redescendre). Tout est décidé côté serveur. |
| Emmener un passager ou une monture | Refusé. |

### Deltaplane

| Tentative | Ce qui se passe |
|---|---|
| 🧪 Client modifié qui « tient » le deltaplane en chutant vite pour annuler les dégâts | Le serveur n'annule la distance de chute que si **lui** observe une descente lente (≤ 0,5 bloc/tick). En chute rapide, les dégâts s'appliquent. |

### Bâtons d'effet et livres

| Tentative | Ce qui se passe |
|---|---|
| 🧪 Ignorer la recharge d'un bâton | Recharge posée et vérifiée côté serveur, comme pour la pomme. |
| 🧪 Récupérer le kit de départ plusieurs fois (reconnexion, mort) | Drapeau dans les données persistantes du joueur, posé **avant** le don. Il est conservé à la mort. |
| Le livre de recettes | Écran 100 % client, en lecture seule : aucun paquet n'est envoyé au serveur. |

---

## Ce que je n'ai volontairement PAS ajouté

- **Foreuse / quarry** : sur un serveur faction, une machine qui mine toute seule une zone est le meilleur moyen de creuser sous un claim ennemi sans déclencher les protections, qui attendent un joueur. Trop risqué sans intégration avec le plugin de claims.
- **Coffre « sell »** (vente automatique) : c'est le rôle d'un plugin d'économie côté serveur, pas d'un mod.

## Hors périmètre du mod

Ces dupes ne viennent pas du contenu ajouté, mais de la configuration du serveur. À surveiller :

- **Rollback / crash-dupe global** : joueur et chunks sont sauvegardés séparément. Faites des sauvegardes régulières, surveillez les crashs, et utilisez un hébergeur qui n'arrête pas le serveur brutalement.
- **Plugins de coffre, d'enchère ou de shop** sur serveur hybride : chacun peut avoir ses propres dupes.
- **Autres mods** de stockage ou de sacs : vérifiez-les avec la même grille que la section 1.
- **Mode créatif** : un joueur en créatif peut toujours tout copier. Ne donnez pas le créatif sur le serveur PvP.
