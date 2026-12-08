package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.block.CrusherBlock;
import fr.crystalium.block.CrystaliumTntBlock;
import fr.crystalium.block.ReinforcedObsidianBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CrystaliumMod.MODID);

    public static final RegistryObject<Block> CRYSTALIUM_ORE = BLOCKS.register("crystalium_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                    .strength(4.5F, 3.0F).lightLevel(s -> 3), UniformInt.of(4, 8)));

    public static final RegistryObject<Block> DEEPSLATE_CRYSTALIUM_ORE = BLOCKS.register("deepslate_crystalium_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE)
                    .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                    .strength(6.0F, 3.0F).sound(SoundType.DEEPSLATE).lightLevel(s -> 3), UniformInt.of(4, 8)));

    public static final RegistryObject<Block> CRYSTALIUM_BLOCK = BLOCKS.register("crystalium_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND)
                    .requiresCorrectToolForDrops().strength(7.0F, 9.0F).sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> RAW_CRYSTALIUM_BLOCK = BLOCKS.register("raw_crystalium_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(6.0F, 7.0F)));

    /**
     * Obsidienne renforcée : 4 points de vie face aux explosions.
     * Résistance 12 (et non 1200) : volontaire, voir ReinforcedObsidianBlock.
     * PushReaction.BLOCK : aucun piston ne peut la déplacer (pas de dupe/déplacement par piston).
     */
    public static final RegistryObject<Block> REINFORCED_OBSIDIAN = BLOCKS.register("reinforced_obsidian",
            () -> new ReinforcedObsidianBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE)
                    .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                    .strength(75.0F, ReinforcedObsidianBlock.BLAST_RESISTANCE).pushReaction(PushReaction.BLOCK)));

    public static final RegistryObject<Block> CRYSTALIUM_TNT = BLOCKS.register("crystalium_tnt",
            () -> new CrystaliumTntBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .instabreak().sound(SoundType.GRASS).ignitedByLava().pushReaction(PushReaction.BLOCK)));

    public static final RegistryObject<Block> CRUSHER = BLOCKS.register("crusher",
            () -> new CrusherBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL)
                    .lightLevel(s -> s.getValue(CrusherBlock.LIT) ? 13 : 0)));

    private ModBlocks() {}
}
