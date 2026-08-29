package org.daylight.fabric.client;


import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.daylight.improvedchat.common.ModKeybindListeners;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.common.config.category.FiltersConfigCategory;
import org.daylight.improvedchat.common.config.category.PrefixesConfigCategory;
import org.daylight.improvedchat.common.data.TemporaryData;
import org.daylight.improvedchat.common.util.TickBasedHotkeyListener;
import org.daylight.improvedchat.common.util.stash.ChatContextMenuTools;
import org.lwjgl.glfw.GLFW;

public class FabricKeybinds {
    public static KeyMapping MESSAGE_ADD_FILTER_KEY;

    public static void register() {
        MESSAGE_ADD_FILTER_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key." + ImprovedChatCommon.MODID + ".message_add_filter",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "key.categories." + ImprovedChatCommon.MODID
        ));

        initCustomKeybinds();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ModKeybindListeners.CHAT_PREFIX_SWITCH_LISTENER.tick();
            ModKeybindListeners.CHAT_FILTER_SWITCH_LISTENER.tick();

            TemporaryData.CHAT_PEEK_ACTIVE = ModConfig.CHAT_PEEK_FEATURE_KEY > 0 && InputConstants.isKeyDown(
                    Minecraft.getInstance().getWindow().getWindow(),
                    ModConfig.CHAT_PEEK_FEATURE_KEY
            );

            // clearing context menu data on closing chat
            if(TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE && !(Minecraft.getInstance().screen instanceof ChatScreen)) {
                ChatContextMenuTools.clearMenuData();
            }

//            InputConstants.Key toggleBound = MESSAGE_ADD_FILTER_KEY.getDefaultKey();
//            if (toggleBound.getType() == InputConstants.Type.KEYSYM) {
//                boolean down = InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), toggleBound.getValue());
//                if (down) {
//                    System.out.println("Opening");
//                    client.setScreen(new ConfirmScreen(
//                            b -> client.setScreen(null),
//                            Component.literal("Test"),
//                            Component.literal("Works")
//                    ));
//                }
//            }
        });
    }

    private static void initCustomKeybinds() {
        ModKeybindListeners.CHAT_PREFIX_SWITCH_LISTENER = new TickBasedHotkeyListener(
                () -> PrefixesConfigCategory.PREFIX_FEATURE_SWITCH_KEY,
                ModKeybindListeners::toggleChatPrefix,
                ModKeybindListeners.DEFAULT_VALIDATOR
        );
    
        ModKeybindListeners.CHAT_FILTER_SWITCH_LISTENER = new TickBasedHotkeyListener(
                () -> FiltersConfigCategory.CHAT_FILTER_SWITCH_KEY,
                ModKeybindListeners::toggleChatFilter,
                ModKeybindListeners.DEFAULT_VALIDATOR
        );
    }

    public static void checkRightClick() {

    }
}
