package fr.crystalium.menu;

import fr.crystalium.blockentity.CollectorBlockEntity;
import fr.crystalium.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Tampon du collecteur : on peut seulement en retirer (pas une "boîte de stockage" gratuite). */
public class CollectorMenu extends AbstractContainerMenu {
    private static final int SIZE = CollectorBlockEntity.SIZE;
    @Nullable private final CollectorBlockEntity be;

    public CollectorMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, null, new ItemStackHandler(SIZE));
    }

    public CollectorMenu(int id, Inventory inv, CollectorBlockEntity be) {
        this(id, inv, be, be.getItems());
    }

    private CollectorMenu(int id, Inventory inv, @Nullable CollectorBlockEntity be, IItemHandler h) {
        super(ModMenus.COLLECTOR.get(), id);
        this.be = be;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 3; col++)
                addSlot(new SlotItemHandler(h, col + row * 3, 62 + col * 18, 17 + row * 18) {
                    @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
                });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 142));
    }

    @Override
    public boolean stillValid(Player player) {
        return be == null || be.isUsableBy(player);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (!stillValid(player)) return;
        super.clicked(slotId, button, clickType, player);
        if (be != null) be.setChanged();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index >= SIZE) return ItemStack.EMPTY; // rien ne rentre dans le collecteur à la main
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (!moveItemStackTo(stack, SIZE, SIZE + 36, true)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
