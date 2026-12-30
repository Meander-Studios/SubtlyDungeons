package net.meander.subtlyd.client.renderer.texture.atlas.sources;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.meander.subtlyd.client.renderer.block.SnowyLeavesBlockRenderer;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.sources.LazyLoadedImage;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public record LeavesBlockSnowTransition(Map<Identifier, Identifier> textures) implements SpriteSource {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final MapCodec<LeavesBlockSnowTransition> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.unboundedMap(Identifier.CODEC, Identifier.CODEC)
                            .fieldOf("textures")
                            .forGetter(LeavesBlockSnowTransition::textures)
                    ).apply(instance, LeavesBlockSnowTransition::new)
    );

    public static Identifier stageId(final Identifier snowy, final int stage) {
        return snowy.withSuffix("_fade_" + stage);
    }

    @Override
    public void run(final ResourceManager resourceManager, final SpriteSource.Output output) {
        textures.forEach((base, snowy) -> {
            Identifier baseFile = TEXTURE_ID_CONVERTER.idToFile(base);
            Identifier snowyFile = TEXTURE_ID_CONVERTER.idToFile(snowy);
            Optional<Resource> baseResource = resourceManager.getResource(baseFile);
            Optional<Resource> snowyResource = resourceManager.getResource(snowyFile);

            if (baseResource.isPresent() && snowyResource.isPresent()) {
                LazyLoadedImage baseImage = new LazyLoadedImage(baseFile, baseResource.get(), SnowyLeavesBlockRenderer.STAGES);
                LazyLoadedImage snowyImage = new LazyLoadedImage(snowyFile, snowyResource.get(), SnowyLeavesBlockRenderer.STAGES);

                for (int stage = 1; stage <= SnowyLeavesBlockRenderer.STAGES; stage++) {
                    Identifier id = stageId(snowy, stage);
                    
                    output.add(id, new FadeSupplier(baseImage, snowyImage, (float) stage / SnowyLeavesBlockRenderer.STAGES, id));
                }
            } else {
                LOGGER.warn("Unable to find texture {} or {}", baseFile, snowyFile);
            }
        });
    }

    @Override
    public MapCodec<LeavesBlockSnowTransition> codec() {
        return MAP_CODEC;
    }

    private record FadeSupplier(LazyLoadedImage baseImage, LazyLoadedImage snowyImage, float progress, Identifier id) implements SpriteSource.DiscardableLoader {
        @Override
        public @Nullable SpriteContents get(final SpriteResourceLoader loader) {
            try {
                NativeImage base = baseImage.get();
                NativeImage snowy = snowyImage.get();

                if (base.getWidth() == snowy.getWidth() && base.getHeight() == snowy.getHeight()) {
                    NativeImage image = new NativeImage(base.getWidth(), base.getHeight(), false);

                    for (int y = 0; y < base.getHeight(); y++) {
                        for (int x = 0; x < base.getWidth(); x++) {
                            image.setPixel(x, y, ARGB.srgbLerp(progress, base.getPixel(x, y), snowy.getPixel(x, y)));
                        }
                    }

                    return new SpriteContents(id, new FrameSize(image.getWidth(), image.getHeight()), image);
                }

                LOGGER.error("Size mismatch for {}", id);

                return null;
            } catch (IOException | IllegalArgumentException e) {
                LOGGER.error("Unable to generate {}", id, e);

                return null;
            } finally {
                discard();
            }
        }

        @Override
        public void discard() {
            baseImage.release();
            snowyImage.release();
        }
    }
}