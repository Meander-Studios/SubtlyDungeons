package net.meander.subtlyd.world.level;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.util.EventResult;
import net.meander.subtlyd.SharedConstantsSD;
import net.meander.subtlyd.client.camera.shake.CameraShake;
import net.meander.subtlyd.world.entity.decoration.Tent;
import net.minecraft.world.entity.LivingEntity;

/**
 * @see net.minecraft.world.level.Level
 */
public interface LevelSD {
    private static void registerClientTickEvents() {
        ClientTickEvents.START_LEVEL_TICK.register(_ -> {
            CameraShake.tick();
        });
    }

    private static void registerSleepEvents() {
        EntitySleepEvents.ALLOW_BED.register((livingEntity, _, _, _) -> {
            if (Tent.getTent(livingEntity, false) != null) {
                return EventResult.ALLOW;
            }
            return EventResult.PASS;
        });

        EntitySleepEvents.ALLOW_RESETTING_TIME.register(LivingEntity::isSleeping);
    }

    static void registerEvents() {
        SharedConstantsSD.LOGGER.debug("Registering level events...");
        registerSleepEvents();
    }

    static void registerClientEvents() {
        SharedConstantsSD.LOGGER.debug("Registering client events...");
        registerClientTickEvents();
    }
}
