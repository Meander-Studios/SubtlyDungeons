package net.meander.subtlyd.mixin.client.renderer.chunk;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.meander.subtlyd.client.renderer.block.SnowyLeaves;
import net.meander.subtlyd.client.renderer.block.dispatch.SnowyLeavesModel;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SectionCompiler.class)
public class SectionCompilerMixin {
    @WrapOperation(method = "compile", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockStateModelSet;get(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;"))
    private BlockStateModel snowyLeaves(
            BlockStateModelSet models,
            BlockState state,
            Operation<BlockStateModel> original,
            @Local(argsOnly = true, name = "region") RenderSectionRegion region,
            @Local(name = "pos") BlockPos pos
    ) {
        BlockStateModel model = original.call(models, state);

        if (model instanceof SnowyLeavesModel snowy) {
            SnowyLeaves.swapsModels = true;
            model = snowy.stage(SnowyLeaves.stage(region, pos));
        }

        return model;
    }
}