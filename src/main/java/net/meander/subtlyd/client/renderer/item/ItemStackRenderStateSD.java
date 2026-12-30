package net.meander.subtlyd.client.renderer.item;

/**
 * @see net.minecraft.client.renderer.item.ItemStackRenderState
 */
public interface ItemStackRenderStateSD {
    default void setCharged(boolean isCharged) {

    }

    /**
     * @see net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState
     */
    interface LayerRenderStateSD {
        default void setCharged(boolean isCharged) {
        }
    }
}