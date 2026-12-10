package fr.crystalium.event;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Ascenseur : sauter sur un bloc ascenseur téléporte sur l'ascenseur suivant au-dessus (même colonne),
 * s'accroupir téléporte sur celui du dessous.
 *
 * Anti-abus :
 *  - même colonne X/Z, portée limitée (MAX_DISTANCE) ;
 *  - la destination doit avoir 2 blocs SANS collision au-dessus : impossible de se téléporter DANS un mur ;
 *  - "poser un ascenseur sous la base ennemie pour arriver sur le sien" : la source et la destination sont dans
 *    la MÊME colonne, donc le même chunk. Les claims de faction couvrent toute la hauteur d'un chunk : l'attaquant
 *    ne peut pas poser son ascenseur dans le chunk claim. (Sur un système de claims non vertical, ce n'est plus
 *    vrai : voir ANTI_DUPE.md) ;
 *  - jamais de chargement de chunk, aucune monture/passager, petit cooldown ;
 *  - tout est décidé côté serveur.
 */
@Mod.EventBusSubscriber(modid = CrystaliumMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ElevatorHandler {
    public static final int MAX_DISTANCE = 24;
    private static final int COOLDOWN_TICKS = 8;
    private static final Map<UUID, Long> LAST_USE = new HashMap<>();
    private static final Set<UUID> WAS_SNEAKING = new HashSet<>();

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) tryMove(player, true);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.isShiftKeyDown()) {
            if (WAS_SNEAKING.add(player.getUUID())) tryMove(player, false); // front montant uniquement
        } else {
            WAS_SNEAKING.remove(player.getUUID());
        }
    }

    /** @return true si le joueur a été téléporté. */
    public static boolean tryMove(ServerPlayer player, boolean up) {
        if (player.isPassenger() || player.isVehicle() || player.isSpectator()) return false;
        Level level = player.level();
        BlockPos feet = player.blockPosition();
        BlockPos standing = level.getBlockState(feet).is(ModBlocks.ELEVATOR.get()) ? feet : feet.below();
        if (!level.getBlockState(standing).is(ModBlocks.ELEVATOR.get())) return false;
        long now = level.getGameTime();
        Long last = LAST_USE.get(player.getUUID());
        if (last != null && now - last < COOLDOWN_TICKS) return false;
        BlockPos target = findTarget(level, standing, up);
        if (target == null) return false;
        LAST_USE.put(player.getUUID(), now);
        player.teleportTo(player.getX(), target.getY() + 1.0D, player.getZ());
        player.resetFallDistance();
        level.playSound(null, target.above(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.4F, up ? 1.6F : 1.2F);
        return true;
    }

    public static @Nullable BlockPos findTarget(Level level, BlockPos from, boolean up) {
        int step = up ? 1 : -1;
        for (int d = 1; d <= MAX_DISTANCE; d++) {
            BlockPos p = from.offset(0, d * step, 0);
            if (level.isOutsideBuildHeight(p) || !level.isLoaded(p)) return null;
            if (level.getBlockState(p).is(ModBlocks.ELEVATOR.get()) && hasRoom(level, p)) return p;
        }
        return null;
    }

    private static boolean hasRoom(Level level, BlockPos elevator) {
        for (int i = 1; i <= 2; i++) {
            BlockPos p = elevator.above(i);
            BlockState s = level.getBlockState(p);
            if (!s.getCollisionShape(level, p).isEmpty()) return false;
        }
        return true;
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_USE.remove(event.getEntity().getUUID());
        WAS_SNEAKING.remove(event.getEntity().getUUID());
    }

    private ElevatorHandler() {}
}
