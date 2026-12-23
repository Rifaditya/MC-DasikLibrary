package net.dasik.social.fabric;

import net.dasik.social.api.client.prompt.ClientPromptManager;
import net.dasik.social.api.config.DasikClientConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

@Environment(EnvType.CLIENT)
public class DasikLibraryClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DasikClientConfig.load();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ClientPromptManager.onWorldJoin(client);
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientPromptManager.onWorldDisconnect();
        });

        ClientTickEvents.END_CLIENT_TICK.register(ClientPromptManager::onClientTick);
    }
}
