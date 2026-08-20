package org.daylight.improvedchat.common;

import com.teamresourceful.resourcefulconfig.client.ConfigScreen;
import com.teamresourceful.resourcefulconfig.client.ConfigsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.common.mixininterface.IRefreshableFilterElement;
import org.daylight.improvedchat.common.util.ConfigurableHotkeyListener;

import java.util.function.Supplier;

public class ModKeybindListeners {
    private static final Supplier<Boolean> DEFAULT_VALIDATOR = () ->
            !(Minecraft.getInstance().screen instanceof ConfigScreen)
            && !(Minecraft.getInstance().screen instanceof ConfigsScreen)
            && !(Minecraft.getInstance().screen instanceof KeyBindsScreen);

    public static final ConfigurableHotkeyListener CHAT_PREFIX_SWITCH_LISTENER = new ConfigurableHotkeyListener(
            () -> ModConfig.PREFIX_FEATURE_SWITCH_KEY,
            ModKeybindListeners::toggleChatPrefix,
            DEFAULT_VALIDATOR
    );

    public static final ConfigurableHotkeyListener CHAT_FILTER_SWITCH_LISTENER = new ConfigurableHotkeyListener(
            () -> ModConfig.CHAT_FILTER_SWITCH_KEY,
            ModKeybindListeners::toggleChatFilter,
            DEFAULT_VALIDATOR
    );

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
