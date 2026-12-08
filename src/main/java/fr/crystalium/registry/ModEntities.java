package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.entity.PrimedCrystaliumTnt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CrystaliumMod.MODID);

    public static final RegistryObject<EntityType<PrimedCrystaliumTnt>> CRYSTALIUM_TNT = ENTITIES.register("crystalium_tnt",
            () -> EntityType.Builder.<PrimedCrystaliumTnt>of(PrimedCrystaliumTnt::new, MobCategory.MISC)
                    .fireImmune().sized(0.98F, 0.98F).clientTrackingRange(10).updateInterval(10)
                    .build(CrystaliumMod.MODID + ":crystalium_tnt"));

    private ModEntities() {}
}
