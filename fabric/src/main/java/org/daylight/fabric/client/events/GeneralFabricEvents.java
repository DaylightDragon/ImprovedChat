package org.daylight.fabric.client.events;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import org.daylight.fabric.client.FabricKeybinds;
import org.daylight.improvedchat.common.config.ConfigRefresher;
import org.daylight.improvedchat.common.data.MouseData;
import org.daylight.improvedchat.common.util.stash.ChatContextMenuTools;

public class GeneralFabricEvents {
    public static void init() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            MouseData.updateOnMovement();

            ConfigRefresher.checkNeedToOpenConfig();
            ConfigRefresher.checkNeedToOpenRuleCreation();
            ConfigRefresher.checkNeedToOpenRuleListScreen();
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            ScreenMouseEvents.beforeMouseClick(screen).register((screen1, mouseX, mouseY, button) -> {
                MouseData.MOUSE_X = mouseX;
                MouseData.MOUSE_Y = mouseY;

                MouseData.MOUSE_PRESS_X = mouseX;
                MouseData.MOUSE_PRESS_Y = mouseY;

                ChatContextMenuTools.checkContextMenuInteraction(button);
            });
        });


    }
}
