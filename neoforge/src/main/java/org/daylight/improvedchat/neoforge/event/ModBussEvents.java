package org.daylight.improvedchat.neoforge.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.daylight.improvedchat.neoforge.ModKeybinds;

public class ModBussEvents {
    @SubscribeEvent
    public void onClientSetup(FMLClientSetupEvent event) {
        ModKeybinds.init();
    }

    @SubscribeEvent
    public void registerKeyMappings(RegisterKeyMappingsEvent event) {
        ModKeybinds.register(event);
    }
}
