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
                .then(Commands.literal("prefix_toggle")
                        .executes(context -> {
                            toggleChatPrefix();
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("dont_clear_chat_toggle")
                        .executes(context -> {
                            toggleDontClearChat();
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("prefix_text")
                        .then(Commands.argument("text", StringArgumentType.string())
                                .executes(context -> {
                                    setPrefixText(StringArgumentType.getString(context, "text"));
                                    return Command.SINGLE_SUCCESS;
                                })
                        )
                )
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

    private static void printModState() {
        boolean enabled = ModConfig.PREFIX_FEATURE_ENABLED;
        String text = ModConfig.PREFIX_USER_SET_TEXT;
        if(Minecraft.getInstance().player == null) return;

        Minecraft.getInstance().player.sendSystemMessage(
                Component.translatable("commands.improvedchat.chatprefixfeature.info.mod_state")
                        .append(Component.literal("\n"))
                        .append(
                                Component.translatable("commands.improvedchat.chatprefixfeature.info.feature_state"))
                        .append(
                                enabled
                                        ? Component.translatable("commands.improvedchat.chatprefixfeature.info.enabled")
                                        .withStyle(style -> style
                                                .withColor(ChatFormatting.GREEN)
                                                .withBold(true))
                                        : Component.translatable("commands.improvedchat.chatprefixfeature.info.disabled")
                                        .withStyle(style -> style
                                                .withColor(ChatFormatting.RED)
                                                .withBold(true))
                        )
                        .append(Component.literal("\n"))
                        .append(Component.translatable("commands.improvedchat.chatprefixfeature.info.feature_text", text))
        );
    }

    private static void setPrefixText(String text) {
        ModConfig.PREFIX_USER_SET_TEXT = text;

        if(Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    Component.translatable("commands.improvedchat.chatprefixfeature.set_value"), true
            );
        }
    }

    private static void toggleDontClearChat() {
        ModConfig.DONT_CLEAR_CHAT_FEATURE_ENABLED = !ModConfig.DONT_CLEAR_CHAT_FEATURE_ENABLED;

        if(Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    ModConfig.DONT_CLEAR_CHAT_FEATURE_ENABLED
                            ? Component.translatable("commands.improvedchat.dontclearchat.enabled")
                            : Component.translatable("commands.improvedchat.dontclearchat.disabled"), true
            );
        }
    }

    public static void toggleChatPrefix() {
        ModConfig.PREFIX_FEATURE_ENABLED = !ModConfig.PREFIX_FEATURE_ENABLED;

        if(Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    ModConfig.PREFIX_FEATURE_ENABLED
                            ? Component.translatable("commands.improvedchat.chatprefixfeature.enabled")
                            : Component.translatable("commands.improvedchat.chatprefixfeature.disabled"), true
            );
        }
    }

    public static void toggleChatFilter() {
        ModConfig.CHAT_FILTER_FEATURE_ENABLED = !ModConfig.CHAT_FILTER_FEATURE_ENABLED;

        if((Object) Minecraft.getInstance().gui.getChat() instanceof IRefreshableFilterElement refreshableFilterElement) {
            refreshableFilterElement.improvedChat$refreshTrimmedChat();
        }

        if(Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    ModConfig.CHAT_FILTER_FEATURE_ENABLED
                            ? Component.translatable("commands.improvedchat.chatfilterfeature.enabled")
                            : Component.translatable("commands.improvedchat.chatfilterfeature.disabled"), true
            );
        }
    }
}
