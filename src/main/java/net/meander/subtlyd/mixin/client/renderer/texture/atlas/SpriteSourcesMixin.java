package net.meander.subtlyd.mixin.client.renderer.texture.atlas;

import com.mojang.serialization.MapCodec;
import net.meander.subtlyd.client.renderer.texture.atlas.sources.LeavesBlockSnowTransition;
import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteSources.class)
public class SpriteSourcesMixin {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void registerSources(WritableRegistry<MapCodec<? extends SpriteSource>> registry, CallbackInfo ci) {
        Registry.register(registry, IdentifierSD.identifier("snowy_fade"), LeavesBlockSnowTransition.MAP_CODEC);
    }
}