package fr.crystalium.menu;

import fr.crystalium.blockentity.AbstractMachineBlockEntity;
import fr.crystalium.blockentity.CrusherBlockEntity;
import fr.crystalium.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class CrusherMenu extends AbstractMachineMenu {
    public CrusherMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, null, new ItemStackHandler(3), new SimpleContainerData(4));
    }

    public CrusherMenu(int id, Inventory inv, CrusherBlockEntity be) {
        this(id, inv, be, be.getItems(), be.getData());
    }

    private CrusherMenu(int id, Inventory inv, @Nullable AbstractMachineBlockEntity be, IItemHandler h, ContainerData data) {
        super(ModMenus.CRUSHER.get(), id, inv, be, data);
        inputSlot(h, CrusherBlockEntity.SLOT_INPUT, 56, 17, CrusherBlockEntity::isCrushable);
        fuelSlot(h, CrusherBlockEntity.SLOT_FUEL, 56, 53);
        outputSlot(h, CrusherBlockEntity.SLOT_OUTPUT, 116, 35);
        playerInventory(inv, 84);
    }
}
