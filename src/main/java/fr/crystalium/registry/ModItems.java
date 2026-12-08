package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.item.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CrystaliumMod.MODID);

    // --- Ressources ---
    public static final RegistryObject<Item> RAW_CRYSTALIUM = simple("raw_crystalium");
    public static final RegistryObject<Item> CRYSTALIUM_DUST = simple("crystalium_dust");
    public static final RegistryObject<Item> CRYSTALIUM_INGOT = simple("crystalium_ingot");
    public static final RegistryObject<Item> CRYSTALIUM_NUGGET = simple("crystalium_nugget");

    // --- Blocs ---
    public static final RegistryObject<Item> CRYSTALIUM_ORE = block(ModBlocks.CRYSTALIUM_ORE);
    public static final RegistryObject<Item> DEEPSLATE_CRYSTALIUM_ORE = block(ModBlocks.DEEPSLATE_CRYSTALIUM_ORE);
    public static final RegistryObject<Item> CRYSTALIUM_BLOCK = block(ModBlocks.CRYSTALIUM_BLOCK);
    public static final RegistryObject<Item> RAW_CRYSTALIUM_BLOCK = block(ModBlocks.RAW_CRYSTALIUM_BLOCK);
    public static final RegistryObject<Item> REINFORCED_OBSIDIAN = block(ModBlocks.REINFORCED_OBSIDIAN);
    public static final RegistryObject<Item> CRYSTALIUM_TNT = block(ModBlocks.CRYSTALIUM_TNT);
    public static final RegistryObject<Item> CRUSHER = block(ModBlocks.CRUSHER);

    // --- Outils ---
    public static final RegistryObject<Item> CRYSTALIUM_SWORD = ITEMS.register("crystalium_sword",
            () -> new SwordItem(ModTiers.CRYSTALIUM, 3, -2.4F, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> CRYSTALIUM_PICKAXE = ITEMS.register("crystalium_pickaxe",
            () -> new PickaxeItem(ModTiers.CRYSTALIUM, 1, -2.8F, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> CRYSTALIUM_AXE = ITEMS.register("crystalium_axe",
            () -> new AxeItem(ModTiers.CRYSTALIUM, 5.0F, -3.0F, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> CRYSTALIUM_SHOVEL = ITEMS.register("crystalium_shovel",
            () -> new ShovelItem(ModTiers.CRYSTALIUM, 1.5F, -3.0F, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> CRYSTALIUM_HOE = ITEMS.register("crystalium_hoe",
            () -> new HoeItem(ModTiers.CRYSTALIUM, -4, 0.0F, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> CRYSTALIUM_HAMMER = ITEMS.register("crystalium_hammer",
            () -> new HammerItem(ModTiers.CRYSTALIUM, 4, -3.2F,
                    new Item.Properties().fireResistant().durability(ModTiers.CRYSTALIUM.getUses() * 3)));

    // --- Armure ---
    public static final RegistryObject<Item> CRYSTALIUM_HELMET = armor("crystalium_helmet", ArmorItem.Type.HELMET);
    public static final RegistryObject<Item> CRYSTALIUM_CHESTPLATE = armor("crystalium_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final RegistryObject<Item> CRYSTALIUM_LEGGINGS = armor("crystalium_leggings", ArmorItem.Type.LEGGINGS);
    public static final RegistryObject<Item> CRYSTALIUM_BOOTS = armor("crystalium_boots", ArmorItem.Type.BOOTS);

    // --- Divers ---
    public static final RegistryObject<Item> CRYSTALIUM_APPLE = ITEMS.register("crystalium_apple",
            () -> new CrystaliumAppleItem(new Item.Properties().rarity(Rarity.EPIC).food(new FoodProperties.Builder()
                    .nutrition(4).saturationMod(1.2F).alwaysEat()
                    .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200, 1), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 2400, 2), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 0), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200, 0), 1.0F)
                    .build())));

    public static final RegistryObject<Item> CRYSTALIUM_BACKPACK = ITEMS.register("crystalium_backpack",
            () -> new BackpackItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE)));

    private static RegistryObject<Item> simple(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> block(RegistryObject<? extends Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static RegistryObject<Item> armor(String name, ArmorItem.Type type) {
        Supplier<Item> s = () -> new CrystaliumArmorItem(ModArmorMaterials.CRYSTALIUM, type, new Item.Properties().fireResistant());
        return ITEMS.register(name, s);
    }

    private ModItems() {}
}
