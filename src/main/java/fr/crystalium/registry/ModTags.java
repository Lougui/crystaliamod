package fr.crystalium.registry;

import fr.crystalium.CrystaliumMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    public static final TagKey<Block> NEEDS_CRYSTALIUM_TOOL = block("needs_crystalium_tool");
    public static final TagKey<Block> NEEDS_AZURITE_TOOL = block("needs_azurite_tool");
    public static final TagKey<Block> NEEDS_IGNIUM_TOOL = block("needs_ignium_tool");
    public static final TagKey<Block> NEEDS_NEBULITE_TOOL = block("needs_nebulite_tool");
    /** Blocs mis en surbrillance par le X-block. */
    public static final TagKey<Block> XBLOCK_REVEALS = block("xblock_reveals");
    /** Blocs que le marteau ne cassera jamais en zone (seulement en ciblage direct). */
    public static final TagKey<Block> HAMMER_BLACKLIST = block("hammer_blacklist");
    /** Items interdits dans la sacoche (en plus des shulkers / items qui contiennent un inventaire). */
    public static final TagKey<Item> BACKPACK_BLACKLIST = item("backpack_blacklist");

    private static TagKey<Block> block(String name) {
        return TagKey.create(Registries.BLOCK, new ResourceLocation(CrystaliumMod.MODID, name));
    }

    private static TagKey<Item> item(String name) {
        return TagKey.create(Registries.ITEM, new ResourceLocation(CrystaliumMod.MODID, name));
    }

    private ModTags() {}
}
