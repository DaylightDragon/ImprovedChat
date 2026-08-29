package org.daylight.improvedchat.common;

import com.teamresourceful.resourcefulconfig.client.ConfigScreen;
import com.teamresourceful.resourcefulconfig.client.ConfigsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.common.config.category.FiltersConfigCategory;
import org.daylight.improvedchat.common.config.category.PrefixesConfigCategory;
import org.daylight.improvedchat.common.mixininterface.IRefreshableFilterElement;
import org.daylight.improvedchat.common.util.IHotkeyListener;
import org.daylight.improvedchat.common.util.InputBasedHotkeyListener;

import java.util.function.Supplier;

public class ModKeybindListeners {
    public static final Supplier<Boolean> DEFAULT_VALIDATOR = () -> Minecraft.getInstance().screen == null;
//            !(Minecraft.getInstance().screen instanceof ConfigScreen)
//            && !(Minecraft.getInstance().screen instanceof ConfigsScreen)
//            && !(Minecraft.getInstance().screen instanceof KeyBindsScreen);

    public static IHotkeyListener CHAT_PREFIX_SWITCH_LISTENER;

    public static IHotkeyListener CHAT_FILTER_SWITCH_LISTENER;

    public static void toggleChatPrefix() {
        PrefixesConfigCategory.PREFIX_FEATURE_ENABLED = !PrefixesConfigCategory.PREFIX_FEATURE_ENABLED;

        if(Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    PrefixesConfigCategory.PREFIX_FEATURE_ENABLED
                            ? Component.translatable("commands.improvedchat.chatprefixfeature.enabled")
                            : Component.translatable("commands.improvedchat.chatprefixfeature.disabled"), true
            );
        }
    }

    public static void toggleChatFilter() {
        FiltersConfigCategory.CHAT_FILTER_FEATURE_ENABLED = !FiltersConfigCategory.CHAT_FILTER_FEATURE_ENABLED;

        if((Object) Minecraft.getInstance().gui.getChat() instanceof IRefreshableFilterElement refreshableFilterElement) {
            refreshableFilterElement.improvedChat$refreshTrimmedChat();
        }

        if(Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    FiltersConfigCategory.CHAT_FILTER_FEATURE_ENABLED
                            ? Component.translatable("commands.improvedchat.chatfilterfeature.enabled")
                            : Component.translatable("commands.improvedchat.chatfilterfeature.disabled"), true
            );
        }
    }
}
