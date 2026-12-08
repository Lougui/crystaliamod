package fr.crystalium.event;

import fr.crystalium.Config;
import fr.crystalium.CrystaliumMod;
import fr.crystalium.item.CrystaliumArmorItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CrystaliumMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ArmorHandler {

    /** Effets courts rafraîchis chaque seconde : retirer une pièce coupe le bonus en moins de 2 s. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (event.player.tickCount % 20 != 0 || !Config.ARMOR_SET_BONUS.get()) return;
        if (CrystaliumArmorItem.hasFullSet(event.player)) {
            event.player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 40, 0, true, false, true));
            event.player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, true, false, true));
        }
    }

    private ArmorHandler() {}
}
