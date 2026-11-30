package net.meander.subtlyd.mixin.client.level;

import net.meander.subtlyd.client.camera.shake.CameraShake;
import net.meander.subtlyd.client.renderer.entity.OcclusionManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    @Inject(method = "removeEntity", at = @At("HEAD"))
    private void onRemoveEntity(final int id, final Entity.RemovalReason reason, final CallbackInfo ci) {
        OcclusionManager.getInstance().removeEntity(id);
    }

    @Inject(method = "playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V", at = @At("RETURN"))
    private void playLocalSound(double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, boolean distanceDelay, CallbackInfo ci) {
        CameraShake.shakeScreenFromSource(sound, new Vec3(x, y, z));
    }
}