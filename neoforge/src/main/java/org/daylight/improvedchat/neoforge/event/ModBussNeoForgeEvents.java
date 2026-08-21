package org.daylight.improvedchat.neoforge.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.daylight.improvedchat.neoforge.NeoForgeKeybinds;

public class ModBussNeoForgeEvents {
    @SubscribeEvent
    public void onClientSetup(FMLClientSetupEvent event) {
        NeoForgeKeybinds.init();
    }

    @SubscribeEvent
    public void registerKeyMappings(RegisterKeyMappingsEvent event) {
        NeoForgeKeybinds.register(event);
    }
}
