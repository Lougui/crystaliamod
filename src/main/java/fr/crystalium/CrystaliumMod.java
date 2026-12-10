package fr.crystalium;

import com.mojang.logging.LogUtils;
import fr.crystalium.registry.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Crystalium Faction - contenu PvP Faction moddé.
 *
 * Toutes les mécaniques ont été écrites avec une règle simple : un objet ne doit
 * jamais exister à deux endroits en même temps. Voir ANTI_DUPE.md à la racine du projet.
 */
@Mod(CrystaliumMod.MODID)
public class CrystaliumMod {
    public static final String MODID = "crystalium";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CrystaliumMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModRecipes.SERIALIZERS.register(modBus);
        ModRecipes.TYPES.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModFeatures.FEATURES.register(modBus);
        fr.crystalium.network.ModNetwork.register();

        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, Config.SPEC);
    }
}
