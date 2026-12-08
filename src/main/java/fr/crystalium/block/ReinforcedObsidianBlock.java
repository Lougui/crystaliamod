package fr.crystalium.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Obsidienne renforcée : encaisse 4 points de dégâts d'explosion avant de céder.
 *
 * Pourquoi une résistance de 12 et pas 1200 : pour que les rayons de l'explosion ATTEIGNENT le bloc
 * et l'ajoutent à la liste des blocs touchés. C'est cette liste (après passage des protections de claim
 * qui la filtrent) que {@link fr.crystalium.event.RaidHandler} lit : une zone protégée ou une TNT
 * dans l'eau (cannon) n'abîme donc jamais l'obsidienne, exactement comme pour les blocs vanilla.
 * Le bloc est retiré de la liste avant destruction et prend des dégâts à la place.
 * 3 pas de rayon dans le bloc coûtent ~11 de puissance : le souffle ne passe pas au travers.
 *
 * Cassée à la pioche : ne redonne de l'obsidienne renforcée que si elle est intacte
 * (sinon obsidienne normale, voir loot table) -> pas de "réparation" gratuite en pleine défense de raid.
 */
public class ReinforcedObsidianBlock extends Block {
    public static final float BLAST_RESISTANCE = 12.0F;
    public static final int MAX_CRACKS = 3;
    public static final IntegerProperty CRACKS = IntegerProperty.create("cracks", 0, MAX_CRACKS);

    public ReinforcedObsidianBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(CRACKS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CRACKS);
    }

    /** Applique des dégâts. Retourne true si le bloc a été détruit. */
    public static boolean damage(ServerLevel level, BlockPos pos, BlockState state, int amount) {
        if (amount <= 0) return false;
        int cracks = state.getValue(CRACKS) + amount;
        if (cracks > MAX_CRACKS) {
            level.removeBlock(pos, false); // aucun drop : un bloc détruit en raid est perdu
            level.levelEvent(2001, pos, Block.getId(state));
            return true;
        }
        level.setBlock(pos, state.setValue(CRACKS, cracks), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 1.0F, 0.6F);
        return false;
    }
}
