package net.dasik.social.neoforge;

import net.dasik.social.DasikLibraryMod;
import net.dasik.social.api.command.ModCommandDispatcher;
import net.dasik.social.api.gamerule.DynamicGameRuleManager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("dasik_library")
public class DasikLibraryNeoForge {
    private static final Logger LOGGER = LoggerFactory.getLogger(DasikLibraryNeoForge.class);

    public DasikLibraryNeoForge(IEventBus modEventBus) {
        DasikLibraryMod.init();
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        ModCommandDispatcher.dispatchAll(event.getDispatcher(), event.getBuildContext(), event.getCommandSelection());
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        int pruned = DynamicGameRuleManager.pruneOrphanedRules();
        if (pruned > 0) {
            LOGGER.info("DynamicGameRuleManager: Pruned {} orphaned dynamic GameRule(s) from uninstalled mods.", pruned);
        }
    }
}
