package fr.crystalium.event;

import fr.crystalium.Config;
import fr.crystalium.CrystaliumMod;
import fr.crystalium.item.ModArmorItem;
import fr.crystalium.registry.ModArmorMaterials;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Bonus d'armure. Effets courts (« ambient », sans particules) rafraîchis chaque seconde :
 * retirer une pièce coupe le bonus en moins de 2 s, et on ne touche jamais aux effets
 * non-ambient (ceux d'une potion bue par le joueur restent intacts).
 */
@Mod.EventBusSubscriber(modid = CrystaliumMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ArmorHandler {
    /** La vision nocturne clignote sous 10 s : on la garde au-dessus de ce seuil. */
    public static final int NIGHT_VISION_TICKS = 300;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player p = event.player;
        if (event.phase != TickEvent.Phase.END || p.level().isClientSide) return;
        if (p.tickCount % 20 != 0) return;
        apply(p);
    }

    public static void apply(Player p) {
        if (Config.ARMOR_SET_BONUS.get()) {
            if (ModArmorItem.hasFullSet(p, ModArmorMaterials.CRYSTALIUM)) {
                p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 40, 0, true, false, true));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, true, false, true));
            }
            if (ModArmorItem.hasFullSet(p, ModArmorMaterials.IGNIUM)) {
                p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false, true));
            }
        }
        // Casque en Nébulite : vision nocturne (seule capacité de la Nébulite).
        MobEffectInstance nv = p.getEffect(MobEffects.NIGHT_VISION);
        if (ModArmorItem.wears(p, EquipmentSlot.HEAD, ModArmorMaterials.NEBULITE)) {
            if (nv == null || (nv.isAmbient() && nv.getDuration() < NIGHT_VISION_TICKS)) {
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_TICKS + 40, 0, true, false, true));
            }
        } else if (nv != null && nv.isAmbient() && nv.getDuration() > 40) {
            // casque retiré : on retire NOTRE vision nocturne (ambient), pas celle d'une potion
            p.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    private ArmorHandler() {}
}
