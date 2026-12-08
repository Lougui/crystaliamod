package fr.crystalium.client;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.menu.AbstractMachineMenu;
import net.minecraft.world.inventory.MenuType;
import fr.crystalium.registry.ModEntities;
import fr.crystalium.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = CrystaliumMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            machine(ModMenus.CRUSHER.get(), "crusher", 56, 36, 79, 34);
            machine(ModMenus.ALLOY_FURNACE.get(), "alloy_furnace", 47, 36, 79, 34);
            machine(ModMenus.SIFTER.get(), "sifter", 56, 36, 82, 34);
            MenuScreens.register(ModMenus.COLLECTOR.get(), CollectorScreen::new);
            MenuScreens.register(ModMenus.BACKPACK.get(), BackpackScreen::new);
        });
    }

    private static <M extends AbstractMachineMenu> void machine(MenuType<M> type, String tex, int fx, int fy, int ax, int ay) {
        MenuScreens.<M, MachineScreen<M>>register(type, (m, i, t) -> new MachineScreen<>(m, i, t, tex, fx, fy, ax, ay));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CRYSTALIUM_TNT.get(), CrystaliumTntRenderer::new);
    }

    private ClientSetup() {}
}
