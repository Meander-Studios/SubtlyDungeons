package net.meander.subtlyd.client.data;

import net.meander.subtlyd.client.renderer.block.SnowyLeavesBlockRenderer;
import net.meander.subtlyd.client.renderer.texture.atlas.sources.LeavesBlockSnowTransition;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.data.AtlasIds;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * @see net.minecraft.client.data.AtlasProvider
 */
public class AtlasProviderSD implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public AtlasProviderSD(final PackOutput output) {
        pathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "atlases");
    }

    @Override
    public CompletableFuture<?> run(final CachedOutput cache) {
        Map<Identifier, Identifier> snowyLeaves = new LinkedHashMap<>();

        for (Block block : SnowyLeavesBlockRenderer.BLOCKS) {
            snowyLeaves.put(TextureMapping.getBlockTexture(block).sprite(), SnowyLeavesBlockRenderer.snowyTexture(block));
        }

        List<SpriteSource> blockSources = List.of(new LeavesBlockSnowTransition(snowyLeaves));

        return DataProvider.saveStable(cache, SpriteSources.FILE_CODEC, blockSources, pathProvider.json(AtlasIds.BLOCKS));
    }

    @Override
    public String getName() {
        return "Atlas Provider";
    }
}