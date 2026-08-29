package org.daylight.improvedchat.common.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Category;
import com.teamresourceful.resourcefulconfig.api.annotations.Config;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigOption;
import com.teamresourceful.resourcefulconfig.api.types.options.EntryType;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.daylight.improvedchat.common.config.category.FiltersConfigCategory;
import org.daylight.improvedchat.common.config.category.PrefixesConfigCategory;
import org.lwjgl.glfw.GLFW;

@Config(value = "improved_chat_settings", categories = { FiltersConfigCategory.class, PrefixesConfigCategory.class })
public class ModConfig {
    @ConfigOption.Separator(value = "General", description = "Miscellaneous features")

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
}
