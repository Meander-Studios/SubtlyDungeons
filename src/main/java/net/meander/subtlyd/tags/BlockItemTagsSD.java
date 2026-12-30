package net.meander.subtlyd.tags;

import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockItemTagId;

/**
 * @see net.minecraft.tags.BlockItemTags
 */
public class BlockItemTagsSD {
    public static final BlockItemTagId STONE_TILES = create("stone_tiles");
    public static final BlockItemTagId DRIPSTONE = create("dripstone");
    public static final BlockItemTagId DYED_TERRACOTTA_STAIRS = create("dyed_terracotta_stairs");
    public static final BlockItemTagId DYED_TERRACOTTA_SLABS = create("dyed_terracotta_slabs");
    public static final BlockItemTagId REDSTONE_CONDUCTORS = create("tooltip_tutorial/redstone/redstone_conductors");
    public static final BlockItemTagId REDSTONE_POWERED = create("tooltip_tutorial/redstone/redstone_powered");
    public static final BlockItemTagId REDSTONE_POWER_SOURCES = create("tooltip_tutorial/redstone/redstone_power_sources");

    public static BlockItemTagId create(final String name) {
        Identifier id = IdentifierSD.identifier(name);

        return BlockItemTagId.create(id, id);
    }
}
