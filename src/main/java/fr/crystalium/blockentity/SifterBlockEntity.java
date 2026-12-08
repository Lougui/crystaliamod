package fr.crystalium.blockentity;

import fr.crystalium.menu.SifterMenu;
import fr.crystalium.recipe.SiftingRecipe;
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

/**
 * Tamiseur : gravier / sable / sable des âmes -> ressources aléatoires.
 * Il ne démarre que s'il y a de la place pour TOUS les résultats possibles : pas de résultat
 * perdu, et pas de "re-tirage" quand la sortie est presque pleine (le tirage n'a lieu qu'une fois).
 */
public class SifterBlockEntity extends AbstractMachineBlockEntity {
    public static final int SLOT_INPUT = 0, SLOT_FUEL = 1;
    public static final int[] OUTPUTS = {2, 3, 4, 5};

    public SifterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SIFTER.get(), pos, state, new int[]{SLOT_INPUT}, SLOT_FUEL, OUTPUTS);
    }

    public static boolean isSiftable(@Nullable Level level, ItemStack stack) {
        if (level == null || stack.isEmpty()) return false;
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.SIFTING_TYPE.get()).stream()
                .anyMatch(r -> r.getIngredient().test(stack));
    }

    @Override
    protected boolean isValidInput(int slot, ItemStack stack) {
        return isSiftable(level, stack);
    }

    @Override
    protected @Nullable Job findJob() {
        ItemStack input = items.getStackInSlot(SLOT_INPUT);
        if (level == null || input.isEmpty()) return null;
        SiftingRecipe recipe = level.getRecipeManager()
                .getRecipeFor(ModRecipes.SIFTING_TYPE.get(), new SimpleContainer(input.copy()), level).orElse(null);
        if (recipe == null) return null;
        return new Job() {
            @Override public int time() { return recipe.getTime(); }
            @Override public boolean canFinish() {
                return recipe.getIngredient().test(items.getStackInSlot(SLOT_INPUT)) && canInsertOutputs(recipe.allPossible());
            }
            @Override public void finish() {
                if (items.extractItem(SLOT_INPUT, 1, false).isEmpty()) return;
                insertOutputs(recipe.roll(level.random));
            }
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.crystalium.sifter");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new SifterMenu(id, inv, this);
    }
}
