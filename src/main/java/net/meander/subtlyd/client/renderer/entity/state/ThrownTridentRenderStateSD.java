package net.meander.subtlyd.client.renderer.entity.state;

/**
 * @see net.minecraft.client.renderer.entity.state.ThrownTridentRenderState
 */
@SuppressWarnings("unused")
public interface ThrownTridentRenderStateSD {
    default boolean isCharged() {
        return false;
    }

    default void setCharged(boolean isCharged) {

    }
}