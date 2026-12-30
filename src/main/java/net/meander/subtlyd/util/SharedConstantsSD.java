package net.meander.subtlyd.util;

import net.minecraft.SharedConstants;

/**
 * @see SharedConstants
 */
public class SharedConstantsSD {
    public static final float MILLIS_PER_SECOND = SharedConstants.TICKS_PER_SECOND * SharedConstants.MILLIS_PER_TICK;
    public static final String NAMESPACE = "subtlyd";

    public static class Gui {
        public static final int BACK_BUTTON_WIDTH = 60;
    }
}
