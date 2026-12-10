package fr.crystalium.recipe;

import com.google.gson.JsonObject;
import fr.crystalium.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

/**
 * Recette de la fonderie : 2 entrées (avec quantités) -> 1 sortie. L'ordre des emplacements est libre.
 *
 * Piège classique (et exploitable) : vérifier la recette dans un sens et consommer dans l'autre.
 * Ex : "1 Crystalium + 2 Nébulite" avec les emplacements inversés -> on vérifie "2 Nébulite en B"
 * mais on retire 1 en A et 2 en B... -> on obtient l'alliage pour 1 seule Nébulite.
 * -> {@link #orientation} calcule UNE fois le sens, et la consommation utilise ce même résultat.
 */
public class AlloyRecipe implements Recipe<Container> {
    public static final int NONE = -1, NORMAL = 0, SWAPPED = 1;

    private final ResourceLocation id;
    private final Ingredient a, b;
    private final int countA, countB;
    private final ItemStack result;
    private final int time;

    public AlloyRecipe(ResourceLocation id, Ingredient a, int countA, Ingredient b, int countB, ItemStack result, int time) {
        this.id = id;
        this.a = a;
        this.countA = countA;
        this.b = b;
        this.countB = countB;
        this.result = result;
        this.time = time;
    }

    /** NORMAL si (s0=A, s1=B), SWAPPED si (s0=B, s1=A), NONE sinon. Quantités comprises. */
    public int orientation(ItemStack s0, ItemStack s1) {
        if (a.test(s0) && s0.getCount() >= countA && b.test(s1) && s1.getCount() >= countB) return NORMAL;
        if (b.test(s0) && s0.getCount() >= countB && a.test(s1) && s1.getCount() >= countA) return SWAPPED;
        return NONE;
    }

    /** Quantité à retirer de l'emplacement 0 puis 1 pour un sens donné. */
    public int[] consumption(int orientation) {
        return orientation == NORMAL ? new int[]{countA, countB} : new int[]{countB, countA};
    }

    public boolean usesItem(ItemStack stack) {
        return a.test(stack) || b.test(stack);
    }

    public int getTime() { return time; }
    public Ingredient getInputA() { return a; }
    public Ingredient getInputB() { return b; }
    public int getCountA() { return countA; }
    public int getCountB() { return countB; }
    public ItemStack getResult() { return result.copy(); }

    @Override
    public boolean matches(Container c, Level level) {
        return orientation(c.getItem(0), c.getItem(1)) != NONE;
    }

    @Override public ItemStack assemble(Container c, RegistryAccess access) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(RegistryAccess access) { return result.copy(); }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return ModRecipes.ALLOY_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return ModRecipes.ALLOY_TYPE.get(); }
    @Override public boolean isSpecial() { return true; }

    public static class Serializer implements RecipeSerializer<AlloyRecipe> {
        @Override
        public AlloyRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonObject ia = GsonHelper.getAsJsonObject(json, "input_a");
            JsonObject ib = GsonHelper.getAsJsonObject(json, "input_b");
            return new AlloyRecipe(id,
                    Ingredient.fromJson(ia.get("ingredient")), Math.max(1, GsonHelper.getAsInt(ia, "count", 1)),
                    Ingredient.fromJson(ib.get("ingredient")), Math.max(1, GsonHelper.getAsInt(ib, "count", 1)),
                    ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")),
                    Math.max(1, GsonHelper.getAsInt(json, "time", 200)));
        }

        @Override
        public AlloyRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            Ingredient a = Ingredient.fromNetwork(buf);
            int ca = buf.readVarInt();
            Ingredient b = Ingredient.fromNetwork(buf);
            int cb = buf.readVarInt();
            return new AlloyRecipe(id, a, ca, b, cb, buf.readItem(), buf.readVarInt());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, AlloyRecipe r) {
            r.a.toNetwork(buf);
            buf.writeVarInt(r.countA);
            r.b.toNetwork(buf);
            buf.writeVarInt(r.countB);
            buf.writeItem(r.result);
            buf.writeVarInt(r.time);
        }
    }
}
