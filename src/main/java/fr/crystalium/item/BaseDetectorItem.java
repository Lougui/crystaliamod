package fr.crystalium.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Détecteur de base (équivalent "unclaim finder") : tenu en main, il affiche toutes les secondes un
 * pourcentage d'activité calculé sur les 5x5 chunks autour du joueur.
 *
 * Choix anti-abus :
 *  - seulement des chunks DÉJÀ chargés (getChunkNow) : le détecteur ne charge jamais de chunk
 *    (sinon : lag volontaire / scan à distance) ;
 *  - aucune direction ni coordonnée : juste un pourcentage, il faut se déplacer pour trianguler ;
 *  - calcul côté serveur uniquement, 1 point d'usure par scan.
 */
public class BaseDetectorItem extends Item {
    public static final int CHUNK_RADIUS = 2;
    /** Score à partir duquel on affiche 100 %. */
    public static final double FULL_SCORE = 60.0D;

    public BaseDetectorItem(Properties props) {
        super(props);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        if (player.getMainHandItem() != stack && player.getOffhandItem() != stack) return;
        int percent = percent((ServerLevel) level, player.chunkPosition().x, player.chunkPosition().z);
        ChatFormatting color = percent >= 66 ? ChatFormatting.RED : percent >= 33 ? ChatFormatting.GOLD : ChatFormatting.GREEN;
        player.displayClientMessage(Component.translatable("message.crystalium.base_detector", percent).withStyle(color), true);
        if (!player.getAbilities().instabuild) {
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(
                    player.getMainHandItem() == stack ? net.minecraft.world.entity.EquipmentSlot.MAINHAND
                            : net.minecraft.world.entity.EquipmentSlot.OFFHAND));
        }
    }

    /** Pourcentage 0..100 : block entities pondérées (conteneurs x3), les chunks proches comptent plus. */
    public static int percent(ServerLevel level, int cx, int cz) {
        double score = 0;
        for (int dx = -CHUNK_RADIUS; dx <= CHUNK_RADIUS; dx++) {
            for (int dz = -CHUNK_RADIUS; dz <= CHUNK_RADIUS; dz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx + dx, cz + dz);
                if (chunk == null) continue; // pas chargé : on ne le chargera pas
                double weight = 1.0D - 0.25D * Math.max(Math.abs(dx), Math.abs(dz));
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    boolean container = be instanceof Container
                            || be.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent();
                    score += weight * (container ? 3 : 1);
                }
            }
        }
        return (int) Math.min(100, Math.round(score * 100.0D / FULL_SCORE));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.crystalium.base_detector").withStyle(ChatFormatting.GRAY));
    }
}
