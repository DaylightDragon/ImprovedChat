package org.daylight.improvedchat.common.config;

import com.teamresourceful.resourcefulconfig.client.ConfigScreen;
import net.minecraft.client.Minecraft;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.daylight.improvedchat.common.config.category.FiltersConfigCategory;
import org.daylight.improvedchat.common.data.TemporaryData;
import org.daylight.improvedchat.common.mixininterface.IRefreshableFilterElement;
import org.daylight.improvedchat.common.ui.screen.AllChatFiltersScreen;
import org.daylight.improvedchat.common.ui.screen.EditChatFilterRuleScreen;

public class ConfigRefresher {
    public static void refreshFilter(boolean oldValue) {
        if(oldValue != FiltersConfigCategory.CHAT_FILTER_FEATURE_ENABLED) {
            if((Object) Minecraft.getInstance().gui.getChat() instanceof IRefreshableFilterElement refreshableFilterElement) {
                refreshableFilterElement.improvedChat$refreshTrimmedChat();
            }
        }
    }

    public static void checkNeedToOpenConfig() {
        if(!TemporaryData.SHOULD_OPEN_CONFIG) return;
        TemporaryData.SHOULD_OPEN_CONFIG = false;

        boolean oldFilterEnabledSetting = FiltersConfigCategory.CHAT_FILTER_FEATURE_ENABLED;

        if(Minecraft.getInstance().screen != null) Minecraft.getInstance().screen.onClose();
        Minecraft.getInstance().setScreen(new ConfigScreen(Minecraft.getInstance().screen, ImprovedChatCommon.CONFIGURATOR.getConfig(ModConfig.class)) {
            @Override
            public void onClose() {
                super.onClose();
                ConfigRefresher.refreshFilter(oldFilterEnabledSetting);
            }
        });
    }

    public static void checkNeedToOpenRuleCreation() {
        if(TemporaryData.SHOULD_OPEN_RULE_CREATION_FROM_CHAT && TemporaryData.MESSAGE_OPTIONS_GUIMESSAGE != null) {
            TemporaryData.SHOULD_OPEN_RULE_CREATION_FROM_CHAT = false;
            Minecraft.getInstance().setScreen(new EditChatFilterRuleScreen(Minecraft.getInstance().screen, TemporaryData.MESSAGE_OPTIONS_GUIMESSAGE));
        }
    }

    public static void checkNeedToOpenRuleListScreen() {
        if(TemporaryData.SHOULD_OPEN_RULE_LIST_SCREEN) {
            TemporaryData.SHOULD_OPEN_RULE_LIST_SCREEN = false;
            Minecraft.getInstance().setScreen(new AllChatFiltersScreen(Minecraft.getInstance().screen));
        }
    }
}
