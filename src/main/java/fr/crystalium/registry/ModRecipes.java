package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.recipe.AlloyRecipe;
import fr.crystalium.recipe.CrushingRecipe;
import fr.crystalium.recipe.SiftingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, CrystaliumMod.MODID);
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, CrystaliumMod.MODID);

    public static final RegistryObject<RecipeType<CrushingRecipe>> CRUSHING_TYPE = TYPES.register("crushing",
            () -> RecipeType.simple(new ResourceLocation(CrystaliumMod.MODID, "crushing")));

    public static final RegistryObject<RecipeSerializer<CrushingRecipe>> CRUSHING_SERIALIZER =
            SERIALIZERS.register("crushing", CrushingRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<AlloyRecipe>> ALLOY_TYPE = TYPES.register("alloying",
            () -> RecipeType.simple(new ResourceLocation(CrystaliumMod.MODID, "alloying")));
    public static final RegistryObject<RecipeSerializer<AlloyRecipe>> ALLOY_SERIALIZER =
            SERIALIZERS.register("alloying", AlloyRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<SiftingRecipe>> SIFTING_TYPE = TYPES.register("sifting",
            () -> RecipeType.simple(new ResourceLocation(CrystaliumMod.MODID, "sifting")));
    public static final RegistryObject<RecipeSerializer<SiftingRecipe>> SIFTING_SERIALIZER =
            SERIALIZERS.register("sifting", SiftingRecipe.Serializer::new);

    private ModRecipes() {}
}
