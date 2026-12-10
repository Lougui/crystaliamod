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

    public static final RegistryObject<Item> AZURITE = simple("azurite");
    public static final RegistryObject<Item> AZURITE_CIRCUIT = simple("azurite_circuit");
    public static final RegistryObject<Item> IGNIUM_CRYSTAL = ITEMS.register("ignium_crystal",
            () -> new FuelItem(new Item.Properties(), 3200));
    public static final RegistryObject<Item> NEBULITE_SHARD = ITEMS.register("nebulite_shard",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> IGNISTEEL_INGOT = simple("ignisteel_ingot");
    public static final RegistryObject<Item> NEBULITE_INGOT = ITEMS.register("nebulite_ingot",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> INFUSED_CRYSTALIUM_INGOT = ITEMS.register("infused_crystalium_ingot",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));

    // --- Blocs ---
    public static final RegistryObject<Item> CRYSTALIUM_ORE = block(ModBlocks.CRYSTALIUM_ORE);
    public static final RegistryObject<Item> DEEPSLATE_CRYSTALIUM_ORE = block(ModBlocks.DEEPSLATE_CRYSTALIUM_ORE);
    public static final RegistryObject<Item> CRYSTALIUM_BLOCK = block(ModBlocks.CRYSTALIUM_BLOCK);
    public static final RegistryObject<Item> RAW_CRYSTALIUM_BLOCK = block(ModBlocks.RAW_CRYSTALIUM_BLOCK);
    public static final RegistryObject<Item> REINFORCED_OBSIDIAN = block(ModBlocks.REINFORCED_OBSIDIAN);
    public static final RegistryObject<Item> CRYSTALIUM_TNT = block(ModBlocks.CRYSTALIUM_TNT);
    public static final RegistryObject<Item> CRUSHER = block(ModBlocks.CRUSHER);
    public static final RegistryObject<Item> ALLOY_FURNACE = block(ModBlocks.ALLOY_FURNACE);
    public static final RegistryObject<Item> SIFTER = block(ModBlocks.SIFTER);
    public static final RegistryObject<Item> COLLECTOR = block(ModBlocks.COLLECTOR);
    public static final RegistryObject<Item> AZURITE_ORE = block(ModBlocks.AZURITE_ORE);
    public static final RegistryObject<Item> DEEPSLATE_AZURITE_ORE = block(ModBlocks.DEEPSLATE_AZURITE_ORE);
    public static final RegistryObject<Item> IGNIUM_ORE = block(ModBlocks.IGNIUM_ORE);
    public static final RegistryObject<Item> DEEPSLATE_IGNIUM_ORE = block(ModBlocks.DEEPSLATE_IGNIUM_ORE);
    public static final RegistryObject<Item> NETHER_IGNIUM_ORE = block(ModBlocks.NETHER_IGNIUM_ORE);
    public static final RegistryObject<Item> NEBULITE_ORE = block(ModBlocks.NEBULITE_ORE);
    public static final RegistryObject<Item> DEEPSLATE_NEBULITE_ORE = block(ModBlocks.DEEPSLATE_NEBULITE_ORE);
    public static final RegistryObject<Item> END_NEBULITE_ORE = block(ModBlocks.END_NEBULITE_ORE);
    public static final RegistryObject<Item> AZURITE_BLOCK = block(ModBlocks.AZURITE_BLOCK);
    public static final RegistryObject<Item> IGNIUM_BLOCK = ITEMS.register("ignium_block",
            () -> new FuelBlockItem(ModBlocks.IGNIUM_BLOCK.get(), new Item.Properties(), 3200 * 9));
    public static final RegistryObject<Item> NEBULITE_BLOCK = block(ModBlocks.NEBULITE_BLOCK);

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

    public static final RegistryObject<Item> INFUSED_CRYSTALIUM_SWORD = ITEMS.register("infused_crystalium_sword",
            () -> new InfusedSwordItem(ModTiers.INFUSED, 3, -2.4F, new Item.Properties().fireResistant().rarity(Rarity.EPIC)));

    // --- Armure ---
    public static final RegistryObject<Item> CRYSTALIUM_HELMET = armor("crystalium_helmet", ModArmorMaterials.CRYSTALIUM, ArmorItem.Type.HELMET);
    public static final RegistryObject<Item> CRYSTALIUM_CHESTPLATE = armor("crystalium_chestplate", ModArmorMaterials.CRYSTALIUM, ArmorItem.Type.CHESTPLATE);
    public static final RegistryObject<Item> CRYSTALIUM_LEGGINGS = armor("crystalium_leggings", ModArmorMaterials.CRYSTALIUM, ArmorItem.Type.LEGGINGS);
    public static final RegistryObject<Item> CRYSTALIUM_BOOTS = armor("crystalium_boots", ModArmorMaterials.CRYSTALIUM, ArmorItem.Type.BOOTS);

    // --- v1.2 : outils, marteaux et armures des autres minerais ---
    // Azurite (entre fer et diamant)
    public static final RegistryObject<Item> AZURITE_SWORD = sword("azurite_sword", ModTiers.AZURITE, false);
    public static final RegistryObject<Item> AZURITE_PICKAXE = pickaxe("azurite_pickaxe", ModTiers.AZURITE, false);
    public static final RegistryObject<Item> AZURITE_AXE = axe("azurite_axe", ModTiers.AZURITE, 6.0F, -3.1F, false);
    public static final RegistryObject<Item> AZURITE_SHOVEL = shovel("azurite_shovel", ModTiers.AZURITE, false);
    public static final RegistryObject<Item> AZURITE_HOE = hoe("azurite_hoe", ModTiers.AZURITE, -2, -1.0F, false);
    public static final RegistryObject<Item> AZURITE_HAMMER = hammer("azurite_hammer", ModTiers.AZURITE, false);
    public static final RegistryObject<Item> AZURITE_HELMET = armor("azurite_helmet", ModArmorMaterials.AZURITE, ArmorItem.Type.HELMET);
    public static final RegistryObject<Item> AZURITE_CHESTPLATE = armor("azurite_chestplate", ModArmorMaterials.AZURITE, ArmorItem.Type.CHESTPLATE);
    public static final RegistryObject<Item> AZURITE_LEGGINGS = armor("azurite_leggings", ModArmorMaterials.AZURITE, ArmorItem.Type.LEGGINGS);
    public static final RegistryObject<Item> AZURITE_BOOTS = armor("azurite_boots", ModArmorMaterials.AZURITE, ArmorItem.Type.BOOTS);
    // Ignium (entre diamant et netherite) - set complet : résistance au feu
    public static final RegistryObject<Item> IGNIUM_SWORD = sword("ignium_sword", ModTiers.IGNIUM, true);
    public static final RegistryObject<Item> IGNIUM_PICKAXE = pickaxe("ignium_pickaxe", ModTiers.IGNIUM, true);
    public static final RegistryObject<Item> IGNIUM_AXE = axe("ignium_axe", ModTiers.IGNIUM, 5.0F, -3.0F, true);
    public static final RegistryObject<Item> IGNIUM_SHOVEL = shovel("ignium_shovel", ModTiers.IGNIUM, true);
    public static final RegistryObject<Item> IGNIUM_HOE = hoe("ignium_hoe", ModTiers.IGNIUM, -3, 0.0F, true);
    public static final RegistryObject<Item> IGNIUM_HAMMER = hammer("ignium_hammer", ModTiers.IGNIUM, true);
    public static final RegistryObject<Item> IGNIUM_HELMET = armor("ignium_helmet", ModArmorMaterials.IGNIUM, ArmorItem.Type.HELMET);
    public static final RegistryObject<Item> IGNIUM_CHESTPLATE = armor("ignium_chestplate", ModArmorMaterials.IGNIUM, ArmorItem.Type.CHESTPLATE);
    public static final RegistryObject<Item> IGNIUM_LEGGINGS = armor("ignium_leggings", ModArmorMaterials.IGNIUM, ArmorItem.Type.LEGGINGS);
    public static final RegistryObject<Item> IGNIUM_BOOTS = armor("ignium_boots", ModArmorMaterials.IGNIUM, ArmorItem.Type.BOOTS);
    // Nébulite (juste sous le Crystalium : mêmes stats, seul le casque a un effet : vision nocturne)
    public static final RegistryObject<Item> NEBULITE_SWORD = sword("nebulite_sword", ModTiers.NEBULITE, true);
    public static final RegistryObject<Item> NEBULITE_PICKAXE = pickaxe("nebulite_pickaxe", ModTiers.NEBULITE, true);
    public static final RegistryObject<Item> NEBULITE_AXE = axe("nebulite_axe", ModTiers.NEBULITE, 5.0F, -3.0F, true);
    public static final RegistryObject<Item> NEBULITE_SHOVEL = shovel("nebulite_shovel", ModTiers.NEBULITE, true);
    public static final RegistryObject<Item> NEBULITE_HOE = hoe("nebulite_hoe", ModTiers.NEBULITE, -4, 0.0F, true);
    public static final RegistryObject<Item> NEBULITE_HAMMER = hammer("nebulite_hammer", ModTiers.NEBULITE, true);
    public static final RegistryObject<Item> NEBULITE_HELMET = armor("nebulite_helmet", ModArmorMaterials.NEBULITE, ArmorItem.Type.HELMET);
    public static final RegistryObject<Item> NEBULITE_CHESTPLATE = armor("nebulite_chestplate", ModArmorMaterials.NEBULITE, ArmorItem.Type.CHESTPLATE);
    public static final RegistryObject<Item> NEBULITE_LEGGINGS = armor("nebulite_leggings", ModArmorMaterials.NEBULITE, ArmorItem.Type.LEGGINGS);
    public static final RegistryObject<Item> NEBULITE_BOOTS = armor("nebulite_boots", ModArmorMaterials.NEBULITE, ArmorItem.Type.BOOTS);

    // --- v1.2 : utilitaires ---
    public static final RegistryObject<Item> XP_BUSH = block(ModBlocks.XP_BUSH);
    public static final RegistryObject<Item> X_BLOCK = ITEMS.register("x_block",
            () -> new BlockItem(ModBlocks.X_BLOCK.get(), new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> ELEVATOR = block(ModBlocks.ELEVATOR);
    public static final RegistryObject<Item> BASE_DETECTOR = ITEMS.register("base_detector",
            () -> new BaseDetectorItem(new Item.Properties().durability(1200).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> HANG_GLIDER = ITEMS.register("hang_glider",
            () -> new HangGliderItem(new Item.Properties().durability(600)));
    public static final RegistryObject<Item> HEAL_STICK = ITEMS.register("heal_stick",
            () -> new EffectStickItem(new Item.Properties().durability(32).rarity(Rarity.UNCOMMON),
                    () -> new MobEffectInstance(MobEffects.HEAL, 1, 1), 60));
    public static final RegistryObject<Item> SPEED_STICK = ITEMS.register("speed_stick",
            () -> new EffectStickItem(new Item.Properties().durability(32).rarity(Rarity.UNCOMMON),
                    () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 15 * 20, 1), 45));
    public static final RegistryObject<Item> JUMP_STICK = ITEMS.register("jump_stick",
            () -> new EffectStickItem(new Item.Properties().durability(32).rarity(Rarity.UNCOMMON),
                    () -> new MobEffectInstance(MobEffects.JUMP, 15 * 20, 1), 45));
    public static final RegistryObject<Item> RECIPE_BOOK = ITEMS.register("recipe_book",
            () -> new RecipeBookItem(new Item.Properties().stacksTo(1)));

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

    private static RegistryObject<Item> armor(String name, ModArmorMaterials material, ArmorItem.Type type) {
        Supplier<Item> s = () -> new ModArmorItem(material, type, props(material != ModArmorMaterials.AZURITE));
        return ITEMS.register(name, s);
    }

    private static Item.Properties props(boolean fireResistant) {
        return fireResistant ? new Item.Properties().fireResistant() : new Item.Properties();
    }

    private static RegistryObject<Item> sword(String name, Tier tier, boolean fire) {
        return ITEMS.register(name, () -> new SwordItem(tier, 3, -2.4F, props(fire)));
    }

    private static RegistryObject<Item> pickaxe(String name, Tier tier, boolean fire) {
        return ITEMS.register(name, () -> new PickaxeItem(tier, 1, -2.8F, props(fire)));
    }

    private static RegistryObject<Item> axe(String name, Tier tier, float dmg, float speed, boolean fire) {
        return ITEMS.register(name, () -> new AxeItem(tier, dmg, speed, props(fire)));
    }

    private static RegistryObject<Item> shovel(String name, Tier tier, boolean fire) {
        return ITEMS.register(name, () -> new ShovelItem(tier, 1.5F, -3.0F, props(fire)));
    }

    private static RegistryObject<Item> hoe(String name, Tier tier, int dmg, float speed, boolean fire) {
        return ITEMS.register(name, () -> new HoeItem(tier, dmg, speed, props(fire)));
    }

    /** Marteau : 3x la durabilité du palier (il casse jusqu'à 9 blocs par coup). */
    private static RegistryObject<Item> hammer(String name, Tier tier, boolean fire) {
        return ITEMS.register(name, () -> new HammerItem(tier, 4, -3.2F, props(fire).durability(tier.getUses() * 3)));
    }

    private ModItems() {}
}
