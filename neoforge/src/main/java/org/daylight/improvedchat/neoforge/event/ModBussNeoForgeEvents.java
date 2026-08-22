package org.daylight.improvedchat.neoforge.event;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMaterialAtlasesEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import org.daylight.improvedchat.common.ImprovedChatCommon;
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

    public static final ResourceLocation CUSTOM_GUI_ATLAS = ResourceLocation.fromNamespaceAndPath(ImprovedChatCommon.MODID, "textures/gui/custom_atlas");

    @SubscribeEvent
    public void onStitch(RegisterMaterialAtlasesEvent event) {
        event.register(
                ResourceLocation.fromNamespaceAndPath(ImprovedChatCommon.MODID, "message_outline_atlas"),
                ResourceLocation.fromNamespaceAndPath(ImprovedChatCommon.MODID, "atlases/message_outline_atlas")
        );
    }
}
