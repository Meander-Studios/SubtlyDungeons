package net.meander.subtlyd.client.color.block;

import net.fabricmc.fabric.api.client.rendering.v1.BlockTintsFactory;
import net.meander.subtlyd.world.level.block.entity.DyeCauldronBlockEntity;
import net.meander.subtlyd.world.level.block.entity.PotionCauldronBlockEntity;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.alchemy.PotionContents;

/**
 * @see net.minecraft.client.color.block.BlockTintSources
 */
public class BlockTintSourcesSD {
    private static final int WATER_COLOR = 0x385DC6;

    public static BlockTintsFactory potionCauldron() {
        return (_, view, pos, tintValues) -> {
            int cauldronColor = WATER_COLOR;

            if (view.getBlockEntity(pos) instanceof PotionCauldronBlockEntity cauldronBlock) {
                if (cauldronBlock.getPotion() != null) {
                    cauldronColor = PotionContents.getColorOptional(cauldronBlock.getPotion().value().getEffects()).orElse(cauldronColor);
                }
            }

            tintValues.add(cauldronColor);
        };
    }

    public static BlockTintsFactory dyeCauldron() {
        return (_, view, pos, tintValues) -> {
            int cauldronColor = WATER_COLOR;

            if (view.getBlockEntity(pos) instanceof DyeCauldronBlockEntity cauldronBlock) {
                int storedColor = cauldronBlock.getColor();

                if (storedColor != -1) {
                    cauldronColor = ARGB.opaque(storedColor);
                }
            }

            tintValues.add(cauldronColor);
        };
    }
}
