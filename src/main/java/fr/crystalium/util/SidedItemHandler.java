package fr.crystalium.util;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiPredicate;

/**
 * Vue restreinte d'un IItemHandler pour une face (hoppers, tuyaux...).
 * N'expose que certains emplacements, et filtre insertion/extraction.
 * Aucune copie : toutes les opérations passent par le handler d'origine (source unique de vérité).
 */
public class SidedItemHandler implements IItemHandler {
    private final IItemHandler base;
    private final int[] slots;
    private final boolean canInsert;
    private final BiPredicate<Integer, ItemStack> canExtract;

    public SidedItemHandler(IItemHandler base, int[] slots, boolean canInsert, BiPredicate<Integer, ItemStack> canExtract) {
        this.base = base;
        this.slots = slots;
        this.canInsert = canInsert;
        this.canExtract = canExtract;
    }

    private boolean valid(int slot) { return slot >= 0 && slot < slots.length; }

    @Override public int getSlots() { return slots.length; }

    @Override
    public @NotNull ItemStack getStackInSlot(int slot) {
        return valid(slot) ? base.getStackInSlot(slots[slot]) : ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (!canInsert || !valid(slot)) return stack;
        return base.insertItem(slots[slot], stack, simulate);
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (!valid(slot)) return ItemStack.EMPTY;
        int real = slots[slot];
        if (!canExtract.test(real, base.getStackInSlot(real))) return ItemStack.EMPTY;
        return base.extractItem(real, amount, simulate);
    }

    @Override public int getSlotLimit(int slot) { return valid(slot) ? base.getSlotLimit(slots[slot]) : 0; }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return canInsert && valid(slot) && base.isItemValid(slots[slot], stack);
    }
}
