package net.meander.subtlyd.mixin.client.multiplayer;

import net.meander.subtlyd.client.camera.shake.CameraShake;
import net.meander.subtlyd.client.multiplayer.ClientLevelSD;
import net.meander.subtlyd.client.renderer.block.SnowyLeavesBlockRenderer;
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

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

@Mixin(ClientLevel.class)
public class ClientLevelMixin implements ClientLevelSD {
    private static final int TICKS_PER_SNOW_STAGE = 5 * SharedConstants.TICKS_PER_SECOND;
    private static final int SECTIONS_PER_TICK = 96;

    private final ArrayDeque<Long> dirtySectionQueue = new ArrayDeque<>();
    private final Set<Long> snowySections = ConcurrentHashMap.newKeySet();
    private volatile int snowStage;
    private int lastQueuedStage;

    private void queueSnowySections(final ClientLevel level, final Player player) {
        SectionPos center = SectionPos.of(player.blockPosition());

        snowySections.removeIf(section -> !level.hasChunk(SectionPos.x(section), SectionPos.z(section)));
        dirtySectionQueue.clear();
        snowySections.stream()
                .sorted(Comparator.comparingDouble(section -> SectionPos.of(section).distSqr(center)))
                .forEach(dirtySectionQueue::addLast);
    }

    private void dequeueDirtySnowySections(final ClientLevel level, final int budget) {
        int remaining = budget;

        while (remaining > 0 && !dirtySectionQueue.isEmpty()) {
            long packed = dirtySectionQueue.removeFirst();

            int sectionX = SectionPos.x(packed);
            int sectionY = SectionPos.y(packed);
            int sectionZ = SectionPos.z(packed);

            level.setSectionRangeDirty(sectionX, sectionY, sectionZ, sectionX, sectionY, sectionZ);
            remaining--;
        }
    }

    @Override
    public int getSnowStage() {
        return snowStage;
    }

    @Override
    public Set<Long> getSnowySections() {
        return snowySections;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void tickSnowyLeaves(final BooleanSupplier haveTime, CallbackInfo ci) {
        ClientLevel level = (ClientLevel) (Object) this;
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        int currentStage = snowStage;
        int target = level.isRaining() ? SnowyLeavesBlockRenderer.STAGES : 0;

        if (player != null) {
            if (currentStage != target && level.getGameTime() % TICKS_PER_SNOW_STAGE == 0) {
                currentStage += Integer.signum(target - currentStage);
                snowStage = currentStage;
            }

            if (currentStage != lastQueuedStage) {
                queueSnowySections(level, player);

                lastQueuedStage = currentStage;
            }

            dequeueDirtySnowySections(level, SECTIONS_PER_TICK);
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
}