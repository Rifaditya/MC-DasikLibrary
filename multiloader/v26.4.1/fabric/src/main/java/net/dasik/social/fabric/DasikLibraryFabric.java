package net.dasik.social.fabric;

import net.dasik.social.DasikLibraryMod;
import net.dasik.social.api.command.ModCommandDispatcher;
import net.dasik.social.api.gamerule.DynamicGameRuleManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.api.event.registry.RegistryAttributeHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DasikLibraryFabric implements ModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger(DasikLibraryFabric.class);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Dasik Library Fabric platform adapter");
        // Fabric API 0.170.0+26.4.1 marks BuiltInRegistries.GAME_RULE as SYNCED; vanilla InWorldGameRulesScreen
        // null-checks unknown keys, so mark OPTIONAL to preserve Fabric client sync while allowing vanilla clients to join.
        RegistryAttributeHolder.get(BuiltInRegistries.GAME_RULE).addAttribute(RegistryAttribute.OPTIONAL);
        DasikLibraryMod.init();
        ModCommandDispatcher.init();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            ModCommandDispatcher.dispatchAll(dispatcher, registryAccess, environment);
        });
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            int pruned = DynamicGameRuleManager.pruneOrphanedRules();
            if (pruned > 0) {
                LOGGER.info("DynamicGameRuleManager: Pruned {} orphaned dynamic GameRule(s) from uninstalled mods.", pruned);
            }
        });
    }
}
