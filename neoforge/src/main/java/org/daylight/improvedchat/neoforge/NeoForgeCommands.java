package org.daylight.improvedchat.neoforge;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.teamresourceful.resourcefulconfig.api.client.ResourcefulConfigScreen;
import com.teamresourceful.resourcefulconfig.client.ConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.daylight.improvedchat.common.config.ConfigRefresher;
import org.daylight.improvedchat.common.config.ModConfig;

import java.util.function.Function;

public class NeoForgeCommands {
    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        return Commands.literal("improvedchat")
                .executes(context -> {
                    Screen parent = Minecraft.getInstance().screen;
                    boolean oldFilterEnabledSetting = ModConfig.CHAT_FILTER_FEATURE_ENABLED;

                    Screen configScreen = ResourcefulConfigScreen.get(parent, ImprovedChatCommon.CONFIGURATOR, ModConfig.class);
                    Minecraft.getInstance().setScreen(configScreen);

                    if (configScreen != null) {
                        Function<Screen, Screen> factory = screen -> new ConfigScreen(screen, ImprovedChatCommon.CONFIGURATOR.getConfig(ModConfig.class)) {
                            @Override
                            public void onClose() {
                                super.onClose();
                                ConfigRefresher.refreshFilter(oldFilterEnabledSetting);
                            }
                        };
                        Minecraft.getInstance().setScreen(factory.apply(parent));
                    }

                    return Command.SINGLE_SUCCESS;
                });
    }
}
