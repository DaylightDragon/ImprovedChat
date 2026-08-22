package org.daylight.fabric.client.events;

import com.mojang.blaze3d.platform.InputConstants;
import com.teamresourceful.resourcefulconfig.client.ConfigScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import org.daylight.fabric.client.FabricKeybinds;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.daylight.improvedchat.common.config.ConfigRefresher;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.common.data.MouseData;
import org.daylight.improvedchat.common.data.TemporaryData;
import org.daylight.improvedchat.common.util.stash.MessageContextMenuTools;

public class GeneralFabricEvents {
    public static void init() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            MouseData.MOUSE_X = client.mouseHandler.xpos() * client.getWindow().getGuiScaledWidth()
                    / client.getWindow().getScreenWidth();

            MouseData.MOUSE_Y = client.mouseHandler.ypos() * client.getWindow().getGuiScaledHeight()
                    / client.getWindow().getScreenHeight();

            MouseData.MOUSE_PRESS_X = MouseData.MOUSE_X;
            MouseData.MOUSE_PRESS_Y = MouseData.MOUSE_Y;

            ConfigRefresher.checkNeedToOpenConfig();
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            ScreenMouseEvents.beforeMouseClick(screen).register((screen1, mouseX, mouseY, button) -> {
                MessageContextMenuTools.clearMenuData();
                if(button == InputConstants.MOUSE_BUTTON_RIGHT) {
                    FabricKeybinds.checkRightClick();
                }
            });
        });


    }
}
