package fr.crystalium.item;

import fr.crystalium.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Pomme de combat. Le cooldown est posé côté serveur à la fin de la consommation ;
 * ServerPlayerGameMode#useItem refuse ensuite toute nouvelle utilisation pendant le cooldown,
 * donc un client modifié ne peut pas le contourner.
 */
public class CrystaliumAppleItem extends Item {
    public CrystaliumAppleItem(Properties props) {
        super(props);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof Player player) {
            int ticks = Config.APPLE_COOLDOWN_SECONDS.get() * 20;
            if (ticks > 0) player.getCooldowns().addCooldown(this, ticks);
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.crystalium.apple").withStyle(ChatFormatting.GRAY));
    }
}
