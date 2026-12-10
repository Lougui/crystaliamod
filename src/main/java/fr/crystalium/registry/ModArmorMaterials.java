package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public enum ModArmorMaterials implements ArmorMaterial {
    // nom, multiplicateur de durabilité, défense {bottes, jambières, plastron, casque}, enchant., robustesse, recul
    // Ordre de protection : fer < AZURITE < diamant < IGNIUM < netherite < NÉBULITE = CRYSTALIUM (stats identiques)
    AZURITE("azurite", 22, new int[]{2, 5, 7, 2}, 16, 1.0F, 0.0F, () -> ModItems.AZURITE.get()),
    IGNIUM("ignium", 35, new int[]{3, 6, 8, 3}, 14, 2.5F, 0.05F, () -> ModItems.IGNISTEEL_INGOT.get()),
    NEBULITE("nebulite", 42, new int[]{3, 6, 8, 3}, 18, 3.5F, 0.15F, () -> ModItems.NEBULITE_INGOT.get()),
    CRYSTALIUM("crystalium", 42, new int[]{3, 6, 8, 3}, 18, 3.5F, 0.15F, () -> ModItems.CRYSTALIUM_INGOT.get());

    // Ordre vanilla : BOOTS, LEGGINGS, CHESTPLATE, HELMET
    private static final int[] BASE_DURABILITY = {13, 15, 16, 11};

    private final String name;
    private final int durabilityMultiplier;
    private final int[] defense; // boots, leggings, chestplate, helmet
    private final int enchantability;
    private final float toughness;
    private final float knockbackResistance;
    private final java.util.function.Supplier<net.minecraft.world.item.Item> repair;

    ModArmorMaterials(String name, int durabilityMultiplier, int[] defense, int enchantability, float toughness, float kb,
                      java.util.function.Supplier<net.minecraft.world.item.Item> repair) {
        this.repair = repair;
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.defense = defense;
        this.enchantability = enchantability;
        this.toughness = toughness;
        this.knockbackResistance = kb;
    }

    private static int index(ArmorItem.Type type) {
        return switch (type) {
            case BOOTS -> 0;
            case LEGGINGS -> 1;
            case CHESTPLATE -> 2;
            case HELMET -> 3;
        };
    }

    @Override public int getDurabilityForType(ArmorItem.Type type) { return BASE_DURABILITY[index(type)] * durabilityMultiplier; }
    @Override public int getDefenseForType(ArmorItem.Type type) { return defense[index(type)]; }
    @Override public int getEnchantmentValue() { return enchantability; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(repair.get()); }
    @Override public String getName() { return CrystaliumMod.MODID + ":" + name; }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return knockbackResistance; }
}
