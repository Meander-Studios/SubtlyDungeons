package net.meander.subtlyd.mixin.common.world.level.block;

import net.meander.subtlyd.sounds.SoundEventsSD;
import net.meander.subtlyd.tags.BlockTagsSD;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

@Mixin(LeavesBlock.class)
public class LeavesBlockMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), name = "ambientLeavesBlockSoundPlayer", argsOnly = true)
    private static Optional<AmbientLeavesBlockSoundPlayer> modifyLeavesBlockSound(Optional<AmbientLeavesBlockSoundPlayer> ambientLeavesBlockSoundPlayer) {
        if (ambientLeavesBlockSoundPlayer.isEmpty()) {
            ambientLeavesBlockSoundPlayer = Optional.of(AmbientLeavesBlockSoundPlayer.of(SoundEventsSD.LEAVES_AMBIENT, BlockTags.LOGS));
        }

        return ambientLeavesBlockSoundPlayer;
    }

    @Redirect(
            method = "lambda$animateTick$0",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/sounds/AmbientLeavesBlockSoundPlayer;playAmbientLeavesSounds(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/util/RandomSource;)V"
            )
    )
    private void playAmbientLeavesBlockSounds(AmbientLeavesBlockSoundPlayer instance, Level level, BlockPos pos, Block block, RandomSource random) {
        Optional<Holder<SoundEvent>> soundEvent = Optional.of(instance.ambientSound());
        Optional<ResourceKey<SoundEvent>> leavesSound = SoundEventsSD.LEAVES_AMBIENT.unwrapKey();

        if (block.defaultBlockState().is(BlockTagsSD.REQUIRED_FOR_LEAF_AMBIENCE)) {
            Holder<Biome> biome = level.getBiome(pos);

            if (leavesSound.isPresent() && soundEvent.get().is(leavesSound.get()) && !biome.value().coldEnoughToSnow(pos, level.getSeaLevel())) {
                instance.playAmbientLeavesSounds(level, pos, block, random);
            }
        }
    }
}
