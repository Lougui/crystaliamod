package fr.crystalium.gametest;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.JsonOps;
import fr.crystalium.Config;
import fr.crystalium.CrystaliumMod;
import fr.crystalium.block.XBlock;
import fr.crystalium.block.XpBushBlock;
import fr.crystalium.event.ArmorHandler;
import fr.crystalium.event.ElevatorHandler;
import fr.crystalium.event.GliderHandler;
import fr.crystalium.guide.RecipeBookData;
import fr.crystalium.guide.StarterBooks;
import fr.crystalium.item.BaseDetectorItem;
import fr.crystalium.registry.ModArmorMaterials;
import fr.crystalium.registry.ModBlocks;
import fr.crystalium.registry.ModItems;
import fr.crystalium.registry.ModTiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Tests du contenu v1.2 (marteaux + fortune, bush d'XP, X-block, ascenseur, livres, paliers, worldgen...). */
@GameTestHolder(CrystaliumMod.MODID)
@PrefixGameTestTemplate(false)
public class ContentGameTests {

    private static ServerPlayer fakePlayer(GameTestHelper h) {
        ServerPlayer p = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "crystalium_test"));
        p.setGameMode(GameType.SURVIVAL);
        Vec3 c = Vec3.atCenterOf(h.absolutePos(new BlockPos(1, 1, 1)));
        p.moveTo(c.x, c.y, c.z, 0.0F, 0.0F);
        return p;
    }

    private static int countItems(GameTestHelper h, Item item) {
        int n = 0;
        for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(BlockPos.ZERO)).inflate(12))) {
            if (e.getItem().is(item)) n += e.getItem().getCount();
        }
        return n;
    }

    private static void clearItems(GameTestHelper h) {
        h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(BlockPos.ZERO)).inflate(12)).forEach(e -> e.discard());
        h.getLevel().getEntitiesOfClass(ExperienceOrb.class, new AABB(h.absolutePos(BlockPos.ZERO)).inflate(12)).forEach(e -> e.discard());
    }

    /** Pose un 3x3 horizontal de minerai à y=1 et casse le centre au marteau en regardant vers le bas. */
    private static void hammerRound(GameTestHelper h, ServerPlayer player, BlockState ore) {
        for (int x = 3; x <= 5; x++)
            for (int z = 3; z <= 5; z++)
                h.setBlock(new BlockPos(x, 1, z), ore);
        Vec3 eye = Vec3.atCenterOf(h.absolutePos(new BlockPos(4, 3, 4)));
        player.moveTo(eye.x, eye.y - player.getEyeHeight(), eye.z, 0.0F, 90.0F); // regarde vers le bas
        player.gameMode.destroyBlock(h.absolutePos(new BlockPos(4, 1, 4)));
        for (int x = 3; x <= 5; x++)
            for (int z = 3; z <= 5; z++)
                h.assertBlockPresent(Blocks.AIR, new BlockPos(x, 1, z));
    }

    /**
     * Bug classique des marteaux : la Fortune ne s'applique qu'au bloc central.
     * Fortune III (ore_drops) : 2,2 en moyenne par bloc -> ~99 bruts pour 45 blocs (5 x 9).
     * Si seul le centre profitait de la Fortune : ~51. Seuil : 70.
     */
    @GameTest(template = "empty")
    public static void hammerFortuneOnAllNineBlocks(GameTestHelper h) {
        clearItems(h);
        ServerPlayer player = fakePlayer(h);
        ItemStack hammer = new ItemStack(ModItems.CRYSTALIUM_HAMMER.get());
        hammer.enchant(Enchantments.BLOCK_FORTUNE, 3);
        player.getInventory().selected = 0;
        player.getInventory().setItem(0, hammer);
        for (int round = 0; round < 5; round++) {
            hammerRound(h, player, ModBlocks.CRYSTALIUM_ORE.get().defaultBlockState());
        }
        int raw = countItems(h, ModItems.RAW_CRYSTALIUM.get());
        if (raw <= 70) h.fail("Fortune III sur 45 blocs : seulement " + raw + " Crystalium brut (attendu ~99)");
        h.succeed();
    }

    /** Toucher de soie : les 9 blocs tombent en minerai, aucun brut. Teste aussi un autre marteau (Nébulite). */
    @GameTest(template = "empty")
    public static void hammerSilkTouchOnAllNineBlocks(GameTestHelper h) {
        clearItems(h);
        ServerPlayer player = fakePlayer(h);
        ItemStack hammer = new ItemStack(ModItems.NEBULITE_HAMMER.get());
        hammer.enchant(Enchantments.SILK_TOUCH, 1);
        player.getInventory().selected = 0;
        player.getInventory().setItem(0, hammer);
        hammerRound(h, player, ModBlocks.CRYSTALIUM_ORE.get().defaultBlockState());
        int ores = countItems(h, ModItems.CRYSTALIUM_ORE.get());
        int raw = countItems(h, ModItems.RAW_CRYSTALIUM.get());
        if (ores != 9 || raw != 0) h.fail("Toucher de soie : " + ores + " minerais / " + raw + " bruts (attendu 9 / 0)");
        h.succeed();
    }

    /** Un marteau en Azurite (palier < diamant) ne casse pas le Crystalium (il faut du diamant minimum). */
    @GameTest(template = "empty")
    public static void azuriteHammerTooWeakForCrystalium(GameTestHelper h) {
        ItemStack hammer = new ItemStack(ModItems.AZURITE_HAMMER.get());
        if (hammer.isCorrectToolForDrops(ModBlocks.CRYSTALIUM_ORE.get().defaultBlockState()))
            h.fail("L'Azurite ne doit pas récolter le Crystalium");
        if (!hammer.isCorrectToolForDrops(Blocks.IRON_ORE.defaultBlockState())) h.fail("L'Azurite doit récolter le fer");
        if (hammer.getMaxDamage() != ModTiers.AZURITE.getUses() * 3) h.fail("Durabilité du marteau = 3x le palier");
        h.succeed();
    }

    /** Ordre des paliers demandé : fer < azurite < diamant < ignium < netherite < nébulite < crystalium. */
    @GameTest(template = "empty")
    public static void tierOrder(GameTestHelper h) {
        List<Tier> sorted = TierSortingRegistry.getSortedTiers();
        Tier[] expected = {Tiers.IRON, ModTiers.AZURITE, Tiers.DIAMOND, ModTiers.IGNIUM, Tiers.NETHERITE,
                ModTiers.NEBULITE, ModTiers.CRYSTALIUM, ModTiers.INFUSED};
        for (int i = 1; i < expected.length; i++) {
            if (sorted.indexOf(expected[i - 1]) >= sorted.indexOf(expected[i]))
                h.fail("Ordre des paliers incorrect autour de " + TierSortingRegistry.getName(expected[i]));
        }
        // armures : protection croissante, Nébulite = Crystalium
        for (ArmorItem.Type t : ArmorItem.Type.values()) {
            int az = ModArmorMaterials.AZURITE.getDefenseForType(t), ig = ModArmorMaterials.IGNIUM.getDefenseForType(t);
            if (az > ig || ig > ModArmorMaterials.NEBULITE.getDefenseForType(t)) h.fail("Protection non croissante : " + t);
        }
        h.succeed();
    }

    /** La Nébulite a exactement la durabilité et la protection du Crystalium. */
    @GameTest(template = "empty")
    public static void nebuliteEqualsCrystaliumStats(GameTestHelper h) {
        ModArmorMaterials n = ModArmorMaterials.NEBULITE, c = ModArmorMaterials.CRYSTALIUM;
        for (ArmorItem.Type t : ArmorItem.Type.values()) {
            if (n.getDefenseForType(t) != c.getDefenseForType(t) || n.getDurabilityForType(t) != c.getDurabilityForType(t))
                h.fail("Armure Nébulite != Crystalium pour " + t);
        }
        if (n.getToughness() != c.getToughness() || n.getKnockbackResistance() != c.getKnockbackResistance())
            h.fail("Robustesse / recul différents");
        if (ModTiers.NEBULITE.getUses() != ModTiers.CRYSTALIUM.getUses()
                || ModTiers.NEBULITE.getSpeed() != ModTiers.CRYSTALIUM.getSpeed()
                || ModTiers.NEBULITE.getAttackDamageBonus() != ModTiers.CRYSTALIUM.getAttackDamageBonus())
            h.fail("Outils Nébulite != Crystalium");
        h.succeed();
    }

    /** Bonus : set Crystalium = célérité ; set Nébulite = rien sauf le casque (vision nocturne) ; set Ignium = feu. */
    @GameTest(template = "empty")
    public static void armorBonuses(GameTestHelper h) {
        ServerPlayer p = fakePlayer(h);
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.NEBULITE_HELMET.get()));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.NEBULITE_CHESTPLATE.get()));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.NEBULITE_LEGGINGS.get()));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.NEBULITE_BOOTS.get()));
        ArmorHandler.apply(p);
        if (!p.hasEffect(MobEffects.NIGHT_VISION)) h.fail("Casque en Nébulite : pas de vision nocturne");
        if (p.hasEffect(MobEffects.DIG_SPEED) || p.hasEffect(MobEffects.MOVEMENT_SPEED)) h.fail("La Nébulite ne doit pas donner les effets du Crystalium");

        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.CRYSTALIUM_HELMET.get()));
        ArmorHandler.apply(p);
        if (p.hasEffect(MobEffects.NIGHT_VISION)) h.fail("Vision nocturne pas retirée après avoir enlevé le casque");

        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
            p.setItemSlot(s, new ItemStack(switch (s) {
                case CHEST -> ModItems.CRYSTALIUM_CHESTPLATE.get();
                case LEGS -> ModItems.CRYSTALIUM_LEGGINGS.get();
                default -> ModItems.CRYSTALIUM_BOOTS.get();
            }));
        ArmorHandler.apply(p);
        if (!p.hasEffect(MobEffects.DIG_SPEED)) h.fail("Set Crystalium : pas de célérité");

        p.removeAllEffects();
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.IGNIUM_HELMET.get()));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.IGNIUM_CHESTPLATE.get()));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.IGNIUM_LEGGINGS.get()));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.IGNIUM_BOOTS.get()));
        ArmorHandler.apply(p);
        if (!p.hasEffect(MobEffects.FIRE_RESISTANCE)) h.fail("Set Ignium : pas de résistance au feu");
        h.succeed();
    }

    /** Bush mûr : une récolte = 3 XP, puis il redevient jeune ; une deuxième récolte immédiate ne donne rien. */
    @GameTest(template = "empty")
    public static void xpBushHarvestOnce(GameTestHelper h) {
        clearItems(h);
        BlockPos rel = new BlockPos(2, 2, 2);
        h.setBlock(rel.below(), Blocks.STONE);
        h.setBlock(rel, ModBlocks.XP_BUSH.get().defaultBlockState().setValue(XpBushBlock.AGE, XpBushBlock.MAX_AGE));
        ServerLevel level = h.getLevel();
        BlockPos abs = h.absolutePos(rel);
        if (!XpBushBlock.harvest(level, abs, null)) h.fail("Première récolte refusée");
        if (XpBushBlock.harvest(level, abs, null)) h.fail("Double récolte acceptée");
        h.assertBlockState(rel, s -> s.is(ModBlocks.XP_BUSH.get()) && s.getValue(XpBushBlock.AGE) == 0, () -> "Le bush doit redevenir jeune");
        int xp = 0;
        for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, new AABB(abs).inflate(3))) xp += orb.getValue();
        if (xp != Config.XP_BUSH_XP.get()) h.fail("XP donnée : " + xp + " (attendu " + Config.XP_BUSH_XP.get() + ")");
        if (Config.XP_BUSH_XP.get() != 3) h.fail("Valeur par défaut : 60 % de 5 XP = 3");
        h.succeed();
    }

    /**
     * Pousse dans le noir complet, sur de l'obsidienne : 3 étapes, ~17,5 random ticks en moyenne
     * (= patate en conditions optimales : 21 random ticks, accélérée de 20 %).
     */
    @GameTest(template = "empty")
    public static void xpBushGrowthRate(GameTestHelper h) {
        BlockPos rel = new BlockPos(4, 2, 4);
        h.setBlock(rel.below(), Blocks.OBSIDIAN);
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++)
                if (dx != 0 || dz != 0) {
                    h.setBlock(rel.offset(dx, 0, dz), Blocks.STONE);
                }
        h.setBlock(rel.above(), Blocks.STONE); // plafond : obscurité
        ServerLevel level = h.getLevel();
        BlockPos abs = h.absolutePos(rel);
        int trials = 300, total = 0;
        for (int t = 0; t < trials; t++) {
            level.setBlock(abs, ModBlocks.XP_BUSH.get().defaultBlockState(), 2);
            int ticks = 0;
            while (level.getBlockState(abs).getValue(XpBushBlock.AGE) < XpBushBlock.MAX_AGE) {
                BlockState s = level.getBlockState(abs);
                s.randomTick(level, abs, level.random);
                if (++ticks > 2000) h.fail("Le bush ne pousse pas");
            }
            total += ticks;
        }
        double mean = total / (double) trials;
        if (mean < 14.5 || mean > 20.5) h.fail(String.format("Moyenne %.2f random ticks (attendu ~17,5)", mean));
        h.succeed();
    }

    /** Pousse sur n'importe quel bloc (même de la terre labourée de village), pas sur l'air ni sur un autre bush. */
    @GameTest(template = "empty")
    public static void xpBushSurvival(GameTestHelper h) {
        clearItems(h);
        BlockState bush = ModBlocks.XP_BUSH.get().defaultBlockState();
        ServerLevel level = h.getLevel();
        h.setBlock(new BlockPos(1, 1, 1), Blocks.FARMLAND);
        if (!bush.canSurvive(level, h.absolutePos(new BlockPos(1, 2, 1)))) h.fail("Doit survivre sur de la terre labourée");
        h.setBlock(new BlockPos(3, 1, 1), Blocks.GLASS);
        if (!bush.canSurvive(level, h.absolutePos(new BlockPos(3, 2, 1)))) h.fail("Doit survivre sur du verre");
        if (bush.canSurvive(level, h.absolutePos(new BlockPos(5, 5, 5)))) h.fail("Ne doit pas survivre dans l'air");

        // casser le support : le bush tombe en 1 seul item
        h.setBlock(new BlockPos(5, 1, 5), Blocks.DIRT);
        h.setBlock(new BlockPos(5, 2, 5), bush.setValue(XpBushBlock.AGE, 2));
        level.destroyBlock(h.absolutePos(new BlockPos(5, 1, 5)), false);
        h.assertBlockPresent(Blocks.AIR, new BlockPos(5, 2, 5));
        int drops = countItems(h, ModItems.XP_BUSH.get());
        if (drops != 1) h.fail("Support cassé : " + drops + " bush(s) au lieu de 1");
        h.succeed();
    }

    /** X-block : révèle un minerai proche, se programme pour disparaître, et ne drop RIEN quand on le casse. */
    @GameTest(template = "empty")
    public static void xBlockRevealsAndDropsNothing(GameTestHelper h) {
        clearItems(h);
        ServerLevel level = h.getLevel();
        BlockPos x = new BlockPos(4, 2, 4);
        h.setBlock(new BlockPos(6, 1, 6), Blocks.DIAMOND_ORE);
        h.setBlock(new BlockPos(2, 1, 6), Blocks.CHEST);
        h.setBlock(x, ModBlocks.X_BLOCK.get());
        BlockPos absX = h.absolutePos(x);
        if (!level.getBlockTicks().hasScheduledTick(absX, ModBlocks.X_BLOCK.get())) h.fail("Désintégration non programmée");

        List<BlockPos> found = new ArrayList<>();
        XBlock.scan(level, absX, 6, found, new ArrayList<>());
        if (!found.contains(h.absolutePos(new BlockPos(6, 1, 6)))) h.fail("Le minerai de diamant n'est pas révélé");
        if (found.contains(h.absolutePos(new BlockPos(2, 1, 6)))) h.fail("Un coffre ne doit JAMAIS être révélé");

        ServerPlayer player = fakePlayer(h);
        player.getInventory().selected = 0;
        player.getInventory().setItem(0, new ItemStack(Items.DIAMOND_PICKAXE));
        player.gameMode.destroyBlock(absX);
        h.assertBlockPresent(Blocks.AIR, x);
        if (countItems(h, ModItems.X_BLOCK.get()) != 0) h.fail("Le X-block cassé ne doit rien rendre");
        h.succeed();
    }

    /**
     * Ascenseur : monte sur le suivant, refuse une destination bouchée, descend.
     * (Le FakePlayer de Forge ignore les téléportations : on vérifie la destination calculée et on déplace
     * le joueur nous-mêmes entre deux essais.)
     */
    @GameTest(template = "empty")
    public static void elevatorTeleports(GameTestHelper h) {
        h.setBlock(new BlockPos(4, 1, 4), ModBlocks.ELEVATOR.get());
        h.setBlock(new BlockPos(4, 5, 4), ModBlocks.ELEVATOR.get());
        ServerLevel level = h.getLevel();
        BlockPos bottom = h.absolutePos(new BlockPos(4, 1, 4)), top = h.absolutePos(new BlockPos(4, 5, 4));
        if (!top.equals(ElevatorHandler.findTarget(level, bottom, true))) h.fail("Montée : mauvaise destination");
        if (!bottom.equals(ElevatorHandler.findTarget(level, top, false))) h.fail("Descente : mauvaise destination");
        if (ElevatorHandler.findTarget(level, top, true) != null) h.fail("Rien au-dessus : aucune destination attendue");

        ServerPlayer player = fakePlayer(h);
        Vec3 feet = Vec3.atBottomCenterOf(bottom.above());
        player.moveTo(feet.x, feet.y, feet.z);
        if (!ElevatorHandler.tryMove(player, true)) h.fail("Montée refusée");
        if (ElevatorHandler.tryMove(player, true)) h.fail("Cooldown ignoré");

        // destination bouchée : on ne se téléporte jamais dans un bloc plein
        h.setBlock(new BlockPos(4, 6, 4), Blocks.STONE);
        if (ElevatorHandler.findTarget(level, bottom, true) != null) h.fail("Destination bouchée acceptée");
        h.runAfterDelay(10, () -> {
            if (ElevatorHandler.tryMove(player, true)) h.fail("Téléporté dans un bloc plein !");
            h.succeed();
        });
    }

    /** Livres de départ : donnés une seule fois. */
    @GameTest(template = "empty")
    public static void starterBooksGivenOnce(GameTestHelper h) {
        ServerPlayer player = fakePlayer(h);
        player.getInventory().clearContent();
        if (!StarterBooks.giveIfNeeded(player)) h.fail("Premier don refusé");
        if (StarterBooks.giveIfNeeded(player)) h.fail("Livres donnés deux fois");
        int books = 0, guides = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(Items.WRITTEN_BOOK)) books += s.getCount();
            if (s.is(ModItems.RECIPE_BOOK.get())) guides += s.getCount();
        }
        if (books != 1 || guides != 1) h.fail("Livres : " + books + " intro / " + guides + " recettes");
        h.succeed();
    }

    /** Le livre de recettes voit les recettes de toutes les machines et de l'établi. */
    @GameTest(template = "empty")
    public static void recipeBookCollectsEverything(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var data = RecipeBookData.collect(level.getRecipeManager(), level.registryAccess());
        Item[] mustHave = {ModItems.CRYSTALIUM_HAMMER.get(), ModItems.NEBULITE_HAMMER.get(), ModItems.NEBULITE_INGOT.get(),
                ModItems.CRYSTALIUM_DUST.get(), ModItems.INFUSED_CRYSTALIUM_INGOT.get(), ModItems.X_BLOCK.get(),
                ModItems.AZURITE_HELMET.get(), ModItems.IGNIUM_CRYSTAL.get()};
        for (Item item : mustHave) if (!data.containsKey(item)) h.fail("Recette manquante dans le livre : " + item);
        java.util.EnumSet<RecipeBookData.Kind> kinds = java.util.EnumSet.noneOf(RecipeBookData.Kind.class);
        data.values().forEach(l -> l.forEach(e -> kinds.add(e.kind())));
        if (kinds.size() != RecipeBookData.Kind.values().length) h.fail("Types de recettes manquants : " + kinds);
        h.succeed();
    }

    /** Bâton de soin : le second clic pendant le cooldown ne fait rien (ni effet, ni usure). */
    @GameTest(template = "empty")
    public static void effectStickCooldown(GameTestHelper h) {
        ServerPlayer player = fakePlayer(h);
        ItemStack stick = new ItemStack(ModItems.SPEED_STICK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stick);
        stick.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        if (!player.hasEffect(MobEffects.MOVEMENT_SPEED)) h.fail("Pas d'effet");
        int damage = stick.getDamageValue();
        player.removeAllEffects();
        stick.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        if (player.hasEffect(MobEffects.MOVEMENT_SPEED) || stick.getDamageValue() != damage) h.fail("Cooldown ignoré");
        h.succeed();
    }

    /** Détecteur : poser des coffres fait monter le pourcentage. */
    @GameTest(template = "empty")
    public static void baseDetectorSeesContainers(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos c = h.absolutePos(new BlockPos(4, 1, 4));
        int before = BaseDetectorItem.percent(level, c.getX() >> 4, c.getZ() >> 4);
        for (int i = 0; i < 6; i++) h.setBlock(new BlockPos(1 + i, 1, 7), Blocks.CHEST);
        int after = BaseDetectorItem.percent(level, c.getX() >> 4, c.getZ() >> 4);
        if (before < 100 && after <= before) h.fail("Pourcentage inchangé : " + before + " -> " + after);
        h.succeed();
    }

    /** Deltaplane : la descente lente annule la chute, la chute rapide non (client modifié). */
    @GameTest(template = "empty")
    public static void gliderOnlyForgivesSlowDescent(GameTestHelper h) {
        ServerPlayer player = fakePlayer(h);
        player.fallDistance = 10.0F;
        GliderHandler.serverGlideTick(player, -1.2D);
        if (player.fallDistance != 10.0F) h.fail("Chute rapide pardonnée");
        GliderHandler.serverGlideTick(player, -0.08D);
        if (player.fallDistance != 0.0F) h.fail("Descente lente non pardonnée");
        h.succeed();
    }

    /** La génération est bien enregistrée, et les fermes de village contiennent la règle du bush d'XP. */
    @GameTest(template = "empty")
    public static void worldgenRegistered(GameTestHelper h) {
        var access = h.getLevel().registryAccess();
        var placed = access.registryOrThrow(Registries.PLACED_FEATURE);
        for (String id : new String[]{"crystalium_ore_deep", "crystalium_ore_upper", "azurite_ore", "ignium_ore",
                "nebulite_ore", "nether_ignium_ore", "end_nebulite_ore", "xp_bush_patch"}) {
            if (!placed.containsKey(new ResourceLocation(CrystaliumMod.MODID, id))) h.fail("Placed feature absente : " + id);
        }
        var lists = access.registryOrThrow(Registries.PROCESSOR_LIST);
        for (String farm : new String[]{"farm_plains", "farm_savanna", "farm_snowy", "farm_taiga", "farm_desert"}) {
            StructureProcessorList list = lists.get(new ResourceLocation("minecraft", farm));
            if (list == null) h.fail("Processor list absente : " + farm);
            StringBuilder json = new StringBuilder();
            for (StructureProcessor p : list.list()) {
                json.append(StructureProcessorType.SINGLE_CODEC.encodeStart(JsonOps.INSTANCE, p).result().map(Object::toString).orElse(""));
            }
            if (!json.toString().contains("crystalium:xp_bush")) h.fail(farm + " ne contient pas le bush d'XP");
            if (!json.toString().contains("minecraft:wheat")) h.fail(farm + " a perdu ses règles vanilla");
        }
        h.succeed();
    }
}
