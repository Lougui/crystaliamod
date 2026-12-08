package fr.crystalium.menu;

import fr.crystalium.blockentity.AbstractMachineBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiPredicate;

/**
 * Base des menus de machines.
 *
 * Piège vanilla : AbstractContainerMenu#moveItemStackTo FUSIONNE dans une pile identique SANS
 * appeler Slot#mayPlace. Un shift-clic de poudre avec une plage qui inclut la sortie remplirait
 * donc la sortie "interdite". -> Ici, on ne déplace jamais vers une plage : on vise chaque
 * emplacement un par un, et seulement si mayPlace l'accepte.
 */
public abstract class AbstractMachineMenu extends AbstractContainerMenu {
    @Nullable protected final AbstractMachineBlockEntity be;
    protected final ContainerData data;
    protected final Level level;
    private int machineSlots;
    private int playerStart;

    protected AbstractMachineMenu(MenuType<?> type, int id, Inventory inv, @Nullable AbstractMachineBlockEntity be, ContainerData data) {
        super(type, id);
        this.be = be;
        this.data = data;
        this.level = inv.player.level();
        checkContainerDataCount(data, 4);
    }

    /** Emplacement d'entrée : mayPlace délégué au prédicat (recettes). */
    protected void inputSlot(IItemHandler h, int index, int x, int y, BiPredicate<Level, ItemStack> valid) {
        addSlot(new SlotItemHandler(h, index, x, y) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return valid.test(level, stack); }
        });
        machineSlots++;
    }

    protected void fuelSlot(IItemHandler h, int index, int x, int y) {
        addSlot(new SlotItemHandler(h, index, x, y) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) {
                return AbstractMachineBlockEntity.isFuel(stack) || stack.is(Items.BUCKET);
            }
        });
        machineSlots++;
    }

    protected void outputSlot(IItemHandler h, int index, int x, int y) {
        addSlot(new SlotItemHandler(h, index, x, y) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });
        machineSlots++;
    }

    protected void playerInventory(Inventory inv, int top) {
        playerStart = slots.size();
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, top + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, top + 58));
        addDataSlots(data);
    }

    @Override
    public boolean stillValid(Player player) {
        return be == null || be.isUsableBy(player);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (!stillValid(player)) return;
        super.clicked(slotId, button, clickType, player);
        // SlotItemHandler ne marque pas la machine "à sauvegarder" quand une pile est modifiée
        // directement : sans ça, un crash ramènerait la machine en arrière mais pas le joueur (dupe).
        if (be != null) be.setChanged();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int end = playerStart + 36;
        int hotbar = playerStart + 27;

        if (index < machineSlots) {
            if (!moveItemStackTo(stack, playerStart, end, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, copy);
        } else {
            boolean moved = false;
            // 1) compléter une pile identique déjà présente dans un emplacement qui l'accepte
            for (int i = 0; i < machineSlots && !stack.isEmpty(); i++) {
                Slot target = slots.get(i);
                if (target.hasItem() && target.mayPlace(stack) && ItemStack.isSameItemSameTags(target.getItem(), stack)) {
                    moved |= moveItemStackTo(stack, i, i + 1, false);
                }
            }
            // 2) sinon un emplacement vide (sans doubler un ingrédient déjà présent dans une autre entrée)
            for (int i = 0; i < machineSlots && !stack.isEmpty() && !moved; i++) {
                Slot target = slots.get(i);
                if (!target.hasItem() && target.mayPlace(stack) && !alreadyInMachine(stack)) {
                    moved |= moveItemStackTo(stack, i, i + 1, false);
                }
            }
            if (!moved) {
                if (index < hotbar) {
                    if (!moveItemStackTo(stack, hotbar, end, false)) return ItemStack.EMPTY;
                } else if (!moveItemStackTo(stack, playerStart, hotbar, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    private boolean alreadyInMachine(ItemStack stack) {
        for (int i = 0; i < machineSlots; i++) {
            Slot s = slots.get(i);
            if (s.hasItem() && s.mayPlace(stack) && ItemStack.isSameItemSameTags(s.getItem(), stack)) return true;
        }
        return false;
    }

    public boolean isLit() { return data.get(0) > 0; }

    public int getBurnProgress(int pixels) {
        int duration = data.get(1);
        if (duration <= 0) duration = 200;
        return data.get(0) * pixels / duration;
    }

    public int getWorkProgress(int pixels) {
        int max = data.get(3);
        int p = data.get(2);
        return max > 0 && p > 0 ? p * pixels / max : 0;
    }
}
