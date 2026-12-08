package fr.crystalium.menu;

import fr.crystalium.item.BackpackItem;
import fr.crystalium.registry.ModMenus;
import fr.crystalium.registry.ModTags;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Menu de la sacoche. Vecteurs de duplication connus sur les sacoches et la parade associée :
 *
 * 1. "Drop pendant l'ouverture" : un client modifié envoie un paquet DROP_ITEM. Le serveur appelle
 *    Inventory#removeFromSelected -> ItemStack#split : une COPIE part au sol et la pile d'origine
 *    reste dans la main avec un count de 0. Un simple test d'identité (==) resterait vrai et le joueur
 *    pourrait vider la sacoche ouverte alors que la copie au sol contient encore tout.
 *    -> stillValid exige identité ET !isEmpty(). Le serveur appelle stillValid avant chaque clic
 *       (ServerGamePacketListenerImpl#handleContainerClick) et à chaque tick.
 * 2. Changement de slot de hotbar / swap main-secondaire via paquet : l'instance quitte la main -> menu invalide.
 * 3. Clic / shift-clic / touche numérique / double-clic / Q sur l'emplacement de la sacoche
 *    -> clic bloqué sur cet index + SWAP vers ce bouton de hotbar bloqué.
 * 4. Sacoche dans la sacoche / shulker / item avec BlockEntityTag -> refusé (récursion & NBT bomb).
 * 5. Crash / reboot : le contenu est réécrit dans le NBT de l'item à chaque modification, il n'existe
 *    donc jamais d'état "en mémoire seulement" qui pourrait diverger de la sauvegarde joueur.
 */
public class BackpackMenu extends AbstractContainerMenu {
    private static final int SIZE = BackpackItem.SIZE;
    private static final int PLAYER_START = SIZE;          // 27
    private static final int HOTBAR_START = SIZE + 27;     // 54
    private static final int END = SIZE + 36;              // 63

    private final Container container;
    /** Instance exacte de la sacoche (serveur uniquement). */
    @Nullable private final ItemStack backpack;
    private final int lockedHotbarSlot;
    private boolean loading;

    /** Côté client. */
    public BackpackMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, null, buf.readVarInt());
    }

    /** Côté serveur. */
    public BackpackMenu(int id, Inventory inv, @Nullable ItemStack backpack, int lockedHotbarSlot) {
        super(ModMenus.BACKPACK.get(), id);
        this.backpack = backpack;
        this.lockedHotbarSlot = Math.max(0, Math.min(8, lockedHotbarSlot));
        this.container = new SimpleContainer(SIZE) {
            @Override
            public void setChanged() {
                super.setChanged();
                save();
            }
        };
        if (backpack != null) load();

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new BackpackSlot(container, col + row * 9, 8 + col * 18, 18 + row * 18));
            }
        }
        int yOffset = 85; // 3 lignes
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, yOffset + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            if (col == this.lockedHotbarSlot) addSlot(new LockedSlot(inv, col, 8 + col * 18, yOffset + 58));
            else addSlot(new Slot(inv, col, 8 + col * 18, yOffset + 58));
        }
    }

    public int getLockedHotbarSlot() {
        return lockedHotbarSlot;
    }

    public int getLockedMenuIndex() {
        return HOTBAR_START + lockedHotbarSlot;
    }

    public static boolean canStore(ItemStack stack) {
        if (stack.isEmpty()) return true;
        if (stack.getItem() instanceof BackpackItem) return false;
        if (!stack.getItem().canFitInsideContainerItems()) return false; // shulkers
        if (stack.is(ModTags.BACKPACK_BLACKLIST)) return false;
        CompoundTag tag = stack.getTag();
        // Items "porteurs d'inventaire" (coffre pick-blocké, etc.) : interdit (récursion / NBT bomb).
        return tag == null || !tag.contains("BlockEntityTag");
    }

    private void load() {
        loading = true;
        NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        CompoundTag tag = backpack.getTag();
        if (tag != null) ContainerHelper.loadAllItems(tag, items);
        for (int i = 0; i < SIZE; i++) container.setItem(i, items.get(i));
        loading = false;
    }

    private void save() {
        if (loading || backpack == null || backpack.isEmpty()) return;
        NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        for (int i = 0; i < SIZE; i++) items.set(i, container.getItem(i));
        CompoundTag tag = backpack.getOrCreateTag();
        tag.remove("Items");
        ContainerHelper.saveAllItems(tag, items, false);
    }

    @Override
    public boolean stillValid(Player player) {
        if (backpack == null) return true; // client : le serveur fait autorité
        return !backpack.isEmpty() && player.getInventory().selected == lockedHotbarSlot
                && player.getMainHandItem() == backpack && player.isAlive();
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId == getLockedMenuIndex()) return;
        if (clickType == ClickType.SWAP && button == lockedHotbarSlot) return;
        if (!stillValid(player)) return;
        super.clicked(slotId, button, clickType, player);
        save();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index == getLockedMenuIndex()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < SIZE) {
            if (!moveItemStackTo(stack, PLAYER_START, END, true)) return ItemStack.EMPTY;
        } else {
            if (!canStore(stack) || !moveItemStackTo(stack, 0, SIZE, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        save();
    }

    /** Emplacement de la sacoche : intouchable tant que le menu est ouvert. */
    private static class LockedSlot extends Slot {
        LockedSlot(Container c, int index, int x, int y) { super(c, index, x, y); }
        @Override public boolean mayPickup(Player player) { return false; }
        @Override public boolean mayPlace(ItemStack stack) { return false; }
        @Override public boolean allowModification(Player player) { return false; }
    }

    private static class BackpackSlot extends Slot {
        BackpackSlot(Container c, int index, int x, int y) { super(c, index, x, y); }
        @Override public boolean mayPlace(ItemStack stack) { return canStore(stack); }
    }
}
