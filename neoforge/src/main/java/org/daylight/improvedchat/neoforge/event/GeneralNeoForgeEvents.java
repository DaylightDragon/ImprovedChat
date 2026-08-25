package org.daylight.improvedchat.neoforge.event;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.daylight.improvedchat.common.config.ConfigRefresher;
import org.daylight.improvedchat.common.util.stash.ChatContextMenuTools;
import org.daylight.improvedchat.neoforge.NeoForgeCommands;
import org.daylight.improvedchat.neoforge.NeoForgeKeybinds;
import org.daylight.improvedchat.common.data.MouseData;

@EventBusSubscriber(modid = ImprovedChatCommon.MODID, value = Dist.CLIENT)
public class GeneralNeoForgeEvents {
    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(NeoForgeCommands.register());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        NeoForgeKeybinds.onClientTick(event);
        MouseData.updateOnMovement();

        ConfigRefresher.checkNeedToOpenConfig();
        ConfigRefresher.checkNeedToOpenRuleCreation();
        ConfigRefresher.checkNeedToOpenRuleListScreen();
    }

    @SubscribeEvent
    public static void onMousePress(ScreenEvent.MouseButtonPressed.Pre event) {
        MouseData.MOUSE_X = event.getMouseX();
        MouseData.MOUSE_Y = event.getMouseY();

        MouseData.MOUSE_PRESS_X = event.getMouseX();
        MouseData.MOUSE_PRESS_Y = event.getMouseY();

        ChatContextMenuTools.checkContextMenuInteraction(event.getButton());
    }

//    @SubscribeEvent
//    public static void onRegisterConfigs(RegisterClientConfigGuiFactoriesEvent event) {
//        event.register("your_mod_id", ResourcefulConfigScreen.getFactory("your_mod_id"));
//    }
}
