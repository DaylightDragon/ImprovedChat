package org.daylight.improvedchat.common.config.category;

import com.teamresourceful.resourcefulconfig.api.annotations.Category;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigButton;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigOption;
import org.daylight.improvedchat.common.data.TemporaryData;

@Category("Filters")
public class FiltersConfigCategory {
    @ConfigButton(text = "config.improvedconfig.button.open_menu.filters", title = "Filters Editor")
    public static final Runnable openFiltersListButton = () -> {
        TemporaryData.SHOULD_OPEN_RULE_LIST_SCREEN = true;
    };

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
}
