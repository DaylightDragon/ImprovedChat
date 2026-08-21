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

public class GeneralFabricEvents {
    public static void init() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            MouseData.MOUSE_X = client.mouseHandler.xpos() * client.getWindow().getGuiScaledWidth()
                    / client.getWindow().getScreenWidth();

            MouseData.MOUSE_Y = client.mouseHandler.ypos() * client.getWindow().getGuiScaledHeight()
                    / client.getWindow().getScreenHeight();

            checkNeedToOpenConfig();
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            ScreenMouseEvents.beforeMouseClick(screen).register((screen1, mouseX, mouseY, button) -> {
                if(button == InputConstants.MOUSE_BUTTON_RIGHT) {
                    FabricKeybinds.checkRightClick();
                }
            });
        });


    }

    private static void checkNeedToOpenConfig() {
        if(!TemporaryData.SHOULD_OPEN_CONFIG) return;
        TemporaryData.SHOULD_OPEN_CONFIG = false;

        boolean oldFilterEnabledSetting = ModConfig.CHAT_FILTER_FEATURE_ENABLED;

        System.out.println(ImprovedChatCommon.CONFIGURATOR.getConfig(ModConfig.class));
        Minecraft.getInstance().setScreen(new ConfigScreen(Minecraft.getInstance().screen, ImprovedChatCommon.CONFIGURATOR.getConfig(ModConfig.class)) {
            @Override
            public void onClose() {
                super.onClose();
                ConfigRefresher.refreshFilter(oldFilterEnabledSetting);
            }
        });

//        System.out.println("Opening a screen");
//        Minecraft.getInstance().setScreen(new ConfirmScreen(
//                confirmed -> Minecraft.getInstance().setScreen(null),
//                Component.literal("Test"),
//                Component.literal("Works")
//        ));
    }
}
