package org.daylight.improvedchat.neoforge.event;

import com.mojang.blaze3d.platform.InputConstants;
import com.teamresourceful.resourcefulconfig.api.client.ResourcefulConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.daylight.improvedchat.neoforge.ImprovedChatNeoForge;
import org.daylight.improvedchat.neoforge.ModCommands;
import org.daylight.improvedchat.neoforge.ModKeybinds;
import org.daylight.improvedchat.common.data.MouseData;

@EventBusSubscriber(modid = ImprovedChatCommon.MODID, value = Dist.CLIENT)
public class GeneralEvents {
    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(ModCommands.register());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        ModKeybinds.onClientTick(event);
    }

    @SubscribeEvent
    public static void onMouseMove(ScreenEvent.MouseDragged.Pre event) {
        MouseData.MOUSE_X = event.getMouseX();
        MouseData.MOUSE_Y = event.getMouseY();
    }

    @SubscribeEvent
    public static void onMousePress(ScreenEvent.MouseButtonPressed.Pre event) {
        if(event.getButton() == InputConstants.MOUSE_BUTTON_RIGHT) {
            ModKeybinds.checkRightClick();
        }
    }

//    @SubscribeEvent
//    public static void onRegisterConfigs(RegisterClientConfigGuiFactoriesEvent event) {
//        event.register("your_mod_id", ResourcefulConfigScreen.getFactory("your_mod_id"));
//    }
}
