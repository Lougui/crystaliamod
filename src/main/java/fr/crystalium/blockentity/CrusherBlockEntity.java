package fr.crystalium.blockentity;

import fr.crystalium.menu.CrusherMenu;
import fr.crystalium.recipe.CrushingRecipe;
import fr.crystalium.registry.ModBlockEntities;
import fr.crystalium.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Broyeur : 1 entrée -> N sorties (doublage de minerai). */
public class CrusherBlockEntity extends AbstractMachineBlockEntity {
    public static final int SLOT_INPUT = 0, SLOT_FUEL = 1, SLOT_OUTPUT = 2;

    public CrusherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRUSHER.get(), pos, state, new int[]{SLOT_INPUT}, SLOT_FUEL, new int[]{SLOT_OUTPUT});
    }

    public static boolean isCrushable(@Nullable Level level, ItemStack stack) {
        if (level == null || stack.isEmpty()) return false;
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.CRUSHING_TYPE.get()).stream()
                .anyMatch(r -> r.getIngredient().test(stack));
    }

    @Override
    protected boolean isValidInput(int slot, ItemStack stack) {
        return isCrushable(level, stack);
    }

    @Override
    protected @Nullable Job findJob() {
        ItemStack input = items.getStackInSlot(SLOT_INPUT);
        if (level == null || input.isEmpty()) return null;
        CrushingRecipe recipe = level.getRecipeManager()
                .getRecipeFor(ModRecipes.CRUSHING_TYPE.get(), new SimpleContainer(input.copy()), level).orElse(null);
        if (recipe == null) return null;
        return new Job() {
            @Override public int time() { return recipe.getTime(); }
            @Override public boolean canFinish() {
                return recipe.getIngredient().test(items.getStackInSlot(SLOT_INPUT)) && canInsertOutputs(List.of(recipe.getResult()));
            }
            @Override public void finish() {
                if (items.extractItem(SLOT_INPUT, 1, false).isEmpty()) return; // consomme d'abord
                insertOutputs(List.of(recipe.getResult()));                      // produit ensuite
            }
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.crystalium.crusher");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new CrusherMenu(id, inv, this);
    }
}
