package fr.crystalium.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Deltaplane : tenu dans une main pendant une chute, il ralentit la descente et fait planer vers l'avant.
 * Accroupi = on replie les ailes (chute normale).
 * Le mouvement est calculé par le client (comme toute la physique du joueur en vanilla) ; le serveur ne fait
 * qu'annuler les dégâts de chute s'il OBSERVE une descente lente (voir GliderHandler).
 */
public class HangGliderItem extends Item {
    /** Vitesse verticale maximale en planant (blocs/tick). */
    public static final double FALL_SPEED = -0.08D;
    public static final double MIN_FORWARD = 0.28D;
    public static final double MAX_FORWARD = 0.55D;

    public HangGliderItem(Properties props) {
        super(props);
    }

    public static boolean isHolding(Player p) {
        return p.getMainHandItem().getItem() instanceof HangGliderItem || p.getOffhandItem().getItem() instanceof HangGliderItem;
    }

    /** Conditions communes client / serveur (hors vitesse). */
    public static boolean canGlide(Player p) {
        return isHolding(p) && !p.onGround() && !p.isInWater() && !p.isInLava() && !p.isFallFlying()
                && !p.getAbilities().flying && !p.isPassenger() && !p.isShiftKeyDown() && !p.onClimbable()
                && !p.isSpectator();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.crystalium.hang_glider").withStyle(ChatFormatting.GRAY));
    }
}
