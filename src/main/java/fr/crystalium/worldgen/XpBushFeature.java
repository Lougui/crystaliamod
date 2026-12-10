package fr.crystalium.worldgen;

import com.mojang.serialization.Codec;
import fr.crystalium.block.XpBushBlock;
import fr.crystalium.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Place UN bush d'XP sur le sol d'une grotte des abîmes (Y <= 0, sur de la roche), près du point choisi.
 * On cherche activement un sol de grotte (jusqu'à {@link #TRIES} essais) : ainsi le nombre de bushs par chunk
 * suit vraiment le "count" du placed feature (au lieu d'échouer dès que le point tombe dans la roche).
 */
public class XpBushFeature extends Feature<NoneFeatureConfiguration> {
    public static final int TRIES = 48;
    public static final int MAX_Y = 0;

    public XpBushFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource random = ctx.random();
        BlockPos origin = ctx.origin();
        BlockState bush = ModBlocks.XP_BUSH.get().defaultBlockState();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < TRIES; i++) {
            p.set(origin.getX() + random.nextInt(13) - 6, origin.getY() + random.nextInt(25) - 12, origin.getZ() + random.nextInt(13) - 6);
            if (p.getY() > MAX_Y || p.getY() <= level.getMinBuildHeight()) continue;
            if (!level.getBlockState(p).isAir()) continue;
            BlockPos below = p.below();
            BlockState ground = level.getBlockState(below);
            if (!ground.is(BlockTags.BASE_STONE_OVERWORLD) || !ground.isFaceSturdy(level, below, Direction.UP)) continue;
            level.setBlock(p, bush.setValue(XpBushBlock.AGE, random.nextInt(XpBushBlock.MAX_AGE + 1)), Block.UPDATE_CLIENTS);
            return true;
        }
        return false;
    }
}
