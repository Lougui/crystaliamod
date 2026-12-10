package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import fr.crystalium.block.CollectorBlock;
import fr.crystalium.block.MachineBlock;
import fr.crystalium.block.CrystaliumTntBlock;
import fr.crystalium.block.ReinforcedObsidianBlock;
import fr.crystalium.block.XBlock;
import fr.crystalium.block.XpBushBlock;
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
            () -> new MachineBlock(machine(), ModBlockEntities.CRUSHER));
    public static final RegistryObject<Block> ALLOY_FURNACE = BLOCKS.register("alloy_furnace",
            () -> new MachineBlock(machine(), ModBlockEntities.ALLOY_FURNACE));
    public static final RegistryObject<Block> SIFTER = BLOCKS.register("sifter",
            () -> new MachineBlock(machine(), ModBlockEntities.SIFTER));
    public static final RegistryObject<Block> COLLECTOR = BLOCKS.register("collector",
            () -> new CollectorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL)));

    // --- Nouveaux minerais ---
    public static final RegistryObject<Block> AZURITE_ORE = BLOCKS.register("azurite_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 3.0F),
                    UniformInt.of(2, 5)));
    public static final RegistryObject<Block> DEEPSLATE_AZURITE_ORE = BLOCKS.register("deepslate_azurite_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE)
                    .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(4.5F, 3.0F)
                    .sound(SoundType.DEEPSLATE), UniformInt.of(2, 5)));
    // v1.2 : chaque minerai existe en version pierre + deepslate dans l'Overworld.
    // Les anciennes variantes Nether / End gardent leur rôle sous un nouvel identifiant.
    public static final RegistryObject<Block> IGNIUM_ORE = BLOCKS.register("ignium_ore",
            () -> ore(MapColor.STONE, 3.0F, SoundType.STONE, 7, UniformInt.of(2, 5)));
    public static final RegistryObject<Block> DEEPSLATE_IGNIUM_ORE = BLOCKS.register("deepslate_ignium_ore",
            () -> ore(MapColor.DEEPSLATE, 4.5F, SoundType.DEEPSLATE, 7, UniformInt.of(2, 5)));
    public static final RegistryObject<Block> NETHER_IGNIUM_ORE = BLOCKS.register("nether_ignium_ore",
            () -> ore(MapColor.NETHER, 3.0F, SoundType.NETHER_ORE, 7, UniformInt.of(2, 5)));
    public static final RegistryObject<Block> NEBULITE_ORE = BLOCKS.register("nebulite_ore",
            () -> ore(MapColor.STONE, 5.0F, SoundType.STONE, 5, UniformInt.of(5, 10)));
    public static final RegistryObject<Block> DEEPSLATE_NEBULITE_ORE = BLOCKS.register("deepslate_nebulite_ore",
            () -> ore(MapColor.DEEPSLATE, 6.0F, SoundType.DEEPSLATE, 5, UniformInt.of(5, 10)));
    public static final RegistryObject<Block> END_NEBULITE_ORE = BLOCKS.register("end_nebulite_ore",
            () -> ore(MapColor.SAND, 5.0F, SoundType.STONE, 5, UniformInt.of(5, 10)));
    public static final RegistryObject<Block> AZURITE_BLOCK = BLOCKS.register("azurite_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.LAPIS).requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F).sound(SoundType.AMETHYST)));
    public static final RegistryObject<Block> IGNIUM_BLOCK = BLOCKS.register("ignium_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F).lightLevel(s -> 12)));
    public static final RegistryObject<Block> NEBULITE_BLOCK = BLOCKS.register("nebulite_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).requiresCorrectToolForDrops()
                    .strength(7.0F, 9.0F).sound(SoundType.AMETHYST).lightLevel(s -> 8)));

    // --- Utilitaires v1.2 ---
    /** Bush d'XP : pousse sur n'importe quel bloc, à n'importe quelle luminosité. Un piston le détruit (drop = 1 bush). */
    public static final RegistryObject<Block> XP_BUSH = BLOCKS.register("xp_bush",
            () -> new XpBushBlock(BlockBehaviour.Properties.of().mapColor(MapColor.EMERALD).noCollission()
                    .randomTicks().instabreak().sound(SoundType.SWEET_BERRY_BUSH).lightLevel(s -> 2 + 2 * s.getValue(XpBushBlock.AGE))
                    .pushReaction(PushReaction.DESTROY).noOcclusion()));
    /** X-block : à usage unique, ne drop rien, inamovible au piston. */
    public static final RegistryObject<Block> X_BLOCK = BLOCKS.register("x_block",
            () -> new XBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(1.5F, 6.0F).sound(SoundType.AMETHYST).lightLevel(s -> 10).pushReaction(PushReaction.BLOCK)));
    public static final RegistryObject<Block> ELEVATOR = BLOCKS.register("elevator",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .strength(2.0F, 6.0F).sound(SoundType.METAL)));

    private static Block ore(MapColor color, float hardness, SoundType sound, int light, UniformInt xp) {
        return new DropExperienceBlock(BlockBehaviour.Properties.of().mapColor(color)
                .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                .strength(hardness, 3.0F).sound(sound).lightLevel(s -> light), xp);
    }

    private static BlockBehaviour.Properties machine() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops()
                .strength(5.0F, 6.0F).sound(SoundType.METAL)
                .lightLevel(s -> s.getValue(MachineBlock.LIT) ? 13 : 0);
    }

    private ModBlocks() {}
}
