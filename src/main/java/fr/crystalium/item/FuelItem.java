package fr.crystalium.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.Nullable;

/**
 * Item combustible (Ignium). Le bloc vaut EXACTEMENT 9 fois le cristal :
 * compresser/décompresser ne crée jamais de temps de combustion en plus.
 * Valeurs < 32767 : les durées sont synchronisées en "short" vers le client.
 */
public class FuelItem extends Item {
    private final int burnTime;

    public FuelItem(Properties props, int burnTime) {
        super(props);
        this.burnTime = burnTime;
    }

    @Override
    public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
        return burnTime;
    }
}
