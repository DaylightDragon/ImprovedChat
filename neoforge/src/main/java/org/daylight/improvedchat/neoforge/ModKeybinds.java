package org.daylight.improvedchat.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.daylight.improvedchat.common.ModKeybindListeners;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.common.data.MouseData;
import org.daylight.improvedchat.common.data.TemporaryData;
import org.daylight.improvedchat.neoforge.mixin.ChatComponentAccessor;
import org.daylight.improvedchat.common.mixininterface.IGuiMessageLink;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class ModKeybinds {
//    public static final KeyMapping CHAT_PEEK_KEY = new KeyMapping("key." + ImprovedChatCommon.MODID + ".chat_peek",
//            GLFW.GLFW_KEY_UNKNOWN,
//            "key.categories." + ImprovedChatCommon.MODID);

//    public static final KeyMapping TOGGLE_PREFIX_FEATURE = new KeyMapping("key." + ImprovedChatCommon.MODID + ".toggle_prefix",
//            GLFW.GLFW_KEY_UNKNOWN,
//            "key.categories." + ImprovedChatCommon.MODID);
//
//    public static final KeyMapping TOGGLE_CHAT_FILTER_KEY = new KeyMapping("key." + ImprovedChatCommon.MODID + ".toggle_chat_filter",
//            GLFW.GLFW_KEY_UNKNOWN,
//            "key.categories." + ImprovedChatCommon.MODID);

    public static final KeyMapping MESSAGE_ADD_FILTER_KEY = new KeyMapping("key." + ImprovedChatCommon.MODID + ".message_add_filter",
            GLFW.GLFW_KEY_UNKNOWN,
            "key.categories." + ImprovedChatCommon.MODID);

    public static void register(RegisterKeyMappingsEvent event) {
//        event.register(CHAT_PEEK_KEY);
//        event.register(TOGGLE_CHAT_FILTER_KEY);
//        event.register(TOGGLE_PREFIX_FEATURE);
        event.register(MESSAGE_ADD_FILTER_KEY);
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(ModKeybinds::onKeyInput);
    }

    private static void onKeyInput(InputEvent.Key event) {
        ModKeybindListeners.CHAT_PREFIX_SWITCH_LISTENER.onRawKeyInput(event.getAction(), event.getKey());
        ModKeybindListeners.CHAT_FILTER_SWITCH_LISTENER.onRawKeyInput(event.getAction(), event.getKey());

//        if(TOGGLE_PREFIX_FEATURE.consumeClick()) {
//            ModCommands.toggleChatPrefix();
//        }
//        if(TOGGLE_CHAT_FILTER_KEY.consumeClick()) {
//            ModCommands.toggleChatFilter();
//        }

//        if(MESSAGE_ADD_FILTER_KEY.getKey().getValue() == event.getKey()) {
//            if(Minecraft.getInstance().screen instanceof ChatScreen) {
//                openSelectedMessageFilterMenu();
//            }
//        }
//        if(MESSAGE_ADD_FILTER_KEY.consumeClick()) {
//            openSelectedMessageFilterMenu();
//        }
    }

    public static void onClientTick(ClientTickEvent event) {
        TemporaryData.CHAT_PEEK_ACTIVE = InputConstants.isKeyDown(
                Minecraft.getInstance().getWindow().getWindow(),
                ModConfig.CHAT_PEEK_FEATURE_KEY
        );

        if(MESSAGE_ADD_FILTER_KEY.isDown()) {
            openSelectedMessageFilterMenu();
        }

        // cleanup, in tick so less platform dependent events are used
        if(TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE && !(Minecraft.getInstance().screen instanceof ChatScreen)) {
            TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE = false;
            TemporaryData.MESSAGE_OPTIONS_GUIMESSAGE = null;
            TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM = -1;
            TemporaryData.MESSAGE_OPTIONS_INITIATION_X_POS = -1;
        }
    }

    public static void checkRightClick() { //TODO better detection
        if (!(Minecraft.getInstance().screen instanceof ChatScreen)) return;
        ChatComponent chat = Minecraft.getInstance().gui.getChat();

        if(chat instanceof ChatComponentAccessor chatComponentAccessor) {
            if(chatComponentAccessor.improvedChat$isChatHidden()) return;
            if(chatComponentAccessor.improvedChat$screenToChatX(MouseData.MOUSE_X) >= chatComponentAccessor.improvedChat$getWidth() / chatComponentAccessor.improvedChat$getScale()) return;

            int lineNumber = chatComponentAccessor.improvedChat$getMessageLineIndexAt(
                    chatComponentAccessor.improvedChat$screenToChatX(MouseData.MOUSE_X),
                    chatComponentAccessor.improvedChat$screenToChatY(MouseData.MOUSE_Y)
            );

            List<GuiMessage.Line> trimmedMessages = chatComponentAccessor.improvedChat$getTrimmedMessages();
            if(lineNumber < 0 || lineNumber >= trimmedMessages.size()) return;

            GuiMessage.Line line = trimmedMessages.get(lineNumber);
//            if(line.content() != null && Minecraft.getInstance().player != null) {
//                Minecraft.getInstance().player.displayClientMessage(Component.literal(line.content().toString()), true);
//            }
            if((Object) line instanceof IGuiMessageLink guiMessageLink && guiMessageLink.improvedChat$getMessage() != null) {
                GuiMessage message = guiMessageLink.improvedChat$getMessage();
                System.out.println(message.content().getString());

                TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE = true;
                TemporaryData.MESSAGE_OPTIONS_GUIMESSAGE = message;
                TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM = lineNumber;
                TemporaryData.MESSAGE_OPTIONS_INITIATION_X_POS = MouseData.MOUSE_X; //chatComponentAccessor.improvedChat$screenToChatX();
//                TemporaryData.MESSAGE_OPTIONS_Y_POS = ;
            }
        }
    }

    private static void openSelectedMessageFilterMenu() {

    }
}
