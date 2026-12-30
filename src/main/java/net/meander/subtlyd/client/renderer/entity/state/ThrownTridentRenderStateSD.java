package net.meander.subtlyd.client.renderer.entity.state;

/**
 * @see net.minecraft.client.renderer.entity.state.ThrownTridentRenderState
 */
public interface ThrownTridentRenderStateSD {
    ThreadLocal<Boolean> CHANNELING_CHARGE = ThreadLocal.withInitial(() -> false);

    default boolean isCharged() {
        return false;
    }

    default void setCharged(boolean charged) {

    }
}
