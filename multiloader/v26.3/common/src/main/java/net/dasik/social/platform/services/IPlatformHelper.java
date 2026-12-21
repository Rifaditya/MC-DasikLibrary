package net.dasik.social.platform.services;

import java.nio.file.Path;

public interface IPlatformHelper {
    /**
     * Gets the name of the current platform (e.g. "Fabric" or "NeoForge").
     */
    String getPlatformName();

    /**
     * Checks if a mod with the given ID is loaded.
     */
    boolean isModLoaded(String modId);

    /**
     * Checks if the game is currently running in a development environment.
     */
    boolean isDevelopmentEnvironment();

    /**
     * Checks if the physical environment is the client.
     */
    boolean isClient();

    /**
     * Gets the path to the game's config directory.
     */
    Path getConfigDir();

    /**
     * Gets the version of a loaded mod, or defaultVal if not found.
     */
    String getModVersion(String modId, String defaultVal);
}
