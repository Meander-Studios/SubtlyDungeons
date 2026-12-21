package net.meander.subtlyd.data.tags;

import net.meander.subtlyd.references.BlockItemIdsSD;
import net.meander.subtlyd.tags.BlockItemTagsSD;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.references.BlockItemIds;
import net.minecraft.tags.BlockItemTagId;

import java.util.function.Function;

/**
 * @see net.minecraft.data.tags.BlockItemTagsProvider
 */
public class BlockItemTagsProviderSD extends BlockItemTagsProvider {
    public BlockItemTagsProviderSD(final Function<BlockItemTagId, CombinedAppender> tagSupplier) {
        super(tagSupplier);
    }

    @Override
    protected void run() {
        tag(BlockItemTagsSD.STONE_TILES)
                .add(BlockItemIdsSD.STONE_TILES)
                .add(BlockItemIdsSD.STONE_TILE_STAIRS)
                .add(BlockItemIdsSD.STONE_TILE_SLAB)
                .add(BlockItemIdsSD.STONE_TILE_WALL);
        tag(BlockItemTagsSD.DRIPSTONE)
                .add(BlockItemIdsSD.CHISELED_POLISHED_DRIPSTONE)
                .add(BlockItemIdsSD.POLISHED_DRIPSTONE)
                .add(BlockItemIdsSD.POLISHED_DRIPSTONE_STAIRS)
                .add(BlockItemIdsSD.POLISHED_DRIPSTONE_SLAB)
                .add(BlockItemIdsSD.POLISHED_DRIPSTONE_WALL);
        tag(BlockItemTagsSD.DYED_TERRACOTTA_STAIRS)
                .addAll(BlockItemIdsSD.DYED_TERRACOTTA_STAIRS.asList());
        tag(BlockItemTagsSD.DYED_TERRACOTTA_SLABS)
                .addAll(BlockItemIdsSD.DYED_TERRACOTTA_SLAB.asList());
        tag(BlockItemTagsSD.REDSTONE_CONDUCTORS)
                .add(BlockItemIds.REDSTONE_BLOCK)
                .add(BlockItemIds.REDSTONE_DUST)
                .add(BlockItemIds.REPEATER);
        tag(BlockItemTagsSD.REDSTONE_POWERED)
                .add(BlockItemIds.CRAFTER)
                .add(BlockItemIds.DISPENSER)
                .add(BlockItemIds.DROPPER)
                .add(BlockItemIds.ACTIVATOR_RAIL)
                .add(BlockItemIds.POWERED_RAIL)
                .add(BlockItemIds.PISTON)
                .add(BlockItemIds.STICKY_PISTON)
                .add(BlockItemIds.REDSTONE_LAMP)
                .add(BlockItemIds.CALIBRATED_SCULK_SENSOR)
                .add(BlockItemIds.NOTE_BLOCK)
                .add(BlockItemIds.TNT)
                .add(BlockItemIds.HOPPER)
                .addAll(BlockItemIds.COPPER_BULB.asList());
        tag(BlockItemTagsSD.REDSTONE_POWER_SOURCES)
                .add(BlockItemIds.REDSTONE_BLOCK)
                .add(BlockItemIds.DAYLIGHT_DETECTOR)
                .add(BlockItemIds.OBSERVER)
                .add(BlockItemIds.COMPARATOR)
                .add(BlockItemIds.REDSTONE_TORCH)
                .add(BlockItemIds.DETECTOR_RAIL)
                .add(BlockItemIds.TRIPWIRE_HOOK)
                .add(BlockItemIds.TRAPPED_CHEST)
                .add(BlockItemIds.CHISELED_BOOKSHELF)
                .add(BlockItemIds.TARGET)
                .add(BlockItemIds.SCULK_SENSOR)
                .add(BlockItemIds.CALIBRATED_SCULK_SENSOR);
    }
}
