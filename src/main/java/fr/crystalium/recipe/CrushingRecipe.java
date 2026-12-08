package fr.crystalium.recipe;

import com.google.gson.JsonObject;
import fr.crystalium.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Recette du broyeur : 1 item d'entrée -> N items de sortie.
 * Format JSON : {"type":"crystalium:crushing","ingredient":{...},"result":{"item":"...","count":2},"time":160}
 *
 * IMPORTANT pour les admins : ne jamais créer de boucle (ex : lingot -> 2 poudres -> 2 lingots),
 * sinon c'est une duplication infinie "légale". Le mod n'en fournit aucune.
 */
public class CrushingRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final Ingredient ingredient;
    private final ItemStack result;
    private final int time;

    public CrushingRecipe(ResourceLocation id, Ingredient ingredient, ItemStack result, int time) {
        this.id = id;
        this.ingredient = ingredient;
        this.result = result;
        this.time = time;
    }

    public Ingredient getIngredient() { return ingredient; }
    public int getTime() { return time; }

    @Override
    public boolean matches(Container container, Level level) {
        return ingredient.test(container.getItem(0));
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess access) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) { return true; }

    @Override
    public ItemStack getResultItem(RegistryAccess access) { return result.copy(); }

    public ItemStack getResult() { return result.copy(); }

    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return ModRecipes.CRUSHING_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return ModRecipes.CRUSHING_TYPE.get(); }
    @Override public boolean isSpecial() { return true; } // pas dans le livre de recettes

    public static class Serializer implements RecipeSerializer<CrushingRecipe> {
        @Override
        public CrushingRecipe fromJson(ResourceLocation id, JsonObject json) {
            Ingredient ingredient = Ingredient.fromJson(json.get("ingredient"));
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            int time = Math.max(1, GsonHelper.getAsInt(json, "time", 160));
            return new CrushingRecipe(id, ingredient, result, time);
        }

        @Override
        public @Nullable CrushingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            Ingredient ingredient = Ingredient.fromNetwork(buf);
            ItemStack result = buf.readItem();
            int time = buf.readVarInt();
            return new CrushingRecipe(id, ingredient, result, time);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, CrushingRecipe recipe) {
            recipe.ingredient.toNetwork(buf);
            buf.writeItem(recipe.result);
            buf.writeVarInt(recipe.time);
        }
    }
}
