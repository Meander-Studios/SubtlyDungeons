package net.meander.subtlyd.mixin.client.level;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.meander.subtlyd.client.camera.CameraDirector;
import net.meander.subtlyd.client.camera.shake.CameraShake;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow @Final private Minecraft minecraft;

    @Shadow protected abstract void setRotation(float yRot, float xRot);
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow public abstract Vec3 position();
    @Shadow public abstract @Nullable Entity entity();
    @Shadow public abstract float xRot();
    @Shadow public abstract float yRot();

    @Inject(method = "update", at = @At("TAIL"))
    private void setup(DeltaTracker deltaTracker, CallbackInfo ci) {
        applyCameraShake();
    }

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void applyCameraCommand(float partialTicks, CallbackInfo ci) {
        Entity entity = entity();

        if (entity != null) {
            CameraDirector.Pose defaultPose = new CameraDirector.Pose(position(), yRot(), xRot());
            CameraDirector.Pose directedPOse = CameraDirector.apply(defaultPose, entity.getEyePosition(partialTicks), partialTicks);

            setRotation(directedPOse.yRot(), directedPOse.xRot());
            setPosition(directedPOse.position());
        }
    }

    @ModifyReturnValue(method = "calculateFov", at = @At("RETURN"))
    private float applyCameraFov(float fov) {
        return CameraDirector.modifyFov(fov);
    }

    /**
     * Determines if camera shake is enabled and if so, handles the math for placing the camera to create the camera shake effect.
     */
    private void applyCameraShake() {
        if (minecraft.options.cameraShake().get()) {
            float intensity = CameraShake.getShakeIntensity() * 0.5F;

            if (intensity > 0.0F) {
                float yaw = Mth.sin(Util.getMillis() / 30.0) * intensity;
                float pitch = Mth.cos(Util.getMillis() / 60.0) * intensity;

                setRotation(yRot() - pitch * Mth.sqrt(2), xRot() + (yaw));
            }
        }
    }
}