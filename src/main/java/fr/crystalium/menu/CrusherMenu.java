package fr.crystalium.menu;

import fr.crystalium.blockentity.CrusherBlockEntity;
import fr.crystalium.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Menu du broyeur.
 *
 * Dupe classique visé : "je garde le menu ouvert, un pote casse la machine et en repose une autre
 * au même endroit dans le même tick". Un stillValid basé sur "le bloc à cette position est un broyeur"
 * resterait vrai alors que le menu pointe sur l'ANCIEN inventaire déjà droppé.
 * -> stillValid compare l'INSTANCE de block entity, et l'ancien inventaire est vidé au drop.
 */
public class CrusherMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOTS = 3;
    private static final int INV_START = 3, HOTBAR_START = 30, END = 39;

    @Nullable private final CrusherBlockEntity be;
    private final ContainerData data;
    private final Level level;

    /** Côté client. */
    public CrusherMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, null, new ItemStackHandler(MACHINE_SLOTS), new SimpleContainerData(4));
        buf.readBlockPos();
    }

    /** Côté serveur. */
    public CrusherMenu(int id, Inventory inv, CrusherBlockEntity be) {
        this(id, inv, be, be.getItems(), be.getData());
    }

    private CrusherMenu(int id, Inventory inv, @Nullable CrusherBlockEntity be, IItemHandler handler, ContainerData data) {
        super(ModMenus.CRUSHER.get(), id);
        this.be = be;
        this.data = data;
        this.level = inv.player.level();
        checkContainerDataCount(data, 4);

        addSlot(new SlotItemHandler(handler, CrusherBlockEntity.SLOT_INPUT, 56, 17) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return CrusherBlockEntity.isCrushable(level, stack); }
        });
        addSlot(new SlotItemHandler(handler, CrusherBlockEntity.SLOT_FUEL, 56, 53) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return CrusherBlockEntity.isFuel(stack) || stack.is(Items.BUCKET); }
        });
        addSlot(new SlotItemHandler(handler, CrusherBlockEntity.SLOT_OUTPUT, 116, 35) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new net.minecraft.world.inventory.Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new net.minecraft.world.inventory.Slot(inv, col, 8 + col * 18, 142));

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
        // SlotItemHandler ne marque pas le block entity "à sauvegarder" quand une pile est modifiée
        // directement (fusion de piles). Sans ça : crash/reboot = retour en arrière de la machine
        // mais pas du joueur -> duplication. On force donc la sauvegarde après chaque clic.
        if (be != null) be.setChanged();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        net.minecraft.world.inventory.Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(stack, INV_START, END, true)) return ItemStack.EMPTY;
            if (index == CrusherBlockEntity.SLOT_OUTPUT) slot.onQuickCraft(stack, copy);
        } else if (CrusherBlockEntity.isCrushable(level, stack)) {
            if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        } else if (CrusherBlockEntity.isFuel(stack)) {
            if (!moveItemStackTo(stack, 1, 2, false)) return ItemStack.EMPTY;
        } else if (index < HOTBAR_START) {
            if (!moveItemStackTo(stack, HOTBAR_START, END, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, INV_START, HOTBAR_START, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    public boolean isLit() { return data.get(0) > 0; }

    public int getBurnProgress(int pixels) {
        int duration = data.get(1);
        if (duration <= 0) duration = 200;
        return data.get(0) * pixels / duration;
    }

    public int getCrushProgress(int pixels) {
        int max = data.get(3);
        int p = data.get(2);
        return max > 0 && p > 0 ? p * pixels / max : 0;
    }
}
