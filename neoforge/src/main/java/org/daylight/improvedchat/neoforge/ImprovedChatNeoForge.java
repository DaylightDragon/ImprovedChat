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

    public ImprovedChatNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.register(new ModBussEvents());

        ImprovedChatCommon.init();
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    }
}
