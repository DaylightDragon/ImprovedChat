package org.daylight.improvedchat.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.daylight.improvedchat.common.ModKeybindListeners;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.common.config.category.FiltersConfigCategory;
import org.daylight.improvedchat.common.config.category.PrefixesConfigCategory;
import org.daylight.improvedchat.common.data.TemporaryData;
import org.daylight.improvedchat.common.util.InputBasedHotkeyListener;
import org.daylight.improvedchat.common.util.stash.ChatContextMenuTools;

public class NeoForgeKeybinds {
    public static void register(RegisterKeyMappingsEvent event) {
//        event.register(MESSAGE_ADD_FILTER_KEY);
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(NeoForgeKeybinds::onKeyInput);
        initCustomKeybinds();
    }

    private static void initCustomKeybinds() {
        ModKeybindListeners.CHAT_PREFIX_SWITCH_LISTENER = new InputBasedHotkeyListener(
                () -> PrefixesConfigCategory.PREFIX_FEATURE_SWITCH_KEY,
                ModKeybindListeners::toggleChatPrefix,
                ModKeybindListeners.DEFAULT_VALIDATOR
        );

        ModKeybindListeners.CHAT_FILTER_SWITCH_LISTENER = new InputBasedHotkeyListener(
                () -> FiltersConfigCategory.CHAT_FILTER_SWITCH_KEY,
                ModKeybindListeners::toggleChatFilter,
                ModKeybindListeners.DEFAULT_VALIDATOR
        );
    }

    private static void onKeyInput(InputEvent.Key event) {
        ModKeybindListeners.CHAT_PREFIX_SWITCH_LISTENER.onRawKeyInput(event.getAction(), event.getKey());
        ModKeybindListeners.CHAT_FILTER_SWITCH_LISTENER.onRawKeyInput(event.getAction(), event.getKey());
    }

    public static void onClientTick(ClientTickEvent event) {
        TemporaryData.CHAT_PEEK_ACTIVE = ModConfig.CHAT_PEEK_FEATURE_KEY > 0 && InputConstants.isKeyDown(
                Minecraft.getInstance().getWindow().getWindow(),
                ModConfig.CHAT_PEEK_FEATURE_KEY
        );

        // clearing context menu data on closing chat (less events used here)
        if(TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE && !(Minecraft.getInstance().screen instanceof ChatScreen)) {
            ChatContextMenuTools.clearMenuData();
        }
    }
}
