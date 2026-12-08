package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;

import java.util.List;

public final class ModTiers {
    /** Au-dessus de la netherite : c'est le palier "end-game" du serveur. */
    public static final Tier CRYSTALIUM = TierSortingRegistry.registerTier(
            new ForgeTier(5, 2800, 10.0F, 4.5F, 18, ModTags.NEEDS_CRYSTALIUM_TOOL,
                    () -> Ingredient.of(ModItems.CRYSTALIUM_INGOT.get())),
            new ResourceLocation(CrystaliumMod.MODID, "crystalium"),
            List.of(Tiers.NETHERITE), List.of());

    /** Crystalium infusé (fonderie : Crystalium + Nébulite). */
    public static final Tier INFUSED = TierSortingRegistry.registerTier(
            new ForgeTier(6, 3600, 11.0F, 5.5F, 20, ModTags.NEEDS_CRYSTALIUM_TOOL,
                    () -> Ingredient.of(ModItems.INFUSED_CRYSTALIUM_INGOT.get())),
            new ResourceLocation(CrystaliumMod.MODID, "infused_crystalium"),
            List.of(CRYSTALIUM), List.of());

    private ModTiers() {}
}
