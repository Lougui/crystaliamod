package fr.crystalium.item;

import fr.crystalium.Config;
import fr.crystalium.menu.BackpackMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Sacoche en Crystalium (27 emplacements).
 *
 * Le contenu vit dans le NBT de l'item. C'est l'objet le plus "dupable" d'un serveur moddé,
 * d'où les règles suivantes (détaillées dans {@link BackpackMenu}) :
 *  - ouverture uniquement depuis la main principale ;
 *  - le menu n'est valide QUE si la main principale contient exactement la même instance
 *    d'ItemStack et qu'elle n'est pas vide (un drop via paquet laisse une pile à 0 au même endroit) ;
 *  - l'emplacement de la sacoche est verrouillé (clic, shift-clic, touche numérique, double-clic, drop) ;
 *  - pas de sacoche dans une sacoche, pas de shulker, pas d'item porteur d'un inventaire (NBT bomb).
 */
public class BackpackItem extends Item {
    public static final int SIZE = 27;

    public BackpackItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (!Config.BACKPACK_ENABLED.get()) {
                sp.displayClientMessage(Component.translatable("message.crystalium.backpack_disabled").withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.fail(stack);
            }
            if (stack.getCount() != 1) return InteractionResultHolder.fail(stack);
            final int slot = sp.getInventory().selected;
            NetworkHooks.openScreen(sp,
                    new SimpleMenuProvider((id, inv, p) -> new BackpackMenu(id, inv, stack, slot), stack.getHoverName()),
                    buf -> buf.writeVarInt(slot));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false; // pas dans une shulker / bundle / sacoche
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int count = 0;
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("Items", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
            count = list.size();
        }
        tooltip.add(Component.translatable("tooltip.crystalium.backpack", count, SIZE).withStyle(ChatFormatting.GRAY));
    }
}
