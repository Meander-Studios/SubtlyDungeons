package net.meander.subtlyd.client.multiplayer;

import java.util.Set;

/**
 * @see net.minecraft.client.multiplayer.ClientLevel
 */
public interface ClientLevelSD {
    default int getSnowStage() {
        return 0;
    }

    default Set<Long> getSnowySections() {
        return Set.of();
    }
}