package fr.crystalium.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * Bâton d'effet (soin / vitesse / saut). Le cooldown est posé côté serveur et vérifié côté serveur
 * (ServerPlayerGameMode#useItem refuse un item en cooldown) : spammer le clic avec un client modifié ne sert à rien.
 */
public class EffectStickItem extends Item {
    private final Supplier<MobEffectInstance> effect;
    private final int cooldownSeconds;

    public EffectStickItem(Properties props, Supplier<MobEffectInstance> effect, int cooldownSeconds) {
        super(props);
        this.effect = effect;
        this.cooldownSeconds = cooldownSeconds;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            player.getCooldowns().addCooldown(this, cooldownSeconds * 20);
            player.addEffect(effect.get());
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.4F);
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public int getCooldownSeconds() { return cooldownSeconds; }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        MobEffectInstance e = effect.get();
        tooltip.add(Component.translatable(e.getDescriptionId()).append(" " + (e.getAmplifier() + 1))
                .withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("tooltip.crystalium.cooldown", cooldownSeconds).withStyle(ChatFormatting.GRAY));
    }
}
