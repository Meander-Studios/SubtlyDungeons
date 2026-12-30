package net.meander.subtlyd.util;

import net.meander.subtlyd.client.renderer.entity.OcclusionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UtilSD {
    public static final Logger LOGGER = LoggerFactory.getLogger("Subtly Dungeons");
    public static final String NAMESPACE = "subtlyd";
    public static final OcclusionManager occlusionManager = OcclusionManager.getInstance();

    public static class GUI_COMMON {
        public static final int BACK_BUTTON_WIDTH = 60;
    }
}