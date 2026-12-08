package fr.crystalium.menu;

import fr.crystalium.blockentity.AbstractMachineBlockEntity;
import fr.crystalium.blockentity.AlloyFurnaceBlockEntity;
import fr.crystalium.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class AlloyFurnaceMenu extends AbstractMachineMenu {
    public AlloyFurnaceMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, null, new ItemStackHandler(4), new SimpleContainerData(4));
    }

    public AlloyFurnaceMenu(int id, Inventory inv, AlloyFurnaceBlockEntity be) {
        this(id, inv, be, be.getItems(), be.getData());
    }

    private AlloyFurnaceMenu(int id, Inventory inv, @Nullable AbstractMachineBlockEntity be, IItemHandler h, ContainerData data) {
        super(ModMenus.ALLOY_FURNACE.get(), id, inv, be, data);
        inputSlot(h, AlloyFurnaceBlockEntity.SLOT_A, 38, 17, AlloyFurnaceBlockEntity::isAlloyIngredient);
        inputSlot(h, AlloyFurnaceBlockEntity.SLOT_B, 56, 17, AlloyFurnaceBlockEntity::isAlloyIngredient);
        fuelSlot(h, AlloyFurnaceBlockEntity.SLOT_FUEL, 47, 53);
        outputSlot(h, AlloyFurnaceBlockEntity.SLOT_OUTPUT, 116, 35);
        playerInventory(inv, 84);
    }
}
