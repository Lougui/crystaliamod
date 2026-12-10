package fr.crystalium.event;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.item.HangGliderItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Deltaplane.
 * - Client (joueur local) : limite la vitesse de chute et pousse vers l'avant.
 * - Serveur : remet la distance de chute à 0 UNIQUEMENT si la descente observée par le serveur est lente.
 *   Un client modifié qui chute vite en "tenant" le deltaplane prend donc ses dégâts normalement.
 *   Usure : 1 point toutes les 2 s de vol.
 */
@Mod.EventBusSubscriber(modid = CrystaliumMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GliderHandler {
    /** Descente maximale (blocs/tick, vue serveur) pour annuler la distance de chute. */
    public static final double SAFE_DESCENT = 0.5D;
    private static final Map<UUID, Double> LAST_Y = new HashMap<>();
    private static final Map<UUID, Integer> GLIDE_TICKS = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player p = event.player;
        if (p.level().isClientSide) {
            if (p.isLocalPlayer()) clientGlide(p);
            return;
        }
        Double last = LAST_Y.put(p.getUUID(), p.getY());
        if (!HangGliderItem.canGlide(p) || last == null) {
            GLIDE_TICKS.remove(p.getUUID());
            return;
        }
        serverGlideTick(p, p.getY() - last);
    }

    /** Logique serveur, testable : dy = déplacement vertical observé depuis le tick précédent. */
    public static void serverGlideTick(Player p, double dy) {
        if (dy > 0 || dy < -SAFE_DESCENT) return; // monte, ou chute rapide : rien d'offert
        p.resetFallDistance();
        int t = GLIDE_TICKS.merge(p.getUUID(), 1, Integer::sum);
        if (t % 40 == 0 && !p.getAbilities().instabuild) {
            InteractionHand hand = p.getMainHandItem().getItem() instanceof HangGliderItem ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack glider = p.getItemInHand(hand);
            glider.hurtAndBreak(1, p, pl -> pl.broadcastBreakEvent(hand));
        }
    }

    private static void clientGlide(Player p) {
        Vec3 v = p.getDeltaMovement();
        if (!HangGliderItem.canGlide(p) || v.y >= 0) return;
        Vec3 look = p.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        if (flat.lengthSqr() < 1.0E-4) flat = new Vec3(0, 0, 0);
        else flat = flat.normalize();
        double horizontal = Math.sqrt(v.x * v.x + v.z * v.z);
        double speed = Math.max(HangGliderItem.MIN_FORWARD, Math.min(HangGliderItem.MAX_FORWARD, horizontal));
        // mélange : on garde un peu d'inertie mais on suit le regard
        double nx = v.x * 0.3 + flat.x * speed * 0.7;
        double nz = v.z * 0.3 + flat.z * speed * 0.7;
        p.setDeltaMovement(nx, Math.max(v.y, HangGliderItem.FALL_SPEED), nz);
        p.resetFallDistance();
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_Y.remove(event.getEntity().getUUID());
        GLIDE_TICKS.remove(event.getEntity().getUUID());
    }

    private GliderHandler() {}
}
