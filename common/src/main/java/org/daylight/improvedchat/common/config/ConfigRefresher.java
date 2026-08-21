package org.daylight.improvedchat.common.config;

import net.minecraft.client.Minecraft;
import org.daylight.improvedchat.common.mixininterface.IRefreshableFilterElement;

public class ConfigRefresher {
    public static void refreshFilter(boolean oldValue) {
        if(oldValue != ModConfig.CHAT_FILTER_FEATURE_ENABLED) {
            if((Object) Minecraft.getInstance().gui.getChat() instanceof IRefreshableFilterElement refreshableFilterElement) {
                refreshableFilterElement.improvedChat$refreshTrimmedChat();
            }
        }
    }
}
