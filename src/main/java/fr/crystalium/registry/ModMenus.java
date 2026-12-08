package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.menu.*;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, CrystaliumMod.MODID);

    public static final RegistryObject<MenuType<CrusherMenu>> CRUSHER = MENUS.register("crusher",
            () -> IForgeMenuType.create(CrusherMenu::new));

    public static final RegistryObject<MenuType<BackpackMenu>> BACKPACK = MENUS.register("backpack",
            () -> IForgeMenuType.create(BackpackMenu::new));

    public static final RegistryObject<MenuType<AlloyFurnaceMenu>> ALLOY_FURNACE = MENUS.register("alloy_furnace",
            () -> IForgeMenuType.create(AlloyFurnaceMenu::new));
    public static final RegistryObject<MenuType<SifterMenu>> SIFTER = MENUS.register("sifter",
            () -> IForgeMenuType.create(SifterMenu::new));
    public static final RegistryObject<MenuType<CollectorMenu>> COLLECTOR = MENUS.register("collector",
            () -> IForgeMenuType.create(CollectorMenu::new));

    private ModMenus() {}
}
