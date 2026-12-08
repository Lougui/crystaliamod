package fr.crystalium.blockentity;

import fr.crystalium.menu.AlloyFurnaceMenu;
import fr.crystalium.recipe.AlloyRecipe;
import fr.crystalium.registry.ModBlockEntities;
import fr.crystalium.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Fonderie : 2 entrées -> 1 alliage. */
public class AlloyFurnaceBlockEntity extends AbstractMachineBlockEntity {
    public static final int SLOT_A = 0, SLOT_B = 1, SLOT_FUEL = 2, SLOT_OUTPUT = 3;

    public AlloyFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALLOY_FURNACE.get(), pos, state, new int[]{SLOT_A, SLOT_B}, SLOT_FUEL, new int[]{SLOT_OUTPUT});
    }

    public static boolean isAlloyIngredient(@Nullable Level level, ItemStack stack) {
        if (level == null || stack.isEmpty()) return false;
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.ALLOY_TYPE.get()).stream().anyMatch(r -> r.usesItem(stack));
    }

    @Override
    protected boolean isValidInput(int slot, ItemStack stack) {
        return isAlloyIngredient(level, stack);
    }

    @Override
    protected @Nullable Job findJob() {
        if (level == null) return null;
        ItemStack s0 = items.getStackInSlot(SLOT_A), s1 = items.getStackInSlot(SLOT_B);
        if (s0.isEmpty() || s1.isEmpty()) return null;
        for (AlloyRecipe recipe : level.getRecipeManager().getAllRecipesFor(ModRecipes.ALLOY_TYPE.get())) {
            if (recipe.orientation(s0, s1) == AlloyRecipe.NONE) continue;
            return new Job() {
                @Override public int time() { return recipe.getTime(); }

                @Override public boolean canFinish() {
                    return recipe.orientation(items.getStackInSlot(SLOT_A), items.getStackInSlot(SLOT_B)) != AlloyRecipe.NONE
                            && canInsertOutputs(List.of(recipe.getResult()));
                }

                @Override public void finish() {
                    // Le sens est recalculé ICI et utilisé tel quel pour la consommation.
                    int o = recipe.orientation(items.getStackInSlot(SLOT_A), items.getStackInSlot(SLOT_B));
                    if (o == AlloyRecipe.NONE) return;
                    int[] take = recipe.consumption(o);
                    items.extractItem(SLOT_A, take[0], false);
                    items.extractItem(SLOT_B, take[1], false);
                    insertOutputs(List.of(recipe.getResult()));
                }
            };
        }
        return null;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.crystalium.alloy_furnace");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new AlloyFurnaceMenu(id, inv, this);
    }
}
