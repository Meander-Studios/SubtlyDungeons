package net.meander.subtlyd.client.renderer.entity.state;

public interface HumanoidRenderStateSD {
    default boolean isArmorHidden() {
        return false;
    }

    default void setArmorHidden(boolean hidden) {

    }
}