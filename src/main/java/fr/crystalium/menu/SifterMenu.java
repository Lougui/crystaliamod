package fr.crystalium.menu;

import fr.crystalium.blockentity.AbstractMachineBlockEntity;
import fr.crystalium.blockentity.SifterBlockEntity;
import fr.crystalium.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class SifterMenu extends AbstractMachineMenu {
    public SifterMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, null, new ItemStackHandler(6), new SimpleContainerData(4));
    }

    public SifterMenu(int id, Inventory inv, SifterBlockEntity be) {
        this(id, inv, be, be.getItems(), be.getData());
    }

    private SifterMenu(int id, Inventory inv, @Nullable AbstractMachineBlockEntity be, IItemHandler h, ContainerData data) {
        super(ModMenus.SIFTER.get(), id, inv, be, data);
        inputSlot(h, SifterBlockEntity.SLOT_INPUT, 56, 17, SifterBlockEntity::isSiftable);
        fuelSlot(h, SifterBlockEntity.SLOT_FUEL, 56, 53);
        int[] out = SifterBlockEntity.OUTPUTS;
        outputSlot(h, out[0], 116, 26);
        outputSlot(h, out[1], 134, 26);
        outputSlot(h, out[2], 116, 44);
        outputSlot(h, out[3], 134, 44);
        playerInventory(inv, 84);
    }
}
