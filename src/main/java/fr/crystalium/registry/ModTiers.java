package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;

import java.util.List;

/**
 * Ordre des paliers (du plus faible au plus fort) :
 * fer < AZURITE < diamant < IGNIUM < netherite < NÉBULITE < CRYSTALIUM < crystalium infusé.
 * La Nébulite a EXACTEMENT les stats du Crystalium (seuls les bonus spéciaux diffèrent).
 */
public final class ModTiers {
    public static final Tier AZURITE = TierSortingRegistry.registerTier(
            new ForgeTier(2, 600, 7.0F, 2.5F, 16, ModTags.NEEDS_AZURITE_TOOL,
                    () -> Ingredient.of(ModItems.AZURITE.get())),
            new ResourceLocation(CrystaliumMod.MODID, "azurite"),
            List.of(Tiers.IRON), List.of(Tiers.DIAMOND));

    public static final Tier IGNIUM = TierSortingRegistry.registerTier(
            new ForgeTier(3, 1900, 8.5F, 3.5F, 14, ModTags.NEEDS_IGNIUM_TOOL,
                    () -> Ingredient.of(ModItems.IGNISTEEL_INGOT.get())),
            new ResourceLocation(CrystaliumMod.MODID, "ignium"),
            List.of(Tiers.DIAMOND), List.of(Tiers.NETHERITE));

    /** Juste sous le Crystalium : mêmes durabilité / vitesse / dégâts / enchantabilité. */
    public static final Tier NEBULITE = TierSortingRegistry.registerTier(
            new ForgeTier(4, 2800, 10.0F, 4.5F, 18, ModTags.NEEDS_NEBULITE_TOOL,
                    () -> Ingredient.of(ModItems.NEBULITE_INGOT.get())),
            new ResourceLocation(CrystaliumMod.MODID, "nebulite"),
            List.of(Tiers.NETHERITE), List.of());

    /** Au-dessus de la netherite : c'est le palier "end-game" du serveur. */
    public static final Tier CRYSTALIUM = TierSortingRegistry.registerTier(
            new ForgeTier(5, 2800, 10.0F, 4.5F, 18, ModTags.NEEDS_CRYSTALIUM_TOOL,
                    () -> Ingredient.of(ModItems.CRYSTALIUM_INGOT.get())),
            new ResourceLocation(CrystaliumMod.MODID, "crystalium"),
            List.of(NEBULITE), List.of());

    /** Crystalium infusé (fonderie : Crystalium + Nébulite). */
    public static final Tier INFUSED = TierSortingRegistry.registerTier(
            new ForgeTier(6, 3600, 11.0F, 5.5F, 20, ModTags.NEEDS_CRYSTALIUM_TOOL,
                    () -> Ingredient.of(ModItems.INFUSED_CRYSTALIUM_INGOT.get())),
            new ResourceLocation(CrystaliumMod.MODID, "infused_crystalium"),
            List.of(CRYSTALIUM), List.of());

    private ModTiers() {}
}
