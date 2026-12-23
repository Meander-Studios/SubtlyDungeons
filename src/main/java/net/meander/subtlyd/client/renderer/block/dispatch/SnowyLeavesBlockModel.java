package net.meander.subtlyd.client.renderer.block.dispatch;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.meander.subtlyd.client.renderer.block.SnowyLeavesBlockRenderer;
import net.meander.subtlyd.client.renderer.texture.atlas.sources.LeavesBlockSnowTransition;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public record SnowyLeavesBlockModel(BlockStateModel baseModel, List<BlockStateModel> stages) implements BlockStateModel {

    public BlockStateModel stage(final int stage) {
        return stage == 0 ? baseModel : stages.get(stage - 1);
    }

    @Override
    public void collectParts(final RandomSource random, final List<BlockStateModelPart> output) {
        baseModel.collectParts(random, output);
    }

    @Override
    public Material.Baked particleMaterial() {
        return baseModel.particleMaterial();
    }

    @Override
    public @BakedQuad.MaterialFlags int materialFlags() {
        return baseModel.materialFlags();
    }

    public static BlockStateModelLoader.LoadedModels wrapLeaves(final BlockStateModelLoader.LoadedModels loaded) {
        Map<BlockState, BlockStateModel.UnbakedRoot> models = new IdentityHashMap<>(loaded.models());

        for (Block block : SnowyLeavesBlockRenderer.BLOCKS) {
            Identifier snowy = SnowyLeavesBlockRenderer.snowyTexture(block);
            List<BlockStateModel.Unbaked> stages = new ArrayList<>(SnowyLeavesBlockRenderer.STAGES);

            for (int stage = 1; stage <= SnowyLeavesBlockRenderer.STAGES; stage++) {
                stages.add(new SingleVariant.Unbaked(new Variant(LeavesBlockSnowTransition.stageId(snowy, stage))));
            }

            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                models.computeIfPresent(state, (_, normal) -> new Unbaked(normal, stages));
            }
        }

        return new BlockStateModelLoader.LoadedModels(models);
    }

    @Override
    public void emitQuads(final QuadEmitter emitter, final BlockAndTintGetter level, final BlockPos pos, final BlockState state, final RandomSource random, final Predicate<@Nullable Direction> cullTest) {
        stage(SnowyLeavesBlockRenderer.stage(level, pos)).emitQuads(emitter, level, pos, state, random, cullTest);
    }

    private record Unbaked(BlockStateModel.UnbakedRoot normal, List<BlockStateModel.Unbaked> stages) implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(final Resolver resolver) {
            normal.resolveDependencies(resolver);
            stages.forEach(stage -> stage.resolveDependencies(resolver));
        }

        @Override
        public BlockStateModel bake(final BlockState state, final ModelBaker baker) {
            return new SnowyLeavesBlockModel(normal.bake(state, baker), stages.stream().map(stage -> stage.bake(baker)).toList());
        }

        @Override
        public Object visualEqualityGroup(final BlockState state) {
            return normal.visualEqualityGroup(state);
        }
    }
}