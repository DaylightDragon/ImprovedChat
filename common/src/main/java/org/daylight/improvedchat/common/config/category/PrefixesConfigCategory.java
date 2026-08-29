package org.daylight.improvedchat.common.config.category;

import com.teamresourceful.resourcefulconfig.api.annotations.Category;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigOption;

@Category("Prefixes")
public class PrefixesConfigCategory {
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
