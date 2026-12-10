package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.worldgen.XpBushFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, CrystaliumMod.MODID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> XP_BUSH_PATCH =
            FEATURES.register("xp_bush_patch", () -> new XpBushFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {}
}
