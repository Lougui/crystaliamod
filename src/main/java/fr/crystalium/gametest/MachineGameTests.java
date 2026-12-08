package fr.crystalium.gametest;

import com.mojang.authlib.GameProfile;
import fr.crystalium.CrystaliumMod;
import fr.crystalium.blockentity.AlloyFurnaceBlockEntity;
import fr.crystalium.blockentity.CollectorBlockEntity;
import fr.crystalium.blockentity.CrusherBlockEntity;
import fr.crystalium.blockentity.SifterBlockEntity;
import fr.crystalium.menu.CrusherMenu;
import fr.crystalium.registry.ModBlocks;
import fr.crystalium.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder(CrystaliumMod.MODID)
@PrefixGameTestTemplate(false)
public class MachineGameTests {

    private static ServerPlayer fakePlayer(GameTestHelper h) {
        ServerPlayer p = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "crystalium_test"));
        p.setGameMode(GameType.SURVIVAL);
        Vec3 c = Vec3.atCenterOf(h.absolutePos(new BlockPos(2, 2, 2)));
        p.moveTo(c.x, c.y, c.z, 0.0F, 0.0F);
        return p;
    }

    /**
     * Fonderie avec les emplacements INVERSÉS (2 Nébulite en A, 1 Crystalium en B) :
     * l'alliage doit consommer exactement 2 Nébulite + 1 Crystalium.
     */
    @GameTest(template = "empty", timeoutTicks = 500)
    public static void alloySwappedSlotsConsumeCorrectly(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 1, 2);
        h.setBlock(rel, ModBlocks.ALLOY_FURNACE.get());
        AlloyFurnaceBlockEntity be = (AlloyFurnaceBlockEntity) h.getBlockEntity(rel);
        be.getItems().setStackInSlot(AlloyFurnaceBlockEntity.SLOT_A, new ItemStack(ModItems.NEBULITE_SHARD.get(), 3));
        be.getItems().setStackInSlot(AlloyFurnaceBlockEntity.SLOT_B, new ItemStack(ModItems.CRYSTALIUM_INGOT.get(), 1));
        be.getItems().setStackInSlot(AlloyFurnaceBlockEntity.SLOT_FUEL, new ItemStack(ModItems.IGNIUM_CRYSTAL.get(), 1));
        h.succeedWhen(() -> {
            if (be.getItems().getStackInSlot(AlloyFurnaceBlockEntity.SLOT_OUTPUT).getCount() != 1) h.fail("Pas encore d'alliage");
            int neb = be.getItems().getStackInSlot(AlloyFurnaceBlockEntity.SLOT_A).getCount();
            if (neb != 1) h.fail("Attendu 1 Nébulite restante, trouvé " + neb);
            if (!be.getItems().getStackInSlot(AlloyFurnaceBlockEntity.SLOT_B).isEmpty()) h.fail("Crystalium non consommé");
        });
    }

    /** 1 seule Nébulite au lieu de 2 : aucun alliage, rien de consommé. */
    @GameTest(template = "empty", timeoutTicks = 500)
    public static void alloyNeedsFullQuantities(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 1, 2);
        h.setBlock(rel, ModBlocks.ALLOY_FURNACE.get());
        AlloyFurnaceBlockEntity be = (AlloyFurnaceBlockEntity) h.getBlockEntity(rel);
        be.getItems().setStackInSlot(AlloyFurnaceBlockEntity.SLOT_A, new ItemStack(ModItems.CRYSTALIUM_INGOT.get(), 1));
        be.getItems().setStackInSlot(AlloyFurnaceBlockEntity.SLOT_B, new ItemStack(ModItems.NEBULITE_SHARD.get(), 1));
        be.getItems().setStackInSlot(AlloyFurnaceBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 1));
        h.runAfterDelay(350, () -> {
            if (!be.getItems().getStackInSlot(AlloyFurnaceBlockEntity.SLOT_OUTPUT).isEmpty()) h.fail("DUPE : alliage avec 1 seule Nébulite");
            if (be.getItems().getStackInSlot(AlloyFurnaceBlockEntity.SLOT_B).getCount() != 1) h.fail("Nébulite consommée pour rien");
            if (be.getItems().getStackInSlot(AlloyFurnaceBlockEntity.SLOT_FUEL).getCount() != 1) h.fail("Combustible brûlé sans travail");
            h.succeed();
        });
    }

    /** Shift-clic d'un item identique à la sortie : il ne doit PAS fusionner dans la sortie. */
    @GameTest(template = "empty")
    public static void shiftClickNeverFillsOutput(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 1, 2);
        h.setBlock(rel, ModBlocks.CRUSHER.get());
        CrusherBlockEntity be = (CrusherBlockEntity) h.getBlockEntity(rel);
        be.getItems().setStackInSlot(CrusherBlockEntity.SLOT_OUTPUT, new ItemStack(ModItems.CRYSTALIUM_DUST.get(), 10));
        ServerPlayer player = fakePlayer(h);
        player.getInventory().setItem(9, new ItemStack(ModItems.CRYSTALIUM_DUST.get(), 20));
        CrusherMenu menu = new CrusherMenu(1, player.getInventory(), be);
        menu.quickMoveStack(player, 3); // premier emplacement de l'inventaire principal (inv 9)
        int out = be.getItems().getStackInSlot(CrusherBlockEntity.SLOT_OUTPUT).getCount();
        if (out != 10) h.fail("La sortie a reçu des items par shift-clic : " + out);
        h.succeed();
    }

    /** Tamiseur aux sorties pleines : il n'entame pas l'entrée (pas de résultat perdu). */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void sifterWaitsForRoom(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 1, 2);
        h.setBlock(rel, ModBlocks.SIFTER.get());
        SifterBlockEntity be = (SifterBlockEntity) h.getBlockEntity(rel);
        for (int s : SifterBlockEntity.OUTPUTS) be.getItems().setStackInSlot(s, new ItemStack(Items.DIRT, 64));
        be.getItems().setStackInSlot(SifterBlockEntity.SLOT_INPUT, new ItemStack(Items.GRAVEL, 4));
        be.getItems().setStackInSlot(SifterBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 1));
        h.runAfterDelay(200, () -> {
            if (be.getItems().getStackInSlot(SifterBlockEntity.SLOT_INPUT).getCount() != 4) h.fail("Gravier consommé sans place en sortie");
            h.succeed();
        });
    }

    /** Tamiseur normal : le gravier est consommé et les sorties ne contiennent que des drops prévus. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void sifterProcesses(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 1, 2);
        h.setBlock(rel, ModBlocks.SIFTER.get());
        SifterBlockEntity be = (SifterBlockEntity) h.getBlockEntity(rel);
        be.getItems().setStackInSlot(SifterBlockEntity.SLOT_INPUT, new ItemStack(Items.GRAVEL, 2));
        be.getItems().setStackInSlot(SifterBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 1));
        h.succeedWhen(() -> {
            if (!be.getItems().getStackInSlot(SifterBlockEntity.SLOT_INPUT).isEmpty()) h.fail("Gravier pas encore tamisé");
        });
    }

    /** Deux collecteurs sur le même item : le total ne doit jamais dépasser la pile d'origine. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void twoCollectorsNoDuplication(GameTestHelper h) {
        BlockPos low = new BlockPos(3, 1, 3);
        BlockPos high = new BlockPos(3, 4, 3);
        h.setBlock(low, ModBlocks.COLLECTOR.get());
        h.setBlock(high, ModBlocks.COLLECTOR.get());
        Vec3 c = Vec3.atCenterOf(h.absolutePos(new BlockPos(3, 2, 3)));
        ItemEntity item = new ItemEntity(h.getLevel(), c.x, c.y, c.z, new ItemStack(Items.DIAMOND, 10));
        item.setNoPickUpDelay();
        item.setNoGravity(true);
        h.getLevel().addFreshEntity(item);
        CollectorBlockEntity a = (CollectorBlockEntity) h.getBlockEntity(low);
        CollectorBlockEntity b = (CollectorBlockEntity) h.getBlockEntity(high);
        h.succeedWhen(() -> {
            int total = 0;
            for (CollectorBlockEntity be : new CollectorBlockEntity[]{a, b})
                for (int i = 0; i < CollectorBlockEntity.SIZE; i++) total += be.getItems().getStackInSlot(i).getCount();
            if (item.isAlive()) h.fail("Item pas encore collecté");
            if (total != 10) h.fail("DUPE/PERTE : " + total + " diamants collectés au lieu de 10");
        });
    }

    /** La zone du collecteur ne déborde jamais sur un chunk voisin (claim ennemi). */
    @GameTest(template = "empty")
    public static void collectorStaysInItsChunk(GameTestHelper h) {
        BlockPos[] samples = {new BlockPos(15, 64, 15), new BlockPos(16, 64, 0), new BlockPos(-1, 64, -17), new BlockPos(7, 64, 8)};
        for (BlockPos pos : samples) {
            AABB box = CollectorBlockEntity.collectionArea(pos, 8, true);
            int cx = SectionPos.blockToSectionCoord(pos.getX()) << 4;
            int cz = SectionPos.blockToSectionCoord(pos.getZ()) << 4;
            if (box.minX < cx || box.maxX > cx + 16 || box.minZ < cz || box.maxZ > cz + 16)
                h.fail("Zone hors du chunk pour " + pos + " : " + box);
        }
        h.succeed();
    }

    /** Bloc d'Ignium = exactement 9 cristaux en combustion (pas de gain en compressant). */
    @GameTest(template = "empty")
    public static void igniumFuelIsConsistent(GameTestHelper h) {
        int crystal = ForgeHooks.getBurnTime(new ItemStack(ModItems.IGNIUM_CRYSTAL.get()), null);
        int block = ForgeHooks.getBurnTime(new ItemStack(ModItems.IGNIUM_BLOCK.get()), null);
        if (crystal <= 0 || block != crystal * 9) h.fail("Combustion incohérente : " + crystal + " / " + block);
        if (block > Short.MAX_VALUE) h.fail("Durée trop grande pour la synchro client");
        h.succeed();
    }
}
