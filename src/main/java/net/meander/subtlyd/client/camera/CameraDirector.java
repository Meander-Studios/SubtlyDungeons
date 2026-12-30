package net.meander.subtlyd.client.camera;

import net.meander.subtlyd.util.SharedConstantsSD;
import net.meander.subtlyd.network.protocol.CameraPacketPayload;
import net.meander.subtlyd.network.protocol.CameraPacketPayload.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class CameraDirector {
    private static final float MIN_FADE_SECONDS = 0.5F;
    private static int attachedId = CameraPacketPayload.NO_ENTITY;
    private static long moveStart;
    private static long fadeStart;
    private static long fovStart;
    private static Float fovFrom;
    private static Float lastFov;
    private static CameraType previousType;
    private static Set free;
    private static LookAt target;
    private static Fade fade;
    private static Fov fov;
    private static ClientLevel level;
    private static Pose last = new Pose(Vec3.ZERO, 0.0F, 0.0F);
    private static Pose from = last;
    private static Pose goal = last;

    public static void handle(CameraPacketPayload payload) {
        update();

        if (payload.clear()) {
            clear();
        }

        payload.set().ifPresent(CameraDirector::set);
        payload.fade().ifPresent(value -> {
            fade = value;
            fadeStart = Util.getMillis();
        });
        payload.fov().ifPresent(value -> {
            fovFrom = lastFov;
            fov = value;
            fovStart = Util.getMillis();
        });
        payload.attach().ifPresent(id -> attachedId = id);
        payload.target().ifPresent(value -> target = value);

        if (payload.removeTarget()) {
            target = null;
        }
    }

    private static void set(Set set) {
        Minecraft minecraft = Minecraft.getInstance();

        if (previousType == null) {
            previousType = minecraft.options.getCameraType();
        }

        minecraft.options.setCameraType(switch (set.preset()) {
            case FIRST_PERSON -> CameraType.FIRST_PERSON;
            case THIRD_PERSON, FREE -> CameraType.THIRD_PERSON_BACK;
            case THIRD_PERSON_FRONT -> CameraType.THIRD_PERSON_FRONT;
        });

        if (set.preset() == Preset.FREE) {
            Pose base = set.useDefault() ? new Pose(Vec3.ZERO, 0.0F, 0.0F) : last;
            from = last;
            goal = new Pose(
                    set.position().orElse(base.position()),
                    set.rotation().map(Rotation::yRot).orElse(base.yRot()),
                    set.rotation().map(Rotation::xRot).orElse(base.xRot())
            );
            moveStart = Util.getMillis();
            free = set;
        } else {
            free = null;
        }
    }

    private static void clear() {
        if (previousType != null) {
            Minecraft.getInstance().options.setCameraType(previousType);
        }

        previousType = null;
        free = null;
        target = null;
        attachedId = CameraPacketPayload.NO_ENTITY;
        fade = null;
        fov = null;
    }

    private static void update() {
        ClientLevel currentLevel = Minecraft.getInstance().level;

        if (currentLevel != level) {
            clear();
            level = currentLevel;
        }
    }

    public static Pose apply(Pose originalPose, Vec3 eyePosition, float partialTicks) {
        update();
        Pose pose = originalPose;

        if (level != null) {
            Entity attached = level.getEntity(attachedId);

            if (attached != null) {
                Vec3 offset = originalPose.position().subtract(eyePosition);
                pose = new Pose(attached.getEyePosition(partialTicks).add(offset), originalPose.yRot(), originalPose.xRot());
            }

            if (free != null) {
                Pose end = lookAt(goal, target != null ? target : free.facing().orElse(null), partialTicks);
                float progress = progress(moveStart, free.ease());
                pose = new Pose(
                        from.position().lerp(end.position(), progress),
                        Mth.rotLerp(progress, from.yRot(), end.yRot()),
                        Mth.lerp(progress, from.xRot(), end.xRot())
                );
            }
        }

        last = pose;
        return pose;
    }

    private static Pose lookAt(Pose pose, LookAt lookAt, float partialTicks) {
        Pose result = pose;

        if (lookAt != null && level != null) {
            Entity entity = level.getEntity(lookAt.entityId());
            Vec3 point = lookAt.offset();

            if (entity != null) {
                point = entity.getPosition(partialTicks).add(0.0, entity.getBbHeight() / 2.0, 0.0).add(lookAt.offset());
            }

            if (entity != null || lookAt.entityId() == CameraPacketPayload.NO_ENTITY) {
                Vec3 direction = point.subtract(pose.position());
                float yRot = (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90.0F;
                float xRot = (float) -(Mth.atan2(direction.y, direction.horizontalDistance()) * Mth.RAD_TO_DEG);
                result = new Pose(pose.position(), yRot, xRot);
            }
        }

        return result;
    }

    private static float progress(long start, Timing timing) {
        float progress = 1.0F;

        if (timing.seconds() > 0.0F) {
            float linear = Math.min((Util.getMillis() - start) / (timing.seconds() * SharedConstantsSD.MILLIS_PER_SECOND), 1.0F);
            progress = timing.type().apply(linear);
        }

        return progress;
    }

    public static float modifyFov(float originalFov) {
        float result = originalFov;

        if (fov != null) {
            float start = fovFrom != null ? fovFrom : originalFov;
            result = Mth.lerp(progress(fovStart, fov.ease()), start, fov.value().orElse(originalFov));
        }

        lastFov = result;
        return result;
    }

    public static int fadeColor() {
        int color = 0;

        if (fade != null) {
            float time = (Util.getMillis() - fadeStart) / SharedConstantsSD.MILLIS_PER_SECOND;
            float hold = Math.max(fade.hold(), MIN_FADE_SECONDS - fade.fadeIn() - fade.fadeOut());
            float fadeOutStart = fade.fadeIn() + hold;
            float alpha = 1.0F;

            if (time < fade.fadeIn()) {
                alpha = time / fade.fadeIn();
            } else if (time >= fadeOutStart + fade.fadeOut()) {
                alpha = 0.0F;
                fade = null;
            } else if (time > fadeOutStart) {
                alpha = 1.0F - (time - fadeOutStart) / fade.fadeOut();
            }

            if (alpha > 0.0F) {
                color = ARGB.color((int) (alpha * 255.0F), fade.color());
            }
        }

        return color;
    }

    public record Pose(Vec3 position, float yRot, float xRot) {

    }
}