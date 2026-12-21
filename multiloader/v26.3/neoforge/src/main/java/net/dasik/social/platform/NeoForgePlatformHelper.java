package net.dasik.social.platform;

import java.nio.file.Path;
import java.util.Optional;
import net.dasik.social.platform.services.IPlatformHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;

public class NeoForgePlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        String forgeId = modId.replace("-", "_");
        return ModList.get().isLoaded(modId) || ModList.get().isLoaded(forgeId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.isProduction();
    }

    @Override
    public boolean isClient() {
        return FMLEnvironment.getDist() == Dist.CLIENT;
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public String getModVersion(String modId, String defaultVal) {
        String forgeId = modId.replace("-", "_");
        Optional<? extends ModContainer> container = ModList.get().getModContainerById(modId);
        if (container.isPresent()) {
            return container.get().getModInfo().getVersion().toString();
        }
        Optional<? extends ModContainer> forgeContainer = ModList.get().getModContainerById(forgeId);
        if (forgeContainer.isPresent()) {
            return forgeContainer.get().getModInfo().getVersion().toString();
        }
        return defaultVal;
    }
}
