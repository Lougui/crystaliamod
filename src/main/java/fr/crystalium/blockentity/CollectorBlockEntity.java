package fr.crystalium.blockentity;

import fr.crystalium.Config;
import fr.crystalium.menu.CollectorMenu;
import fr.crystalium.registry.ModBlockEntities;
import fr.crystalium.util.SidedItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Collecteur : aspire les items au sol autour de lui et les pousse dans l'inventaire en dessous.
 *
 * Abus envisagés :
 *  - poser un collecteur contre le mur d'une base ennemie pour voler les drops de ses farms
 *    -> par défaut la zone est limitée au CHUNK du collecteur (l'unité de claim des factions) ;
 *  - deux collecteurs (ou collecteur + joueur) sur le même item -> l'entité est vidée/supprimée
 *    dans le même tick, on ignore toute entité morte ou vide ;
 *  - items de présentation / items qui viennent d'être jetés -> on respecte le délai de ramassage ;
 *  - transfert vers le bas : simulation d'extraction, insertion réelle, puis extraction réelle
 *    EXACTEMENT de ce qui a été accepté (jamais plus, jamais moins).
 */
public class CollectorBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SIZE = 9;

    private final ItemStackHandler items = new ItemStackHandler(SIZE) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    // Depuis l'extérieur : extraction seulement (par le dessous). Aucune insertion.
    private final LazyOptional<IItemHandler> bottomCap = LazyOptional.of(() ->
            new SidedItemHandler(items, java.util.stream.IntStream.range(0, SIZE).toArray(), false, (s, st) -> true));

    private int cooldown;

    public CollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COLLECTOR.get(), pos, state);
    }

    /** Zone de collecte, éventuellement coupée aux bords du chunk. Publique pour les tests. */
    public static AABB collectionArea(BlockPos pos, int radius, boolean sameChunkOnly) {
        double minX = pos.getX() - radius, minY = pos.getY() - radius, minZ = pos.getZ() - radius;
        double maxX = pos.getX() + radius + 1, maxY = pos.getY() + radius + 1, maxZ = pos.getZ() + radius + 1;
        if (sameChunkOnly) {
            int cx = SectionPos.blockToSectionCoord(pos.getX()) << 4;
            int cz = SectionPos.blockToSectionCoord(pos.getZ()) << 4;
            minX = Math.max(minX, cx);
            minZ = Math.max(minZ, cz);
            maxX = Math.min(maxX, cx + 16);
            maxZ = Math.min(maxZ, cz + 16);
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CollectorBlockEntity be) {
        if (--be.cooldown > 0) return;
        be.cooldown = 8;
        be.collect(level, pos);
        be.pushDown(level, pos);
    }

    private void collect(Level level, BlockPos pos) {
        AABB area = collectionArea(pos, Config.COLLECTOR_RADIUS.get(), Config.COLLECTOR_SAME_CHUNK.get());
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area)) {
            if (!entity.isAlive() || entity.hasPickUpDelay()) continue;
            ItemStack stack = entity.getItem();
            if (stack.isEmpty()) continue;
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(items, stack.copy(), false);
            if (remainder.getCount() == stack.getCount()) continue; // plein
            if (remainder.isEmpty()) {
                entity.setItem(ItemStack.EMPTY);
                entity.discard();
            } else {
                entity.setItem(remainder);
            }
        }
    }

    private void pushDown(Level level, BlockPos pos) {
        BlockEntity below = level.getBlockEntity(pos.below());
        if (below == null) return;
        IItemHandler target = below.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).orElse(null);
        if (target == null) return;
        int budget = 16;
        for (int i = 0; i < SIZE && budget > 0; i++) {
            ItemStack sim = items.extractItem(i, budget, true);
            if (sim.isEmpty()) continue;
            ItemStack rest = ItemHandlerHelper.insertItemStacked(target, sim, false);
            int moved = sim.getCount() - rest.getCount();
            if (moved > 0) {
                items.extractItem(i, moved, false);
                budget -= moved;
            }
        }
    }

    public void dropAndClearContents() {
        if (level == null || level.isClientSide) return;
        for (int i = 0; i < SIZE; i++) {
            ItemStack stack = items.getStackInSlot(i);
            if (!stack.isEmpty()) {
                items.setStackInSlot(i, ItemStack.EMPTY);
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
            }
        }
    }

    public boolean isUsableBy(Player player) {
        if (level == null || isRemoved() || level.getBlockEntity(worldPosition) != this) return false;
        return player.distanceToSqr(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    public ItemStackHandler getItems() { return items; }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.crystalium.collector");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new CollectorMenu(id, inv, this);
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && !remove && (side == null || side == Direction.DOWN)) {
            return bottomCap.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        bottomCap.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", items.serializeNBT());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        CompoundTag inv = tag.getCompound("Inventory");
        inv.putInt("Size", SIZE);
        items.deserializeNBT(inv);
    }
}
