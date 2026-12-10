package fr.crystalium.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.crystalium.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Recette du tamiseur : 1 entrée -> plusieurs sorties possibles, chacune avec sa probabilité.
 * Le tirage est fait côté serveur au moment de la production : le client n'a aucune influence.
 */
public class SiftingRecipe implements Recipe<Container> {
    public record Drop(ItemStack stack, float chance) {}

    private final ResourceLocation id;
    private final Ingredient ingredient;
    private final List<Drop> drops;
    private final int time;

    public SiftingRecipe(ResourceLocation id, Ingredient ingredient, List<Drop> drops, int time) {
        this.id = id;
        this.ingredient = ingredient;
        this.drops = drops;
        this.time = time;
    }

    public Ingredient getIngredient() { return ingredient; }
    public int getTime() { return time; }
    public List<Drop> getDrops() { return List.copyOf(drops); }

    /** Tous les résultats possibles au maximum : sert à vérifier la place AVANT de tirer au sort. */
    public List<ItemStack> allPossible() {
        List<ItemStack> list = new ArrayList<>();
        for (Drop d : drops) list.add(d.stack().copy());
        return list;
    }

    public List<ItemStack> roll(RandomSource random) {
        List<ItemStack> list = new ArrayList<>();
        for (Drop d : drops) if (random.nextFloat() < d.chance()) list.add(d.stack().copy());
        return list;
    }

    @Override public boolean matches(Container c, Level level) { return ingredient.test(c.getItem(0)); }
    @Override public ItemStack assemble(Container c, RegistryAccess access) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(RegistryAccess access) { return drops.isEmpty() ? ItemStack.EMPTY : drops.get(0).stack().copy(); }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return ModRecipes.SIFTING_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return ModRecipes.SIFTING_TYPE.get(); }
    @Override public boolean isSpecial() { return true; }

    public static class Serializer implements RecipeSerializer<SiftingRecipe> {
        @Override
        public SiftingRecipe fromJson(ResourceLocation id, JsonObject json) {
            List<Drop> drops = new ArrayList<>();
            for (JsonElement e : GsonHelper.getAsJsonArray(json, "results")) {
                JsonObject o = e.getAsJsonObject();
                float chance = Math.max(0F, Math.min(1F, GsonHelper.getAsFloat(o, "chance", 1F)));
                drops.add(new Drop(ShapedRecipe.itemStackFromJson(o), chance));
            }
            if (drops.size() > 4) throw new IllegalArgumentException("Le tamiseur n'a que 4 sorties : " + id);
            return new SiftingRecipe(id, Ingredient.fromJson(json.get("ingredient")), drops,
                    Math.max(1, GsonHelper.getAsInt(json, "time", 100)));
        }

        @Override
        public SiftingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            Ingredient ing = Ingredient.fromNetwork(buf);
            int n = buf.readVarInt();
            List<Drop> drops = new ArrayList<>();
            for (int i = 0; i < n; i++) drops.add(new Drop(buf.readItem(), buf.readFloat()));
            return new SiftingRecipe(id, ing, drops, buf.readVarInt());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, SiftingRecipe r) {
            r.ingredient.toNetwork(buf);
            buf.writeVarInt(r.drops.size());
            for (Drop d : r.drops) {
                buf.writeItem(d.stack());
                buf.writeFloat(d.chance());
            }
            buf.writeVarInt(r.time);
        }
    }
}
