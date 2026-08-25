package org.daylight.improvedchat.common;

import com.teamresourceful.resourcefulconfig.api.loader.Configurator;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.common.filter.FilterEngine;

public final class ImprovedChatCommon {
    public static final String MODID = "improvedchat";

    public static final Configurator CONFIGURATOR = new Configurator(ImprovedChatCommon.MODID);

    public static void init() {
        CONFIGURATOR.register(ModConfig.class);
        CONFIGURATOR.loadConfig(ModConfig.class);
        FilterEngine.loadFilters();
    }
}
