package fr.crystalium.item;

import fr.crystalium.registry.ModArmorMaterials;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Armure des minerais du mod. Les bonus sont appliqués côté serveur par ArmorHandler. */
public class ModArmorItem extends ArmorItem {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public ModArmorItem(ArmorMaterial material, Type type, Properties props) {
        super(material, type, props);
    }

    /** Vrai si les 4 pièces portées sont de CE matériau (mélanger les sets ne donne aucun bonus). */
    public static boolean hasFullSet(Player player, ArmorMaterial material) {
        for (EquipmentSlot slot : SLOTS) {
            if (!(player.getItemBySlot(slot).getItem() instanceof ArmorItem a) || a.getMaterial() != material) return false;
        }
        return true;
    }

    public static boolean wears(Player player, EquipmentSlot slot, ArmorMaterial material) {
        return player.getItemBySlot(slot).getItem() instanceof ArmorItem a && a.getMaterial() == material;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (getMaterial() == ModArmorMaterials.CRYSTALIUM) {
            tooltip.add(Component.translatable("tooltip.crystalium.armor_set").withStyle(ChatFormatting.AQUA));
        } else if (getMaterial() == ModArmorMaterials.IGNIUM) {
            tooltip.add(Component.translatable("tooltip.crystalium.armor_set.ignium").withStyle(ChatFormatting.GOLD));
        } else if (getMaterial() == ModArmorMaterials.NEBULITE && getType() == Type.HELMET) {
            tooltip.add(Component.translatable("tooltip.crystalium.nebulite_helmet").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
