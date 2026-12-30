package net.meander.subtlyd.client.renderer.entity.state;

/**
 * @see net.minecraft.client.renderer.entity.state.HumanoidRenderState
 */
public interface HumanoidRenderStateSD {
    default boolean isArmorHidden() {
        return false;
    }

    default void setArmorHidden(boolean hidden) {

    }
}