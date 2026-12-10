package fr.crystalium.guide;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.recipe.AlloyRecipe;
import fr.crystalium.recipe.CrushingRecipe;
import fr.crystalium.recipe.SiftingRecipe;
import fr.crystalium.registry.ModItems;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.registries.RegistryObject;

import java.util.*;

/**
 * Données du livre de recettes, calculées à partir du RecipeManager (donc toujours à jour, y compris si
 * un admin modifie les recettes par datapack). Code commun : utilisé par l'écran client et par les tests.
 */
public final class RecipeBookData {
    public enum Kind { SHAPED, SHAPELESS, SMELTING, BLASTING, CRUSHING, ALLOYING, SIFTING }

    /**
     * @param inputs  une liste d'alternatives par case (vide = case vide)
     * @param width   largeur de la grille pour SHAPED (sinon 0)
     * @param outputs sorties (plusieurs pour le tamiseur)
     * @param chances probabilité de chaque sortie (1 pour les recettes fixes)
     */
    public record Entry(ResourceLocation id, Kind kind, List<List<ItemStack>> inputs, int width,
                        List<ItemStack> outputs, float[] chances, int time) {}

    /** Recettes groupées par item produit, dans l'ordre de l'onglet créatif du mod. */
    public static LinkedHashMap<Item, List<Entry>> collect(RecipeManager manager, RegistryAccess access) {
        Map<Item, List<Entry>> byItem = new HashMap<>();
        List<Recipe<?>> recipes = new ArrayList<>(manager.getRecipes());
        recipes.sort(Comparator.comparing(r -> r.getId().toString()));
        for (Recipe<?> recipe : recipes) {
            if (!recipe.getId().getNamespace().equals(CrystaliumMod.MODID)) continue;
            Entry e = toEntry(recipe, access);
            if (e == null) continue;
            for (ItemStack out : e.outputs()) {
                List<Entry> list = byItem.computeIfAbsent(out.getItem(), k -> new ArrayList<>());
                if (!list.contains(e)) list.add(e);
            }
        }
        LinkedHashMap<Item, List<Entry>> ordered = new LinkedHashMap<>();
        for (RegistryObject<Item> ro : ModItems.ITEMS.getEntries()) {
            List<Entry> l = byItem.remove(ro.get());
            if (l != null) ordered.put(ro.get(), l);
        }
        byItem.entrySet().stream()
                .sorted(Comparator.comparing(en -> en.getKey().getDescriptionId()))
                .forEach(en -> ordered.put(en.getKey(), en.getValue()));
        return ordered;
    }

    static Entry toEntry(Recipe<?> recipe, RegistryAccess access) {
        ResourceLocation id = recipe.getId();
        if (recipe instanceof CrushingRecipe c) {
            return new Entry(id, Kind.CRUSHING, List.of(items(c.getIngredient(), 1)), 0,
                    List.of(c.getResultItem(access)), new float[]{1}, c.getTime());
        }
        if (recipe instanceof AlloyRecipe a) {
            return new Entry(id, Kind.ALLOYING, List.of(items(a.getInputA(), a.getCountA()), items(a.getInputB(), a.getCountB())),
                    0, List.of(a.getResultItem(access)), new float[]{1}, a.getTime());
        }
        if (recipe instanceof SiftingRecipe s) {
            List<ItemStack> outs = new ArrayList<>();
            float[] ch = new float[s.getDrops().size()];
            for (int i = 0; i < ch.length; i++) {
                outs.add(s.getDrops().get(i).stack().copy());
                ch[i] = s.getDrops().get(i).chance();
            }
            return new Entry(id, Kind.SIFTING, List.of(items(s.getIngredient(), 1)), 0, outs, ch, s.getTime());
        }
        if (recipe instanceof AbstractCookingRecipe cook) {
            Kind k = recipe.getType() == RecipeType.BLASTING ? Kind.BLASTING : Kind.SMELTING;
            if (recipe.getType() != RecipeType.BLASTING && recipe.getType() != RecipeType.SMELTING) return null;
            return new Entry(id, k, List.of(items(cook.getIngredients().get(0), 1)), 0,
                    List.of(cook.getResultItem(access)), new float[]{1}, cook.getCookingTime());
        }
        if (recipe instanceof CraftingRecipe craft) {
            ItemStack out = craft.getResultItem(access);
            if (out.isEmpty()) return null;
            NonNullList<Ingredient> ings = craft.getIngredients();
            List<List<ItemStack>> inputs = new ArrayList<>();
            for (Ingredient ing : ings) inputs.add(items(ing, 1));
            if (craft instanceof IShapedRecipe<?> shaped) {
                return new Entry(id, Kind.SHAPED, inputs, shaped.getRecipeWidth(), List.of(out), new float[]{1}, 0);
            }
            return new Entry(id, Kind.SHAPELESS, inputs, 0, List.of(out), new float[]{1}, 0);
        }
        return null;
    }

    private static List<ItemStack> items(Ingredient ing, int count) {
        List<ItemStack> list = new ArrayList<>();
        for (ItemStack s : ing.getItems()) {
            ItemStack c = s.copy();
            c.setCount(count);
            list.add(c);
        }
        return list;
    }

    private RecipeBookData() {}
}
