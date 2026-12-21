package net.meander.subtlyd.mixin.client.multiplayer;

import net.meander.subtlyd.client.camera.shake.CameraShake;
import net.meander.subtlyd.client.multiplayer.ClientLevelSD;
import net.meander.subtlyd.client.renderer.block.SnowyLeaves;
import net.meander.subtlyd.client.renderer.entity.OcclusionManager;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.SectionPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(ClientLevel.class)
public class ClientLevelMixin implements ClientLevelSD {
    private static final int TICKS_PER_SNOW_STAGE = 5 * SharedConstants.TICKS_PER_SECOND;
    private volatile int snowStage;

    @SuppressWarnings("NonAtomicOperationOnVolatileField")
    @Inject(method = "tick", at = @At("TAIL"))
    private void tickSnowyLeaves(final BooleanSupplier haveTime, final CallbackInfo ci) {
        ClientLevel level = (ClientLevel) (Object) this;
        int target = level.isRaining() ? SnowyLeaves.STAGES : 0;

        if (snowStage != target && level.getGameTime() % TICKS_PER_SNOW_STAGE == 0) {
            Minecraft minecraft = Minecraft.getInstance();
            Player player = minecraft.player;
            snowStage += Integer.signum(target - snowStage);

            if (player != null) {
                int radius = minecraft.options.getEffectiveRenderDistance();
                int x = SectionPos.blockToSectionCoord(player.getBlockX());
                int z = SectionPos.blockToSectionCoord(player.getBlockZ());

                level.setSectionRangeDirty(x - radius, level.getMinSectionY(), z - radius, x + radius, level.getMaxSectionY(), z + radius);
            }
        }
    }

    @Inject(method = "removeEntity", at = @At("HEAD"))
    private void onRemoveEntity(final int id, final Entity.RemovalReason reason, final CallbackInfo ci) {
        OcclusionManager.getInstance().removeEntity(id);
    }

    @Inject(method = "playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V", at = @At("RETURN"))
    private void shakeScreen(double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, boolean distanceDelay, CallbackInfo ci) {
        CameraShake.shakeScreenFromSource(sound, new Vec3(x, y, z));
    }

    @Override
    public int getSnowStage() {
        return snowStage;
    }
}