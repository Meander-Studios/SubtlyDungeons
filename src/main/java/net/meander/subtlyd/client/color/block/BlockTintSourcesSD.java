package net.meander.subtlyd.client.color.block;

import net.fabricmc.fabric.api.client.rendering.v1.BlockTintsFactory;
import net.meander.subtlyd.client.renderer.block.SnowyLeavesBlockRenderer;
import net.meander.subtlyd.util.CommonColorsSD;
import net.meander.subtlyd.world.level.block.entity.DyeCauldronBlockEntity;
import net.meander.subtlyd.world.level.block.entity.PotionCauldronBlockEntity;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Set;

/**
 * @see net.minecraft.client.color.block.BlockTintSources
 */
public class BlockTintSourcesSD {
    public static BlockTintsFactory potionCauldron() {
        return (_, view, pos, tintValues) -> {
            int cauldronColor = CommonColorsSD.LIQUID_COLORS.blue();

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
            int cauldronColor = CommonColorsSD.LIQUID_COLORS.blue();

            if (view.getBlockEntity(pos) instanceof DyeCauldronBlockEntity cauldronBlock) {
                int storedColor = cauldronBlock.getColor();

                if (storedColor != -1) {
                    cauldronColor = ARGB.opaque(storedColor);
                }
            }

            tintValues.add(cauldronColor);
        };
    }

    public static BlockTintSource snowyLeaves(final BlockTintSource source) {
        return new BlockTintSource() {
            @Override
            public int color(final BlockState state) {
                return source.color(state);
            }

            @Override
            public int colorInWorld(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return frost(source.colorInWorld(state, level, pos), level, pos);
            }

            @Override
            public int colorAsTerrainParticle(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return frost(source.colorAsTerrainParticle(state, level, pos), level, pos);
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return source.relevantProperties();
            }
        };
    }

    private static int frost(final int color, final BlockAndTintGetter level, final BlockPos pos) {
        return ARGB.srgbLerp((float) SnowyLeavesBlockRenderer.stage(level, pos) / SnowyLeavesBlockRenderer.STAGES, color, -1);
    }
}