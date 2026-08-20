package org.daylight.improvedchat.neoforge;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.daylight.improvedchat.neoforge.event.ModBussEvents;
import org.slf4j.Logger;

@Mod(ImprovedChatCommon.MODID)
public class ImprovedChatNeoForge {
    private static final Logger log = LogUtils.getLogger();

    // The constructor for the mod class is the first code thImprovedChatNeoForge.MODIDat is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public ImprovedChatNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (Chatprefix) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
//        NeoForge.EVENT_BUS.register(this);

        modEventBus.register(new ModBussEvents());

        ImprovedChatCommon.init();
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    }
}
