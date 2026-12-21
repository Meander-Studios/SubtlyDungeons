package net.meander.subtlyd.client.renderer.block.dispatch;

import net.meander.subtlyd.client.renderer.block.SnowyLeaves;
import net.meander.subtlyd.client.renderer.texture.atlas.sources.LeavesBlockSnowTransition;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public record SnowyLeavesModel(BlockStateModel baseModel, List<BlockStateModel> stages) implements BlockStateModel {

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

        for (Block block : SnowyLeaves.BLOCKS) {
            Identifier snowy = SnowyLeaves.snowyTexture(block);
            List<BlockStateModel.Unbaked> stages = new ArrayList<>(SnowyLeaves.STAGES);

            for (int stage = 1; stage <= SnowyLeaves.STAGES; stage++) {
                stages.add(new SingleVariant.Unbaked(new Variant(LeavesBlockSnowTransition.stageId(snowy, stage))));
            }

            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                models.computeIfPresent(state, (_, normal) -> new Unbaked(normal, stages));
            }
        }

        return new BlockStateModelLoader.LoadedModels(models);
    }

    private record Unbaked(BlockStateModel.UnbakedRoot normal, List<BlockStateModel.Unbaked> stages) implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(final Resolver resolver) {
            normal.resolveDependencies(resolver);
            stages.forEach(stage -> stage.resolveDependencies(resolver));
        }

        @Override
        public BlockStateModel bake(final BlockState state, final ModelBaker baker) {
            return new SnowyLeavesModel(normal.bake(state, baker), stages.stream().map(stage -> stage.bake(baker)).toList());
        }

        @Override
        public Object visualEqualityGroup(final BlockState state) {
            return normal.visualEqualityGroup(state);
        }
    }
}