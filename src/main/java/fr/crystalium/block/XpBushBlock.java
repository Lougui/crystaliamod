package fr.crystalium.block;

import fr.crystalium.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeHooks;
import org.jetbrains.annotations.Nullable;

/**
 * Bush d'XP.
 *
 * - Pousse sur N'IMPORTE QUEL bloc qui a une surface (pas l'air, pas un autre bush), à n'importe quelle luminosité.
 * - 3 étapes (âge 0, 1, 2). Vitesse = patate dans des conditions optimales x 1,2 :
 *   une patate en rangées sur terre labourée humide a 1 chance sur 3 de pousser par random tick
 *   et doit franchir 7 étapes -> 21 random ticks en moyenne. Le bush en franchit 2 et doit être 20 % plus rapide :
 *   21 / 1,2 = 17,5 random ticks -> 8,75 par étape -> probabilité 1 / 8,75 par random tick.
 * - Clic droit sur un bush mûr : il redevient jeune PUIS l'XP apparaît (3 XP = 60 % des 5 XP d'un zombie).
 *
 * Anti-abus :
 *  - l'état est remis à 0 AVANT de créer les orbes : deux clics dans le même tick (ou deux joueurs) ne
 *    récoltent qu'une fois ;
 *  - pas d'engrais (pas BonemealableBlock) : sinon une ferme à squelettes = XP infinie accélérée ;
 *  - le casser ne donne QUE le bush (1 item), jamais d'XP ; un piston le détruit (drop = 1 bush) ;
 *  - la chance de "graine" bonus est faible et réglable (0 = aucun bush ne se multiplie).
 */
public class XpBushBlock extends Block {
    public static final int MAX_AGE = 2;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_2;
    /** 1 / 8,75 : voir la javadoc. */
    public static final float GROWTH_CHANCE = 1.0F / 8.75F;

    private static final VoxelShape[] SHAPES = {
            Block.box(4, 0, 4, 12, 6, 12),
            Block.box(2, 0, 2, 14, 10, 14),
            Block.box(1, 0, 1, 15, 14, 15)};

    public XpBushBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPES[state.getValue(AGE)];
    }

    /** "N'importe quel bloc" : il faut juste un support avec une forme de collision. */
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState support = level.getBlockState(below);
        if (support.is(this) || support.isAir()) return false;
        return !support.getCollisionShape(level, below).isEmpty();
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        if (ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() != Fluids.EMPTY) return null;
        BlockState state = defaultBlockState();
        return state.canSurvive(ctx.getLevel(), ctx.getClickedPos()) ? state : null;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level,
                                  BlockPos pos, BlockPos neighborPos) {
        if (dir == Direction.DOWN && !state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, dir, neighbor, level, pos, neighborPos);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < MAX_AGE;
    }

    /** Aucune condition de lumière, de sol ou d'eau : seulement la probabilité. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age >= MAX_AGE) return;
        if (ForgeHooks.onCropsGrowPre(level, pos, state, random.nextFloat() < GROWTH_CHANCE)) {
            BlockState grown = state.setValue(AGE, age + 1);
            level.setBlock(pos, grown, Block.UPDATE_CLIENTS);
            ForgeHooks.onCropsGrowPost(level, pos, state);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(AGE) < MAX_AGE) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return harvest((ServerLevel) level, pos, player) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    /**
     * Récolte côté serveur. Relit l'état dans le monde (jamais un état "en cache") :
     * renvoie false si le bush n'est pas (ou plus) mûr.
     */
    public static boolean harvest(ServerLevel level, BlockPos pos, @Nullable Entity who) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof XpBushBlock bush) || state.getValue(AGE) < MAX_AGE) return false;
        BlockState young = state.setValue(AGE, 0);
        level.setBlock(pos, young, Block.UPDATE_CLIENTS);       // 1) on consomme
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(who, young));
        int xp = Config.XP_BUSH_XP.get();                       // 2) on produit
        if (xp > 0) ExperienceOrb.award(level, Vec3.atCenterOf(pos), xp);
        if (level.random.nextDouble() < Config.XP_BUSH_SEED_CHANCE.get()) {
            popResource(level, pos, new ItemStack(bush));
        }
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);
        return true;
    }

    @Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return type == PathComputationType.AIR || super.isPathfindable(state, level, pos, type);
    }
}
