package net.meander.subtlyd.mixin.client.renderer.fog;

import net.meander.subtlyd.client.renderer.entity.OcclusionManager;
import net.meander.subtlyd.tags.MobEffectTagsSD;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogRendererMixin {

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void setupFog(final Camera camera,
                          final int renderDistanceInChunks,
                          final DeltaTracker deltaTracker,
                          final float darkenWorldAmount,
                          final ClientLevel level,
                          final boolean shouldCreateBossFog,
                          CallbackInfoReturnable<FogData> cir
    ) {
        FogData fogData = cir.getReturnValue();

        setFogForCulling(fogData);
        adjustWaterFogDistance(camera, fogData, level);
    }

    @Inject(method = "computeFogColor", at = @At("RETURN"))
    private void adjustWaterFogColor(final Camera camera, final float partialTicks, final ClientLevel level, final int renderDistance, final float darkenWorldAmount, final Vector4f dest, CallbackInfo ci) {
        if (camera.getFogType() == FogType.WATER && shouldSeeDarkOcean(camera)) {
            float depth = level.getSeaLevel() - (float) camera.position().y();

            if (depth > 15.0F) {
                float darknessLerp = Math.clamp((depth - 15.0F) / 30.0F, 0.0F, 1.0F);
                float multiplier = Mth.lerp(darknessLerp, 1.0F, 0.3F);

                dest.set(dest.x() * multiplier, dest.y() * multiplier, dest.z() * multiplier, dest.w());
            }
        }
    }

    private void setFogForCulling(FogData fogData) {
        float fogEnd = Math.min(fogData.environmentalEnd, fogData.renderDistanceEnd);

        OcclusionManager.getInstance().setCurrentFogEndSqr(fogEnd);
    }

    private boolean shouldSeeDarkOcean(Camera camera) {
        Entity entity = camera.entity();

        if (entity instanceof LivingEntity livingEntity) {
            if (livingEntity.level().getBrightness(LightLayer.BLOCK, livingEntity.blockPosition()) <= 0) {
                return livingEntity.getActiveEffects().stream().noneMatch(effectInstance -> effectInstance.getEffect().is(MobEffectTagsSD.SUPPORTS_DEEP_WATER_VISION));
            }
        }

        return true;
    }

    private void adjustWaterFogDistance(final Camera camera, FogData fogData, final ClientLevel level) {
        if (camera.getFogType() == FogType.WATER && shouldSeeDarkOcean(camera)) {
            float depth = level.getSeaLevel() - (float) camera.position().y();

            if (depth > 15.0F) {
                float opacityLerp = Math.clamp((depth - 15.0F) / 30.0F, 0.0F, 1.0F);
                float distanceSquash = Mth.lerp(opacityLerp, 1.0F, 0.4F);

                fogData.renderDistanceStart *= distanceSquash;
                fogData.renderDistanceEnd *= distanceSquash;
                fogData.environmentalStart = Math.min(fogData.environmentalStart, fogData.renderDistanceStart);
                fogData.environmentalEnd = Math.min(fogData.environmentalEnd, fogData.renderDistanceEnd);
            }
        }
    }
}