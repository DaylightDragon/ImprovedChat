package org.daylight.improvedchat.neoforge;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.teamresourceful.resourcefulconfig.api.client.ResourcefulConfigScreen;
import com.teamresourceful.resourcefulconfig.api.client.ResourcefulConfigUI;
import com.teamresourceful.resourcefulconfig.api.loader.Configurator;
import com.teamresourceful.resourcefulconfig.api.types.ResourcefulConfig;
import com.teamresourceful.resourcefulconfig.client.ConfigScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.common.mixininterface.IRefreshableFilterElement;

import javax.annotation.Nullable;
import java.util.function.Function;

public class ModCommands {
    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        return Commands.literal("improvedchat")
                .executes(context -> {
//                    Screen configScreen = ResourcefulConfigScreen.get(Minecraft.getInstance().screen, ImprovedChatCommon.CONFIGURATOR, ModConfig.class);
//                    Minecraft.getInstance().setScreen(configScreen);

                    Screen parent = Minecraft.getInstance().screen;
                    boolean oldFilterEnabledSetting = ModConfig.CHAT_FILTER_FEATURE_ENABLED;

                    Screen configScreen = ResourcefulConfigScreen.get(parent, ImprovedChatCommon.CONFIGURATOR, ModConfig.class);
                    Minecraft.getInstance().setScreen(configScreen);

                    if (configScreen != null) {
                        Function<Screen, Screen> factory = screen -> new ConfigScreen(screen, ImprovedChatCommon.CONFIGURATOR.getConfig(ModConfig.class)) {
                            @Override
                            public void onClose() {
                                super.onClose();

                                // refreshing chat filter
                                if(oldFilterEnabledSetting != ModConfig.CHAT_FILTER_FEATURE_ENABLED) {
                                    if((Object) Minecraft.getInstance().gui.getChat() instanceof IRefreshableFilterElement refreshableFilterElement) {
                                        refreshableFilterElement.improvedChat$refreshTrimmedChat();
                                    }
                                }
                            }
                        };
                        Minecraft.getInstance().setScreen(factory.apply(parent));
                    }

//                    ResourcefulConfigScreen.getFactory(ImprovedChatCommon.MODID).andThen(screen -> ).apply(Minecraft.getInstance().screen);
                    return Command.SINGLE_SUCCESS;
                });
    }
}
