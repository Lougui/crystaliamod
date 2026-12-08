package fr.crystalium.block;

import fr.crystalium.entity.PrimedCrystaliumTnt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

/**
 * TNT en Crystalium. PushReaction.BLOCK (voir ModBlocks) : les "TNT dupers" à pistons/slime
 * reposent sur le déplacement d'un bloc de TNT alimenté -> impossible ici.
 * Le bloc est retiré par le code vanilla de TntBlock (onCaughtFire est appelé puis le bloc supprimé).
 */
public class CrystaliumTntBlock extends TntBlock {
    public CrystaliumTntBlock(Properties props) {
        super(props);
    }

    @Override
    public void onCaughtFire(BlockState state, Level level, BlockPos pos, @Nullable Direction face, @Nullable LivingEntity igniter) {
        if (level.isClientSide) return;
        PrimedCrystaliumTnt tnt = PrimedCrystaliumTnt.create(level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, igniter);
        level.addFreshEntity(tnt);
        level.playSound(null, tnt.getX(), tnt.getY(), tnt.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(igniter, GameEvent.PRIME_FUSE, pos);
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (level.isClientSide) return;
        PrimedCrystaliumTnt tnt = PrimedCrystaliumTnt.create(level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                explosion.getIndirectSourceEntity());
        int fuse = tnt.getFuse();
        tnt.setFuse((short) (level.random.nextInt(fuse / 4) + fuse / 8));
        level.addFreshEntity(tnt);
    }
}
