package net.meander.subtlyd.mixin.client.color.block;

import net.meander.subtlyd.client.color.block.BlockTintSourcesSD;
import net.meander.subtlyd.client.renderer.block.SnowyLeavesBlockRenderer;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockColors.class)
public class BlockColorsMixin {
    @Inject(method = "createDefault", at = @At("RETURN"))
    private static void registerSnowyLeaves(CallbackInfoReturnable<BlockColors> cir) {
        BlockColors colors = cir.getReturnValue();

        for (Block block : SnowyLeavesBlockRenderer.BLOCKS) {
            colors.register(colors.getTintSources(block.defaultBlockState()).stream().map(BlockTintSourcesSD::snowyLeaves).toList(), block);
        }
    }
}