package fr.crystalium.blockentity;

import fr.crystalium.block.CrusherBlock;
import fr.crystalium.menu.CrusherMenu;
import fr.crystalium.recipe.CrushingRecipe;
import fr.crystalium.registry.ModBlockEntities;
import fr.crystalium.registry.ModRecipes;
import fr.crystalium.util.SidedItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Broyeur à Crystalium : 1 minerai brut -> 2 poudres (qui se cuisent en lingots).
 *
 * Règles anti-dupe :
 *  - l'ItemStackHandler est la SEULE source de vérité (menu, hoppers, drop passent tous par lui) ;
 *  - une craft consomme l'entrée AVANT de produire la sortie, et seulement si la sortie a la place ;
 *  - la sortie est en extraction seule, l'entrée/le combustible en insertion seule depuis l'extérieur ;
 *  - au cassage, le contenu est droppé PUIS vidé (aucune copie fantôme pour un menu resté ouvert) ;
 *  - le bloc droppé ne garde aucun NBT (pas de "machine pleine" en item).
 */
public class CrusherBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_INPUT = 0, SLOT_FUEL = 1, SLOT_OUTPUT = 2;

    private final ItemStackHandler items = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return switch (slot) {
                case SLOT_INPUT -> isCrushable(level, stack);
                case SLOT_FUEL -> isFuel(stack) || stack.is(Items.BUCKET);
                default -> false; // personne n'insère dans la sortie
            };
        }
    };

    private final LazyOptional<IItemHandler> topCap = LazyOptional.of(() ->
            new SidedItemHandler(items, new int[]{SLOT_INPUT}, true, (s, st) -> false));
    private final LazyOptional<IItemHandler> sideCap = LazyOptional.of(() ->
            new SidedItemHandler(items, new int[]{SLOT_FUEL}, true, (s, st) -> false));
    private final LazyOptional<IItemHandler> bottomCap = LazyOptional.of(() ->
            new SidedItemHandler(items, new int[]{SLOT_OUTPUT, SLOT_FUEL}, false,
                    (s, st) -> s == SLOT_OUTPUT || (s == SLOT_FUEL && st.is(Items.BUCKET))));
    private final LazyOptional<IItemHandler> internalCap = LazyOptional.of(() ->
            new SidedItemHandler(items, new int[]{SLOT_INPUT, SLOT_FUEL, SLOT_OUTPUT}, true,
                    (s, st) -> s == SLOT_OUTPUT));

    private int burnTime;
    private int burnDuration;
    private int progress;
    private int maxProgress = 160;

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
            // Lecture seule côté serveur : aucune valeur venant d'un client n'est acceptée.
        }

        @Override
        public int getCount() { return 4; }
    };

    public CrusherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRUSHER.get(), pos, state);
    }

    public static boolean isFuel(ItemStack stack) {
        return ForgeHooks.getBurnTime(stack, null) > 0;
    }

    public static boolean isCrushable(@Nullable Level level, ItemStack stack) {
        if (level == null || stack.isEmpty()) return false;
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.CRUSHING_TYPE.get()).stream()
                .anyMatch(r -> r.getIngredient().test(stack));
    }

    private Optional<CrushingRecipe> findRecipe() {
        if (level == null) return Optional.empty();
        SimpleContainer c = new SimpleContainer(items.getStackInSlot(SLOT_INPUT).copy());
        return level.getRecipeManager().getRecipeFor(ModRecipes.CRUSHING_TYPE.get(), c, level);
    }

    private boolean canOutput(ItemStack result) {
        ItemStack out = items.getStackInSlot(SLOT_OUTPUT);
        if (out.isEmpty()) return true;
        if (!ItemStack.isSameItemSameTags(out, result)) return false;
        return out.getCount() + result.getCount() <= Math.min(out.getMaxStackSize(), items.getSlotLimit(SLOT_OUTPUT));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CrusherBlockEntity be) {
        boolean wasLit = be.burnTime > 0;
        boolean dirty = false;
        if (be.burnTime > 0) be.burnTime--;

        Optional<CrushingRecipe> recipe = be.items.getStackInSlot(SLOT_INPUT).isEmpty() ? Optional.empty() : be.findRecipe();
        boolean canProcess = recipe.isPresent() && be.canOutput(recipe.get().getResult());

        if (be.burnTime <= 0 && canProcess) {
            ItemStack fuel = be.items.getStackInSlot(SLOT_FUEL);
            int bt = ForgeHooks.getBurnTime(fuel, null);
            if (bt > 0) {
                ItemStack remainder = fuel.getCraftingRemainingItem();
                be.burnTime = be.burnDuration = bt;
                // Consommation via le handler (et non une mutation directe) pour déclencher la sauvegarde.
                be.items.extractItem(SLOT_FUEL, 1, false);
                if (be.items.getStackInSlot(SLOT_FUEL).isEmpty() && !remainder.isEmpty()) {
                    be.items.setStackInSlot(SLOT_FUEL, remainder.copy());
                }
                dirty = true;
            }
        }

        if (be.burnTime > 0 && canProcess) {
            be.maxProgress = recipe.get().getTime();
            be.progress++;
            if (be.progress >= be.maxProgress) {
                be.progress = 0;
                be.craft(recipe.get());
            }
            dirty = true;
        } else if (be.progress != 0) {
            be.progress = canProcess ? Math.max(0, be.progress - 2) : 0;
            dirty = true;
        }

        boolean lit = be.burnTime > 0;
        if (wasLit != lit) {
            level.setBlock(pos, state.setValue(CrusherBlock.LIT, lit), 3);
            dirty = true;
        }
        if (dirty) setChanged(level, pos, state);
    }

    private void craft(CrushingRecipe recipe) {
        ItemStack result = recipe.getResult();
        // 1) re-vérifications atomiques (même tick, même thread)
        if (!recipe.getIngredient().test(items.getStackInSlot(SLOT_INPUT)) || !canOutput(result)) return;
        // 2) on consomme d'abord
        ItemStack consumed = items.extractItem(SLOT_INPUT, 1, false);
        if (consumed.isEmpty()) return;
        // 3) puis on produit
        ItemStack out = items.getStackInSlot(SLOT_OUTPUT);
        if (out.isEmpty()) {
            items.setStackInSlot(SLOT_OUTPUT, result);
        } else {
            ItemStack merged = out.copy();
            merged.grow(result.getCount());
            items.setStackInSlot(SLOT_OUTPUT, merged);
        }
    }

    /** Appelé quand le bloc est retiré : drop puis vidage (déplacement, pas copie). */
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

    public ItemStackHandler getItems() { return items; }
    public ContainerData getData() { return data; }

    /** Le menu est valide uniquement pour CETTE instance précise de block entity. */
    public boolean isUsableBy(Player player) {
        if (level == null || isRemoved() || level.getBlockEntity(worldPosition) != this) return false;
        return player.distanceToSqr(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.crystalium.crusher");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new CrusherMenu(id, inv, this);
    }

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
        inv.putInt("Size", 3); // on ignore toute taille forgée dans le NBT
        items.deserializeNBT(inv);
        burnTime = tag.getInt("BurnTime");
        burnDuration = tag.getInt("BurnDuration");
        progress = tag.getInt("Progress");
        maxProgress = Math.max(1, tag.getInt("MaxProgress"));
    }
}
