package net.dasik.social.platform;

import java.nio.file.Path;
import java.nio.file.Paths;
import net.dasik.social.platform.services.IPlatformHelper;

public class TestPlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "TestPlatform";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return false;
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return true;
    }

    @Override
    public boolean isClient() {
        return false;
    }

    @Override
    public Path getConfigDir() {
        return Paths.get("build/test-config");
    }

    @Override
    public String getModVersion(String modId, String defaultVal) {
        return defaultVal;
    }
}
