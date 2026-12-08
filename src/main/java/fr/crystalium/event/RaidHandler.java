package fr.crystalium.event;

import fr.crystalium.Config;
import fr.crystalium.CrystaliumMod;
import fr.crystalium.block.ReinforcedObsidianBlock;
import fr.crystalium.entity.PrimedCrystaliumTnt;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

@Mod.EventBusSubscriber(modid = CrystaliumMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RaidHandler {

    /**
     * LOWEST : on passe APRÈS les mods de protection (claims) qui retirent leurs blocs de la liste.
     * On ne touche qu'aux blocs encore présents dans la liste -> aucune bypass de claim possible.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDetonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!event.getExplosion().interactsWithBlocks()) return; // mobGriefing=false, explosions "KEEP"

        int hits = event.getExplosion().getDirectSourceEntity() instanceof PrimedCrystaliumTnt
                ? Config.OBSIDIAN_HITS_CRYSTALIUM_TNT.get()
                : Config.OBSIDIAN_HITS_VANILLA.get();

        Set<BlockPos> seen = new HashSet<>();
        Iterator<BlockPos> it = event.getAffectedBlocks().iterator();
        while (it.hasNext()) {
            BlockPos pos = it.next();
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ReinforcedObsidianBlock) {
                it.remove(); // l'explosion ne la casse pas d'un coup : elle prend des dégâts
                if (seen.add(pos.immutable())) {
                    ReinforcedObsidianBlock.damage(level, pos, state, hits);
                }
            }
        }
    }

    private RaidHandler() {}
}
