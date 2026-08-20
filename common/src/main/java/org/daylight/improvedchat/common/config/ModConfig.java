package org.daylight.improvedchat.common.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Config;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigOption;
import com.teamresourceful.resourcefulconfig.api.types.options.EntryType;
import org.daylight.improvedchat.common.ImprovedChatCommon;

@Config(value = ImprovedChatCommon.MODID)
public class ModConfig {
    @ConfigEntry(
            id = "prefixFeatureEnabled",
            translation = "improvedchat.config.feature.prefix.name"
    )
    public static boolean PREFIX_FEATURE_ENABLED = false;

    @ConfigEntry(
            id = "dontClearChatFeatureEnabled",
            translation = "improvedchat.config.feature.dontclearchat.name"
    )
    public static boolean DONT_CLEAR_CHAT_FEATURE_ENABLED = false;

    @ConfigEntry(
            id = "ChatFilterFeatureEnabled",
            translation = "improvedchat.config.feature.chatfilter.name"
    )
    public static boolean CHAT_FILTER_FEATURE_ENABLED = false;

    @ConfigEntry(
            id = "prefixUserSetText",
            translation = "improvedchat.config.feature.prefixusersettext.name"
    )
    public static String PREFIX_USER_SET_TEXT = "";
}
