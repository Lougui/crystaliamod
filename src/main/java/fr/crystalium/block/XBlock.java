package fr.crystalium.block;

import fr.crystalium.Config;
import fr.crystalium.network.ModNetwork;
import fr.crystalium.network.XRayPacket;
import fr.crystalium.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * X-block : une fois posé, il révèle au poseur (et à lui seul) les minerais autour de lui, à travers
 * les murs, pendant quelques secondes, puis il se désintègre.
 *
 * Anti-abus :
 *  - usage unique : il disparaît tout seul et sa loot table est VIDE (le casser avant ne le rend pas) ;
 *  - ne révèle QUE les blocs du tag crystalium:xblock_reveals (minerais) : jamais les coffres, machines
 *    ou autres block entities -> ce n'est pas un outil pour trouver les bases ;
 *  - pas de chargement de chunk : seules les positions déjà chargées sont lues ;
 *  - inamovible au piston (PushReaction.BLOCK) ;
 *  - le paquet part du serveur vers UN joueur ; le client ne peut rien demander.
 */
public class XBlock extends Block {
    public XBlock(Properties props) {
        super(props);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (level.isClientSide || !(placer instanceof ServerPlayer player)) return;
        ServerLevel server = (ServerLevel) level;
        int radius = Config.XBLOCK_RADIUS.get();
        int duration = Config.XBLOCK_SECONDS.get() * 20;
        List<BlockPos> found = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        scan(server, pos, radius, found, colors);
        int[] c = colors.stream().mapToInt(Integer::intValue).toArray();
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new XRayPacket(found, c, duration));
        player.displayClientMessage(Component.translatable("message.crystalium.x_block", found.size(), radius)
                .withStyle(ChatFormatting.AQUA), true);
    }

    /** La désintégration est programmée dès que le bloc existe, quelle que soit la façon dont il a été posé. */
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide && !oldState.is(this)) {
            level.scheduleTick(pos, this, Config.XBLOCK_SECONDS.get() * 20);
        }
    }

    /** Parcourt le cube autour de {@code center} (positions chargées uniquement). */
    public static void scan(ServerLevel level, BlockPos center, int radius, List<BlockPos> out, List<Integer> colors) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    m.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!level.isLoaded(m) || level.isOutsideBuildHeight(m)) continue;
                    BlockState s = level.getBlockState(m);
                    if (!s.is(ModTags.XBLOCK_REVEALS)) continue;
                    if (out.size() >= XRayPacket.MAX) return;
                    out.add(m.immutable());
                    colors.add(color(s));
                }
            }
        }
    }

    public static int color(BlockState s) {
        String id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(s.getBlock()).getPath();
        String[][] table = {
                {"crystalium", "27b9c4"}, {"azurite", "2f6fe0"}, {"ignium", "f06a1a"}, {"nebulite", "b44ce0"},
                {"diamond", "5decf5"}, {"emerald", "17dd62"}, {"gold", "fcee4b"}, {"iron", "d8af93"},
                {"redstone", "ff2020"}, {"lapis", "1f4fd0"}, {"coal", "404040"}, {"copper", "e0773c"},
                {"debris", "8a5a44"}, {"quartz", "f0f0f0"}};
        for (String[] e : table) {
            if (id.contains(e[0])) return Integer.parseInt(e[1], 16);
        }
        return 0xffffff;
    }

    /** Fin de l'effet : le bloc se désintègre, sans rien laisser. */
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.02);
        level.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F);
    }
}
