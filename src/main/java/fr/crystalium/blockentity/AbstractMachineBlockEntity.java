package fr.crystalium.blockentity;

import fr.crystalium.block.MachineBlock;
import fr.crystalium.util.SidedItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Base commune de toutes les machines à combustible (broyeur, fonderie, tamiseur).
 * Les règles anti-dupe sont écrites UNE fois ici :
 *  - l'ItemStackHandler est la seule source de vérité (menu, hoppers, drop) ;
 *  - un travail ne démarre que si TOUS ses résultats possibles rentrent dans les sorties ;
 *  - un travail revalide ses entrées, CONSOMME d'abord, PRODUIT ensuite ;
 *  - les sorties refusent toute insertion ; les entrées ne s'extraient pas par le dessous ;
 *  - au cassage : drop puis vidage (déplacement, jamais copie) ;
 *  - le menu n'est valide que pour cette instance précise de block entity.
 */
public abstract class AbstractMachineBlockEntity extends BlockEntity implements MenuProvider {
    protected final ItemStackHandler items;
    protected final int[] inputSlots;
    protected final int fuelSlot;
    protected final int[] outputSlots;

    protected int burnTime;
    protected int burnDuration;
    protected int progress;
    protected int maxProgress = 200;

    private final LazyOptional<IItemHandler> topCap, sideCap, bottomCap, internalCap;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            return switch (i) {
                case 0 -> burnTime;
                case 1 -> burnDuration;
                case 2 -> progress;
                case 3 -> maxProgress;
                default -> 0;
            };
        }

        @Override
        public void set(int i, int v) {
            // Jamais de valeur venant du client.
        }

        @Override
        public int getCount() { return 4; }
    };

    /** Un travail en cours : time() ticks, puis finish() si canFinish() est toujours vrai. */
    public interface Job {
        int time();
        boolean canFinish();
        void finish();
    }

    protected AbstractMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                         int[] inputSlots, int fuelSlot, int[] outputSlots) {
        super(type, pos, state);
        this.inputSlots = inputSlots;
        this.fuelSlot = fuelSlot;
        this.outputSlots = outputSlots;
        int size = inputSlots.length + 1 + outputSlots.length;
        this.items = new ItemStackHandler(size) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                if (slot == AbstractMachineBlockEntity.this.fuelSlot) return isFuel(stack) || stack.is(Items.BUCKET);
                if (isInput(slot)) return isValidInput(slot, stack);
                return false; // sorties
            }
        };
        int[] all = IntStream.range(0, size).toArray();
        int[] bottom = IntStream.concat(IntStream.of(outputSlots), IntStream.of(fuelSlot)).toArray();
        topCap = LazyOptional.of(() -> new SidedItemHandler(items, inputSlots, true, (s, st) -> false));
        sideCap = LazyOptional.of(() -> new SidedItemHandler(items, new int[]{fuelSlot}, true, (s, st) -> false));
        bottomCap = LazyOptional.of(() -> new SidedItemHandler(items, bottom, false,
                (s, st) -> isOutput(s) || (s == this.fuelSlot && st.is(Items.BUCKET))));
        internalCap = LazyOptional.of(() -> new SidedItemHandler(items, all, true, (s, st) -> isOutput(s)));
    }

    // ------------------------------------------------------------------ à implémenter

    /** Validité d'un item pour un emplacement d'entrée (vérifié côté serveur ET client). */
    protected abstract boolean isValidInput(int slot, ItemStack stack);

    /** Le travail possible avec le contenu actuel, ou null. */
    protected abstract @Nullable Job findJob();

    // ------------------------------------------------------------------ utilitaires

    public static boolean isFuel(ItemStack stack) {
        return ForgeHooks.getBurnTime(stack, null) > 0;
    }

    public boolean isInput(int slot) {
        for (int s : inputSlots) if (s == slot) return true;
        return false;
    }

    public boolean isOutput(int slot) {
        for (int s : outputSlots) if (s == slot) return true;
        return false;
    }

    /** Simule l'ajout de TOUS les résultats dans les sorties, sans rien modifier. */
    protected boolean canInsertOutputs(List<ItemStack> results) {
        ItemStack[] sim = new ItemStack[outputSlots.length];
        for (int i = 0; i < sim.length; i++) sim[i] = items.getStackInSlot(outputSlots[i]).copy();
        for (ItemStack r : results) {
            if (!placeInto(sim, r.copy())) return false;
        }
        return true;
    }

    /** Ajoute réellement les résultats (à n'appeler qu'après canInsertOutputs). */
    protected void insertOutputs(List<ItemStack> results) {
        ItemStack[] sim = new ItemStack[outputSlots.length];
        for (int i = 0; i < sim.length; i++) sim[i] = items.getStackInSlot(outputSlots[i]).copy();
        for (ItemStack r : results) placeInto(sim, r.copy());
        for (int i = 0; i < sim.length; i++) items.setStackInSlot(outputSlots[i], sim[i]);
    }

    private boolean placeInto(ItemStack[] slots, ItemStack stack) {
        int limit = 64;
        for (int i = 0; i < slots.length && !stack.isEmpty(); i++) {
            ItemStack s = slots[i];
            if (!s.isEmpty() && ItemStack.isSameItemSameTags(s, stack)) {
                int max = Math.min(limit, s.getMaxStackSize());
                int move = Math.min(stack.getCount(), max - s.getCount());
                if (move > 0) {
                    s.grow(move);
                    stack.shrink(move);
                }
            }
        }
        for (int i = 0; i < slots.length && !stack.isEmpty(); i++) {
            if (slots[i].isEmpty()) {
                int move = Math.min(stack.getCount(), Math.min(limit, stack.getMaxStackSize()));
                slots[i] = stack.split(move);
            }
        }
        return stack.isEmpty();
    }

    // ------------------------------------------------------------------ tick

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        boolean wasLit = burnTime > 0;
        boolean dirty = false;
        if (burnTime > 0) burnTime--;

        Job job = findJob();
        boolean canRun = job != null && job.canFinish();

        if (burnTime <= 0 && canRun) {
            ItemStack fuel = items.getStackInSlot(fuelSlot);
            int bt = ForgeHooks.getBurnTime(fuel, null);
            if (bt > 0) {
                ItemStack remainder = fuel.getCraftingRemainingItem();
                burnTime = burnDuration = bt;
                items.extractItem(fuelSlot, 1, false);
                if (items.getStackInSlot(fuelSlot).isEmpty() && !remainder.isEmpty()) {
                    items.setStackInSlot(fuelSlot, remainder.copy());
                }
                dirty = true;
            }
        }

        if (burnTime > 0 && canRun) {
            maxProgress = Math.max(1, job.time());
            progress++;
            if (progress >= maxProgress) {
                progress = 0;
                if (job.canFinish()) job.finish();
            }
            dirty = true;
        } else if (progress != 0) {
            progress = canRun ? Math.max(0, progress - 2) : 0;
            dirty = true;
        }

        boolean lit = burnTime > 0;
        if (wasLit != lit && state.hasProperty(MachineBlock.LIT)) {
            level.setBlock(pos, state.setValue(MachineBlock.LIT, lit), 3);
            dirty = true;
        }
        if (dirty) setChanged(level, pos, state);
    }

    // ------------------------------------------------------------------ cassage / menu

    /** Drop puis vidage : déplacement, pas copie. */
    public void dropAndClearContents() {
        if (level == null || level.isClientSide) return;
        for (int i = 0; i < items.getSlots(); i++) {
            ItemStack stack = items.getStackInSlot(i);
            if (!stack.isEmpty()) {
                items.setStackInSlot(i, ItemStack.EMPTY);
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
            }
        }
        burnTime = 0;
        progress = 0;
    }

    public boolean isUsableBy(Player player) {
        if (level == null || isRemoved() || level.getBlockEntity(worldPosition) != this) return false;
        return player.distanceToSqr(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    public ItemStackHandler getItems() { return items; }
    public ContainerData getData() { return data; }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && !remove) {
            if (side == null) return internalCap.cast();
            return switch (side) {
                case UP -> topCap.cast();
                case DOWN -> bottomCap.cast();
                default -> sideCap.cast();
            };
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        topCap.invalidate();
        sideCap.invalidate();
        bottomCap.invalidate();
        internalCap.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", items.serializeNBT());
        tag.putInt("BurnTime", burnTime);
        tag.putInt("BurnDuration", burnDuration);
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        CompoundTag inv = tag.getCompound("Inventory");
        inv.putInt("Size", items.getSlots()); // taille forgée dans le NBT ignorée
        items.deserializeNBT(inv);
        burnTime = tag.getInt("BurnTime");
        burnDuration = tag.getInt("BurnDuration");
        progress = tag.getInt("Progress");
        maxProgress = Math.max(1, tag.getInt("MaxProgress"));
    }
}
