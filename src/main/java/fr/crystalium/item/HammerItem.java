package fr.crystalium.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Marteau en Crystalium : mine en 3x3. Toute la logique de zone est dans
 * {@link fr.crystalium.event.HammerHandler} (côté serveur, bloc par bloc via le chemin vanilla).
 */
public class HammerItem extends PickaxeItem {
    public HammerItem(Tier tier, int attackDamage, float attackSpeed, Properties props) {
        super(tier, attackDamage, attackSpeed, props);
    }

    /** Plus lent qu'une pioche : on casse 9 blocs à la fois. */
    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return super.getDestroySpeed(stack, state) * 0.4F;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.crystalium.hammer").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.crystalium.hammer.sneak").withStyle(ChatFormatting.DARK_GRAY));
    }
}
