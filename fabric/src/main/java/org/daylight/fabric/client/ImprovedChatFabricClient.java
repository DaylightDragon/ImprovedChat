package org.daylight.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import org.daylight.fabric.client.events.GeneralFabricEvents;
import org.daylight.improvedchat.common.ImprovedChatCommon;

public final class ImprovedChatFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricCommands.init();
        FabricKeybinds.register();
        GeneralFabricEvents.init();

        ImprovedChatCommon.init();
    }
}
