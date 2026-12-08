package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.menu.BackpackMenu;
import fr.crystalium.menu.CrusherMenu;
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

    private ModMenus() {}
}
