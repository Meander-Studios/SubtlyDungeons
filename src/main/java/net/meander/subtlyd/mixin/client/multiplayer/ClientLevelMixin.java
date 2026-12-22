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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mixin(ClientLevel.class)
public class ClientLevelMixin implements ClientLevelSD {
    private static final int TICKS_PER_SNOW_STAGE = 5 * SharedConstants.TICKS_PER_SECOND;
    private static final int SECTIONS_PER_TICK = 96;
    private static final int FOLIAGE_SECTION_MARGIN = 8;

    private final ArrayDeque<Long> dirtySectionQueue = new ArrayDeque<>();
    private final Set<Long> queuedSections = new HashSet<>();
    private volatile int snowStage;
    private int lastQueuedStage;

    private void queueSectionsAroundPlayer(final ClientLevel level, final Minecraft minecraft, final Player player) {
        int radius = minecraft.options.getEffectiveRenderDistance();
        int centerX = SectionPos.blockToSectionCoord(player.getBlockX());
        int centerZ = SectionPos.blockToSectionCoord(player.getBlockZ());
        int seaSectionY = SectionPos.blockToSectionCoord(level.getSeaLevel());
        int minY = Math.max(level.getMinSectionY(), seaSectionY - FOLIAGE_SECTION_MARGIN);
        int maxY = Math.min(level.getMaxSectionY(), seaSectionY + FOLIAGE_SECTION_MARGIN);

        List<SectionPos> candidates = new ArrayList<>();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz <= Mth.square(radius)) {
                    int sx = centerX + dx;
                    int sz = centerZ + dz;

                    for (int sy = minY; sy <= maxY; sy++) {
                        candidates.add(SectionPos.of(sx, sy, sz));
                    }
                }
            }
        }

        candidates.sort(Comparator.comparingInt(pos -> {
            int dx = pos.getX() - centerX;
            int dy = pos.getY() - seaSectionY;
            int dz = pos.getZ() - centerZ;
            return dx * dx + dy * dy + dz * dz;
        }));

        dirtySectionQueue.clear();
        queuedSections.clear();

        for (SectionPos pos : candidates) {
            long packed = pos.asLong();

            if (queuedSections.add(packed)) {
                dirtySectionQueue.addLast(packed);
            }
        }
    }

    private void dequeueDirtySections(final ClientLevel level, final int budget) {
        int remaining = budget;

        while (remaining > 0 && !dirtySectionQueue.isEmpty()) {
            long packed = dirtySectionQueue.removeFirst();
            queuedSections.remove(packed);

            int sx = SectionPos.x(packed);
            int sy = SectionPos.y(packed);
            int sz = SectionPos.z(packed);

            level.setSectionRangeDirty(sx, sy, sz, sx, sy, sz);
            remaining--;
        }
    }

    @Inject(method = "tickWeatherEffects", at = @At("TAIL"))
    private void tickSnowyLeaves(CallbackInfo ci) {
        ClientLevel level = (ClientLevel) (Object) this;
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        int currentStage = snowStage;
        int target = level.isRaining() ? SnowyLeaves.STAGES : 0;

        if (player != null) {
            if (currentStage != target && level.getGameTime() % TICKS_PER_SNOW_STAGE == 0) {
                currentStage += Integer.signum(target - currentStage);
                snowStage = currentStage;
            }

            if (currentStage != lastQueuedStage) {
                queueSectionsAroundPlayer(level, minecraft, player);

                lastQueuedStage = currentStage;
            }

            dequeueDirtySections(level, SECTIONS_PER_TICK);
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