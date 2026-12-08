package fr.crystalium.gametest;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.block.ReinforcedObsidianBlock;
import fr.crystalium.blockentity.CrusherBlockEntity;
import fr.crystalium.entity.PrimedCrystaliumTnt;
import fr.crystalium.menu.BackpackMenu;
import fr.crystalium.menu.CrusherMenu;
import fr.crystalium.registry.ModBlocks;
import fr.crystalium.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.mojang.authlib.GameProfile;
import net.minecraft.world.level.GameType;
import net.minecraftforge.common.util.FakePlayerFactory;
import java.util.UUID;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Tests automatisés des scénarios de duplication. Lancer : ./gradlew runGameTestServer
 * (ne sont chargés que si forge.enabledGameTestNamespaces contient "crystalium").
 */
@GameTestHolder(CrystaliumMod.MODID)
@PrefixGameTestTemplate(false)
public class AntiDupeGameTests {

    /** makeMockServerPlayerInLevel est cassé sous Forge 1.20.1 (canal réseau nul) : on utilise un FakePlayer. */
    private static ServerPlayer fakePlayer(GameTestHelper h) {
        ServerPlayer p = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "crystalium_test"));
        p.setGameMode(GameType.SURVIVAL);
        Vec3 c = Vec3.atCenterOf(h.absolutePos(new BlockPos(1, 1, 1)));
        p.moveTo(c.x, c.y, c.z, 0.0F, 0.0F);
        return p;
    }

    private static int countInWorld(GameTestHelper h, net.minecraft.world.item.Item item) {
        AABB box = new AABB(h.absolutePos(BlockPos.ZERO)).inflate(16);
        int n = 0;
        for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, box)) {
            if (e.getItem().is(item)) n += e.getItem().getCount();
        }
        return n;
    }

    private static int countBackpackItems(ItemStack backpack, net.minecraft.world.item.Item item) {
        if (!backpack.hasTag()) return 0;
        int n = 0;
        var list = backpack.getTag().getList("Items", 10);
        for (int i = 0; i < list.size(); i++) {
            ItemStack s = ItemStack.of(list.getCompound(i));
            if (s.is(item)) n += s.getCount();
        }
        return n;
    }

    /** Sacoche ouverte + paquet DROP_ITEM (client modifié) : le menu doit se fermer, pas de copie. */
    @GameTest(template = "empty")
    public static void backpackDropWhileOpen(GameTestHelper h) {
        ServerPlayer player = fakePlayer(h);
        player.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(1, 1, 1))));
        ItemStack backpack = new ItemStack(ModItems.CRYSTALIUM_BACKPACK.get());
        player.getInventory().selected = 0;
        player.getInventory().setItem(0, backpack);

        BackpackMenu menu = new BackpackMenu(1, player.getInventory(), backpack, 0);
        player.containerMenu = menu;
        menu.getSlot(0).set(new ItemStack(Items.DIAMOND, 64));
        if (countBackpackItems(backpack, Items.DIAMOND) != 64) h.fail("La sacoche n'a pas sauvegardé son contenu");

        // Ce que fait le serveur à la réception d'un DROP_ITEM (touche Q) :
        ItemStack dropped = player.getInventory().removeFromSelected(true);
        player.drop(dropped, false, true);

        if (menu.stillValid(player)) h.fail("DUPE : le menu reste valide après le drop de la sacoche");
        // Tentative de récupérer les diamants depuis le menu "fantôme"
        menu.clicked(0, 0, ClickType.PICKUP, player);
        if (!menu.getCarried().isEmpty()) h.fail("DUPE : diamants récupérés depuis une sacoche droppée");
        if (countBackpackItems(dropped, Items.DIAMOND) != 64) h.fail("La sacoche droppée a perdu son contenu");
        h.succeed();
    }

    /** Clic / touche numérique sur l'emplacement de la sacoche ouverte : refusé. */
    @GameTest(template = "empty")
    public static void backpackLockedSlot(GameTestHelper h) {
        ServerPlayer player = fakePlayer(h);
        ItemStack backpack = new ItemStack(ModItems.CRYSTALIUM_BACKPACK.get());
        player.getInventory().selected = 3;
        player.getInventory().setItem(3, backpack);
        BackpackMenu menu = new BackpackMenu(1, player.getInventory(), backpack, 3);
        player.containerMenu = menu;

        menu.clicked(menu.getLockedMenuIndex(), 0, ClickType.PICKUP, player);
        if (!menu.getCarried().isEmpty()) h.fail("La sacoche a pu être prise en main dans son propre menu");
        menu.clicked(0, 3, ClickType.SWAP, player); // touche "4" sur un slot de la sacoche
        if (player.getInventory().getItem(3) != backpack) h.fail("La sacoche a été déplacée par touche numérique");
        menu.clicked(menu.getLockedMenuIndex(), 0, ClickType.QUICK_MOVE, player);
        if (player.getInventory().getItem(3) != backpack) h.fail("La sacoche a été déplacée par shift-clic");
        menu.clicked(menu.getLockedMenuIndex(), 1, ClickType.THROW, player);
        if (player.getInventory().getItem(3) != backpack) h.fail("La sacoche a été jetée depuis son propre menu");

        if (BackpackMenu.canStore(new ItemStack(ModItems.CRYSTALIUM_BACKPACK.get()))) h.fail("Sacoche dans sacoche autorisée");
        if (BackpackMenu.canStore(new ItemStack(Items.SHULKER_BOX))) h.fail("Shulker dans sacoche autorisée");
        ItemStack nbtChest = new ItemStack(Items.CHEST);
        nbtChest.getOrCreateTagElement("BlockEntityTag");
        if (BackpackMenu.canStore(nbtChest)) h.fail("Coffre avec NBT dans sacoche autorisé");
        h.succeed();
    }

    /** Changement de slot de hotbar pendant l'ouverture (paquet SetCarriedItem) : menu invalide. */
    @GameTest(template = "empty")
    public static void backpackHotbarSwitch(GameTestHelper h) {
        ServerPlayer player = fakePlayer(h);
        ItemStack backpack = new ItemStack(ModItems.CRYSTALIUM_BACKPACK.get());
        player.getInventory().selected = 0;
        player.getInventory().setItem(0, backpack);
        BackpackMenu menu = new BackpackMenu(1, player.getInventory(), backpack, 0);
        player.getInventory().selected = 1;
        if (menu.stillValid(player)) h.fail("Menu valide alors que la sacoche n'est plus en main");
        h.succeed();
    }

    /**
     * Broyeur : menu ouvert, la machine est cassée puis reposée au même endroit dans le même tick.
     * Le menu ne doit pas permettre de récupérer les items déjà droppés.
     */
    @GameTest(template = "empty")
    public static void crusherBreakAndReplace(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 1, 2);
        h.setBlock(rel, ModBlocks.CRUSHER.get());
        CrusherBlockEntity be = (CrusherBlockEntity) h.getBlockEntity(rel);
        be.getItems().setStackInSlot(CrusherBlockEntity.SLOT_OUTPUT, new ItemStack(ModItems.CRYSTALIUM_DUST.get(), 32));

        ServerPlayer player = fakePlayer(h);
        player.setPos(Vec3.atCenterOf(h.absolutePos(rel.above())));
        CrusherMenu menu = new CrusherMenu(1, player.getInventory(), be);
        player.containerMenu = menu;
        if (!menu.stillValid(player)) h.fail("Le menu devrait être valide au départ");

        ServerLevel level = h.getLevel();
        level.destroyBlock(h.absolutePos(rel), true);
        h.setBlock(rel, ModBlocks.CRUSHER.get());

        if (menu.stillValid(player)) h.fail("DUPE : menu toujours valide sur une NOUVELLE machine");
        if (!be.getItems().getStackInSlot(CrusherBlockEntity.SLOT_OUTPUT).isEmpty())
            h.fail("DUPE : l'ancien inventaire n'a pas été vidé après le drop");
        int dropped = countInWorld(h, ModItems.CRYSTALIUM_DUST.get());
        if (dropped != 32) h.fail("Attendu 32 poudres au sol, trouvé " + dropped);
        h.succeed();
    }

    /** Broyeur : 1 brut + charbon -> 2 poudres, l'entrée est bien consommée. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void crusherProcesses(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 1, 2);
        h.setBlock(rel, ModBlocks.CRUSHER.get());
        CrusherBlockEntity be = (CrusherBlockEntity) h.getBlockEntity(rel);
        be.getItems().setStackInSlot(CrusherBlockEntity.SLOT_INPUT, new ItemStack(ModItems.RAW_CRYSTALIUM.get(), 1));
        be.getItems().setStackInSlot(CrusherBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 1));
        // la sortie ne doit pas accepter d'insertion externe
        ItemStack rejected = be.getItems().insertItem(CrusherBlockEntity.SLOT_OUTPUT, new ItemStack(Items.DIRT), false);
        if (rejected.isEmpty()) h.fail("La sortie accepte des insertions externes");
        h.succeedWhen(() -> {
            ItemStack out = be.getItems().getStackInSlot(CrusherBlockEntity.SLOT_OUTPUT);
            if (out.getCount() != 2 || !out.is(ModItems.CRYSTALIUM_DUST.get())) h.fail("Pas encore 2 poudres");
            if (!be.getItems().getStackInSlot(CrusherBlockEntity.SLOT_INPUT).isEmpty()) h.fail("Entrée non consommée");
        });
    }

    /** Raid : une TNT vanilla abîme l'obsidienne renforcée d'1 cran, la TNT Crystalium de 2. */
    @GameTest(template = "empty")
    public static void reinforcedObsidianTakesHits(GameTestHelper h) {
        BlockPos a = new BlockPos(1, 1, 4);
        BlockPos b = new BlockPos(7, 1, 4);
        h.setBlock(a, ModBlocks.REINFORCED_OBSIDIAN.get());
        h.setBlock(b, ModBlocks.REINFORCED_OBSIDIAN.get());
        ServerLevel level = h.getLevel();

        Vec3 ea = Vec3.atCenterOf(h.absolutePos(a.east()));
        level.explode(null, ea.x, ea.y, ea.z, 4.0F, Level.ExplosionInteraction.TNT);
        h.assertBlockState(a, s -> s.is(ModBlocks.REINFORCED_OBSIDIAN.get()) && s.getValue(ReinforcedObsidianBlock.CRACKS) == 1,
                () -> "TNT vanilla : attendu 1 fissure");

        PrimedCrystaliumTnt tnt = PrimedCrystaliumTnt.create(level, 0, 0, 0, null);
        Vec3 eb = Vec3.atCenterOf(h.absolutePos(b.west()));
        level.explode(tnt, eb.x, eb.y, eb.z, PrimedCrystaliumTnt.POWER, Level.ExplosionInteraction.TNT);
        h.assertBlockState(b, s -> s.is(ModBlocks.REINFORCED_OBSIDIAN.get()) && s.getValue(ReinforcedObsidianBlock.CRACKS) == 2,
                () -> "TNT Crystalium : attendu 2 fissures");

        // 2 TNT Crystalium de plus : détruite, sans drop
        level.explode(tnt, eb.x, eb.y, eb.z, PrimedCrystaliumTnt.POWER, Level.ExplosionInteraction.TNT);
        h.assertBlockState(b, s -> s.isAir(), () -> "Devrait être détruite au 4e point de dégât");
        List<ItemEntity> drops = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(b)).inflate(3),
                e -> e.getItem().is(ModItems.REINFORCED_OBSIDIAN.get()));
        if (!drops.isEmpty()) h.fail("L'obsidienne détruite en raid ne doit rien dropper");
        h.succeed();
    }

    /** Une TNT qui explose dans l'eau (canon à eau) ne doit pas abîmer l'obsidienne. */
    @GameTest(template = "empty")
    public static void waterExplosionDoesNothing(GameTestHelper h) {
        BlockPos o = new BlockPos(4, 1, 4);
        h.setBlock(o, ModBlocks.REINFORCED_OBSIDIAN.get());
        h.setBlock(o.east(), Blocks.WATER);
        Vec3 e = Vec3.atCenterOf(h.absolutePos(o.east()));
        h.getLevel().explode(null, e.x, e.y, e.z, 4.0F, Level.ExplosionInteraction.TNT);
        h.assertBlockState(o, s -> s.is(ModBlocks.REINFORCED_OBSIDIAN.get()) && s.getValue(ReinforcedObsidianBlock.CRACKS) == 0,
                () -> "Une explosion dans l'eau a abîmé l'obsidienne");
        h.succeed();
    }

    /** Marteau : casse le 3x3 de pierre, mais jamais l'obsidienne ni un coffre (block entity). */
    @GameTest(template = "empty")
    public static void hammerRespectsRules(GameTestHelper h) {
        // mur vertical en x/y, à z = 4
        for (int x = 3; x <= 5; x++)
            for (int y = 1; y <= 3; y++)
                h.setBlock(new BlockPos(x, y, 4), Blocks.STONE);
        h.setBlock(new BlockPos(3, 3, 4), Blocks.OBSIDIAN);
        h.setBlock(new BlockPos(5, 3, 4), Blocks.CHEST);

        ServerPlayer player = fakePlayer(h);
        Vec3 eye = Vec3.atCenterOf(h.absolutePos(new BlockPos(4, 2, 2)));
        player.moveTo(eye.x, eye.y - player.getEyeHeight(), eye.z, 0.0F, 0.0F); // regarde vers +Z
        player.getInventory().selected = 0;
        player.getInventory().setItem(0, new ItemStack(ModItems.CRYSTALIUM_HAMMER.get()));

        player.gameMode.destroyBlock(h.absolutePos(new BlockPos(4, 2, 4)));

        for (int x = 3; x <= 5; x++)
            for (int y = 1; y <= 3; y++) {
                BlockPos p = new BlockPos(x, y, 4);
                if (x == 3 && y == 3) h.assertBlockPresent(Blocks.OBSIDIAN, p);
                else if (x == 5 && y == 3) h.assertBlockPresent(Blocks.CHEST, p);
                else h.assertBlockPresent(Blocks.AIR, p);
            }
        h.succeed();
    }

    /** Le cooldown de la pomme est bien posé côté serveur. */
    @GameTest(template = "empty")
    public static void appleCooldown(GameTestHelper h) {
        ServerPlayer player = fakePlayer(h);
        ItemStack apple = new ItemStack(ModItems.CRYSTALIUM_APPLE.get(), 2);
        apple.finishUsingItem(h.getLevel(), player);
        if (!player.getCooldowns().isOnCooldown(ModItems.CRYSTALIUM_APPLE.get())) h.fail("Pas de cooldown");
        h.succeed();
    }
}
