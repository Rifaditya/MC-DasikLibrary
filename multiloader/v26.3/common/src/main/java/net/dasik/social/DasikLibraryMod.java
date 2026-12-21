package net.dasik.social;

import net.dasik.social.api.command.ModCommandDispatcher;
import net.dasik.social.api.vision.PlayerVisionTracker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DasikLibraryMod {
    public static final String MOD_ID = "dasik-library";
    public static final String FORGE_MOD_ID = "dasik_library";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void init() {
        LOGGER.info("Initializing Dasik Library 1.14.0+26.3 (Common Engine Loaded)");
        PlayerVisionTracker.init();
        ModCommandDispatcher.init();
    }
}
