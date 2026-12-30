package net.meander.subtlyd.client.renderer.block;

import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.lighting.LightEngine;

import java.util.List;

public class SnowyLeavesBlockRenderer {
    public static final int STAGES = 16;
    public static final List<Block> BLOCKS = List.of(
            Blocks.OAK_LEAVES,
            Blocks.SPRUCE_LEAVES,
            Blocks.BIRCH_LEAVES,
            Blocks.JUNGLE_LEAVES,
            Blocks.ACACIA_LEAVES,
            Blocks.DARK_OAK_LEAVES,
            Blocks.CHERRY_LEAVES,
            Blocks.AZALEA_LEAVES,
            Blocks.FLOWERING_AZALEA_LEAVES,
            Blocks.MANGROVE_LEAVES,
            Blocks.PALE_OAK_LEAVES,
            Blocks.RED_POPLAR_LEAVES,
            Blocks.ORANGE_POPLAR_LEAVES,
            Blocks.YELLOW_POPLAR_LEAVES
    );

    public static Identifier snowyTexture(final Block block) {
        return IdentifierSD.identifier("block/" + BuiltInRegistries.BLOCK.getKey(block).getPath() + "_snowy");
    }

    public static int stage(final BlockAndTintGetter level, final BlockPos pos) {
        int stage = 0;

        ClientLevel clientLevel = level instanceof ClientLevel cl ? cl : Minecraft.getInstance().level;

        if (clientLevel != null && level.getBrightness(LightLayer.SKY, pos.above()) >= LightEngine.MAX_LEVEL - 5) {
            Biome biome = clientLevel.getBiome(pos).value();

            if (biome.getPrecipitationAt(pos, clientLevel.getSeaLevel()) == Biome.Precipitation.SNOW) {
                clientLevel.getSnowySections().add(SectionPos.asLong(pos));
                stage = clientLevel.getSnowStage();
            }
        }

        return stage;
    }
}