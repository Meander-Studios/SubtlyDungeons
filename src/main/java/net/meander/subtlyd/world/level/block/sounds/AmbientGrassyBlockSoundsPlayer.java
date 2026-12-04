package net.meander.subtlyd.world.level.block.sounds;

import net.meander.subtlyd.sounds.SoundEventsSD;
import net.meander.subtlyd.tags.BiomeTagsSD;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * @see net.minecraft.world.level.block.sounds.AmbientDesertBlockSoundsPlayer
 */
public class AmbientGrassyBlockSoundsPlayer {
    private static final int IDLE_SOUND_CHANCE_NIGHT = 250;
    private static final int IDLE_SOUND_CHANCE_DAY = 450;

    public static void playAmbientGrassSounds(final Level level, final BlockPos blockPos, final RandomSource random) {
        if (shouldPlayInsectSounds(level, blockPos, random) && level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos) <= blockPos.getY()) {
            level.playPlayerSound(SoundEventsSD.GRASS_AMBIENT, SoundSource.AMBIENT, 0.3F, 1.0F);
        }
    }

    public static boolean shouldPlayInsectSounds(final Level level, final BlockPos blockPos, final RandomSource random) {
        Holder<Biome> biome = level.getBiome(blockPos);

        if (!level.isRaining() && !biome.is(BiomeTagsSD.HAS_SILENT_BUGS) && !biome.value().coldEnoughToSnow(blockPos, level.getSeaLevel())) {
            if (level.isDarkOutside() && random.nextInt(IDLE_SOUND_CHANCE_NIGHT) == 0) {
                return true;
            } else {
                return level.isBrightOutside() && random.nextInt(IDLE_SOUND_CHANCE_DAY) == 0;
            }
        }

        return false;
    }
}
