package org.daylight.improvedchat.common.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Config;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigOption;
import com.teamresourceful.resourcefulconfig.api.types.options.EntryType;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.lwjgl.glfw.GLFW;

@Config(value = "improved_chat_settings")
public class ModConfig {
    @ConfigOption.Separator(value = "General", description = "General features and options")

    @ConfigEntry(
            id = "dontClearChatFeatureEnabled",
            translation = "improvedchat.config.feature.dontclearchat.name"
    )
    public static boolean DONT_CLEAR_CHAT_FEATURE_ENABLED = false;

    @ConfigOption.Keybind
    @ConfigEntry(
            id = "chatPeekFeatureKey",
            translation = "improvedchat.config.feature.key.chatpeek.name"
    )
    public static int CHAT_PEEK_FEATURE_KEY = 0;

    @ConfigOption.Separator(value = "Filters", description = "Features related to filtering chat messages")

    @ConfigEntry(
            id = "chatFilterFeatureEnabled",
            translation = "improvedchat.config.feature.chatfilter.name"
    )
    public static boolean CHAT_FILTER_FEATURE_ENABLED = false;

    @ConfigOption.Keybind
    @ConfigEntry(
            id = "chatFilterFeatureSwitchKey",
            translation = "improvedchat.config.feature.key.switch.chatfilter.name"
    )
    public static int CHAT_FILTER_SWITCH_KEY = 0;

    @ConfigOption.Separator(value = "Prefixes", description = "Features related to adding prefixes")

    @ConfigEntry(
            id = "prefixFeatureEnabled",
            translation = "improvedchat.config.feature.prefix.name"
    )
    public static boolean PREFIX_FEATURE_ENABLED = false;

    @ConfigEntry(
            id = "prefixUserSetText",
            translation = "improvedchat.config.feature.prefixusersettext.name"
    )
    public static String PREFIX_USER_SET_TEXT = "";

    @ConfigOption.Keybind
    @ConfigEntry(
            id = "chatPrefixFeatureSwitchKey",
            translation = "improvedchat.config.feature.key.switch.chatprefix.name"
    )
    public static int PREFIX_FEATURE_SWITCH_KEY = 0;
}
