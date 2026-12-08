package fr.crystalium.event;

import fr.crystalium.Config;
import fr.crystalium.CrystaliumMod;
import fr.crystalium.item.HammerItem;
import fr.crystalium.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Minage 3x3 du marteau.
 *
 * Abus classiques des marteaux sur serveurs faction, et parade :
 *  - casser dans un claim ennemi en visant juste à côté : chaque bloc passe par
 *    ServerPlayerGameMode#destroyBlock, donc par BlockEvent.BreakEvent (et l'event Bukkit sur hybride)
 *    -> les protections de claim s'appliquent bloc par bloc ;
 *  - casser de l'obsidienne/bedrock en visant de la terre : ratio de dureté + dureté < 0 refusée + tag blacklist ;
 *  - casser des coffres/machines (dupe de contenu) : tout bloc avec block entity est ignoré ;
 *  - récursion infinie (destroyBlock relance BreakEvent) : verrou par joueur ;
 *  - marteau qui casse en cours de route : on s'arrête dès que l'item n'est plus le même ;
 *  - spawn protection / world border : Level#mayInteract.
 */
@Mod.EventBusSubscriber(modid = CrystaliumMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HammerHandler {
    private static final Set<UUID> BREAKING = new HashSet<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!Config.HAMMER_ENABLED.get() || player.isShiftKeyDown()) return;
        if (BREAKING.contains(player.getUUID())) return;

        ItemStack tool = player.getMainHandItem();
        if (!(tool.getItem() instanceof HammerItem)) return;

        BlockPos center = event.getPos();
        BlockState centerState = event.getState();
        if (!tool.isCorrectToolForDrops(centerState)) return;
        float centerHardness = centerState.getDestroySpeed(level, center);
        if (centerHardness < 0) return;
        float maxHardness = centerHardness * Config.HAMMER_HARDNESS_RATIO.get().floatValue();

        Direction face = hitFace(player, center);

        BREAKING.add(player.getUUID());
        try {
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if (a == 0 && b == 0) continue;
                    if (player.getMainHandItem() != tool || tool.isEmpty()) return; // marteau cassé/changé
                    BlockPos pos = offset(center, face, a, b);
                    if (!level.isLoaded(pos) || !level.mayInteract(player, pos)) continue;
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || level.getBlockEntity(pos) != null) continue;
                    if (state.is(ModTags.HAMMER_BLACKLIST)) continue;
                    float hardness = state.getDestroySpeed(level, pos);
                    if (hardness < 0 || hardness > maxHardness) continue;
                    if (!tool.isCorrectToolForDrops(state)) continue;
                    // Chemin vanilla complet : events de protection, drops, usure, stats.
                    player.gameMode.destroyBlock(pos);
                }
            }
        } finally {
            BREAKING.remove(player.getUUID());
        }
    }

    private static Direction hitFace(ServerPlayer player, BlockPos center) {
        HitResult hit = player.pick(player.getBlockReach() + 1.0D, 1.0F, false);
        if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK && bhr.getBlockPos().equals(center)) {
            return bhr.getDirection();
        }
        float pitch = player.getXRot();
        if (pitch > 45F) return Direction.UP;
        if (pitch < -45F) return Direction.DOWN;
        return player.getDirection().getOpposite();
    }

    private static BlockPos offset(BlockPos center, Direction face, int a, int b) {
        return switch (face.getAxis()) {
            case Y -> center.offset(a, 0, b);
            case X -> center.offset(0, a, b);
            case Z -> center.offset(a, b, 0);
        };
    }

    private HammerHandler() {}
}
