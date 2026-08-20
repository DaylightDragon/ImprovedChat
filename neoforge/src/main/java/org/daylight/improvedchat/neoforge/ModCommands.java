package org.daylight.improvedchat.neoforge;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.neoforge.mixininterface.IRefreshableFilterElement;

public class ModCommands {
    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        return Commands.literal("chattweaks")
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
                    printModState();
                    return Command.SINGLE_SUCCESS;
                });
    }

    private static void printModState() {
        boolean enabled = Config.isPrefixFeatureEnabled();
        String text = Config.getPrefixText();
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
        Config.setPrefixFeatureText(text);

        if(Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    Component.translatable("commands.improvedchat.chatprefixfeature.set_value"), true
            );
        }
    }

    private static void toggleDontClearChat() {
        Config.setNoChatClearFeatureEnabled(!Config.isNoChatClearFeatureEnabled());

        if(Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    Config.isNoChatClearFeatureEnabled()
                            ? Component.translatable("commands.improvedchat.dontclearchat.enabled")
                            : Component.translatable("commands.improvedchat.dontclearchat.disabled"), true
            );
        }
    }

    public static void toggleChatPrefix() {
        Config.setPrefixFeatureEnabled(!Config.isPrefixFeatureEnabled());

        if(Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    Config.isPrefixFeatureEnabled()
                            ? Component.translatable("commands.improvedchat.chatprefixfeature.enabled")
                            : Component.translatable("commands.improvedchat.chatprefixfeature.disabled"), true
            );
        }
    }

    public static void toggleChatFilter() {
        Config.setChatFilterEnabled(!Config.isChatFilterEnabled());

        if((Object) Minecraft.getInstance().gui.getChat() instanceof IRefreshableFilterElement refreshableFilterElement) {
            refreshableFilterElement.improvedChat$refreshTrimmedChat();
        }

        if(Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                Config.isChatFilterEnabled()
                        ? Component.translatable("commands.improvedchat.chatfilterfeature.enabled")
                        : Component.translatable("commands.improvedchat.chatfilterfeature.disabled"), true
            );
        }
    }
}
