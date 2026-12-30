package net.meander.subtlyd.tags;

import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * @see net.minecraft.tags.BlockTags
 */
public class BlockTagsSD {
    public static final TagKey<Block> TRIGGERS_AMBIENT_WIND_BLOCK_SOUNDS = create("triggers_ambient_wind_block_sounds");
    public static final TagKey<Block> TRIGGERS_AMBIENT_BUSH_BLOCK_SOUNDS = create("triggers_ambient_bush_block_sounds");
    public static final TagKey<Block> TRIGGERS_AMBIENT_GRASS_BLOCK_SOUNDS = create("triggers_ambient_grass_block_sounds");
    public static final TagKey<Block> REQUIRED_FOR_LEAF_AMBIENCE = create("required_for_leaf_ambience");
    public static final TagKey<Block> TALL_PLANTS = create("tall_plants");
    public static final TagKey<Block> ARROW_FLAMMABLE = create("arrow_flammable");
    public static final TagKey<Block> CHILLS_SNOW_GOLEM = create("chills_snow_golem");

    private static TagKey<Block> create(String string) {
        return TagKey.create(Registries.BLOCK, IdentifierSD.identifier(string));
    }
}
