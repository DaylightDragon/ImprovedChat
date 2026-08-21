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
import org.daylight.improvedchat.common.mixin.ChatComponentAccessor;
import org.daylight.improvedchat.common.mixininterface.IGuiMessageLink;
import org.daylight.improvedchat.common.util.InputBasedHotkeyListener;
import org.daylight.improvedchat.common.util.stash.MessageContextMenuTools;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class NeoForgeKeybinds {
    public static final KeyMapping MESSAGE_ADD_FILTER_KEY = new KeyMapping("key." + ImprovedChatCommon.MODID + ".message_add_filter",
            GLFW.GLFW_KEY_UNKNOWN,
            "key.categories." + ImprovedChatCommon.MODID);

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(MESSAGE_ADD_FILTER_KEY);
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(NeoForgeKeybinds::onKeyInput);
        initCustomKeybinds();
    }

    private static void initCustomKeybinds() {
        ModKeybindListeners.CHAT_PREFIX_SWITCH_LISTENER = new InputBasedHotkeyListener(
                () -> ModConfig.PREFIX_FEATURE_SWITCH_KEY,
                ModKeybindListeners::toggleChatPrefix,
                ModKeybindListeners.DEFAULT_VALIDATOR
        );

        ModKeybindListeners.CHAT_FILTER_SWITCH_LISTENER = new InputBasedHotkeyListener(
                () -> ModConfig.CHAT_FILTER_SWITCH_KEY,
                ModKeybindListeners::toggleChatFilter,
                ModKeybindListeners.DEFAULT_VALIDATOR
        );
    }

    private static void onKeyInput(InputEvent.Key event) {
        ModKeybindListeners.CHAT_PREFIX_SWITCH_LISTENER.onRawKeyInput(event.getAction(), event.getKey());
        ModKeybindListeners.CHAT_FILTER_SWITCH_LISTENER.onRawKeyInput(event.getAction(), event.getKey());
    }

    public static void onClientTick(ClientTickEvent event) {
        TemporaryData.CHAT_PEEK_ACTIVE = InputConstants.isKeyDown(
                Minecraft.getInstance().getWindow().getWindow(),
                ModConfig.CHAT_PEEK_FEATURE_KEY
        );

        if(MESSAGE_ADD_FILTER_KEY.isDown()) {
            openSelectedMessageFilterMenu();
        }

        // clearing context menu data on closing chat (less events used here)
        if(TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE && !(Minecraft.getInstance().screen instanceof ChatScreen)) {
            MessageContextMenuTools.clearMenuData();
        }
    }

    public static void checkRightClick() {
        if (!(Minecraft.getInstance().screen instanceof ChatScreen)) return;
        ChatComponent chat = Minecraft.getInstance().gui.getChat();

        if (!(chat instanceof ChatComponentAccessor chatComponentAccessor)) return;
        if (chatComponentAccessor.improvedChat$isChatHidden()) return;

        // Получаем координаты мыши в scaled space (уже в GUI координатах)
        double mouseX = MouseData.MOUSE_X;
        double mouseY = MouseData.MOUSE_Y;

        // Преобразуем в координаты чата
        double chatX = chatComponentAccessor.improvedChat$screenToChatX(mouseX);
        double chatY = chatComponentAccessor.improvedChat$screenToChatY(mouseY);

        // Проверяем находится ли клик в пределах ширины чата
        double scale = chatComponentAccessor.improvedChat$getScale();
        double chatWidth = chatComponentAccessor.improvedChat$getWidth() / scale;

        // Отладка
//        System.out.println("Mouse: " + MouseData.MOUSE_X + ", " + MouseData.MOUSE_Y);
//        System.out.println("Chat X: " + chatComponentAccessor.improvedChat$screenToChatX(MouseData.MOUSE_X));
//        System.out.println("Chat Y: " + chatComponentAccessor.improvedChat$screenToChatY(MouseData.MOUSE_Y));
//        System.out.println("Chat Width: " + chatComponentAccessor.improvedChat$getWidth() / chatComponentAccessor.improvedChat$getScale());

        // Оригинальная проверка из getMessageLineIndexAt
        if (chatX < -4.0F || chatX > Math.floor(chatWidth)) {
            return;
        }

        // Временное "включение фокуса" для проверки (обходной путь)
        // Можно добавить метод в аксессор для временного игнорирования isChatFocused()
        if (!chatComponentAccessor.improvedChat$isChatFocused()) {
            // Если чат не в фокусе, но клик в области чата, всё равно проверяем вручную
            int linesPerPage = chatComponentAccessor.improvedChat$getLinesPerPage();
            int trimmedSize = chatComponentAccessor.improvedChat$getTrimmedMessages().size();
            int maxLines = Math.min(linesPerPage, trimmedSize);

            if (chatY >= 0.0F && chatY < maxLines) {
                int lineNumber = (int) Math.floor(chatY + chatComponentAccessor.improvedChat$getChatScrollbarPos());

                if (lineNumber >= 0 && lineNumber < trimmedSize) {
                    List<GuiMessage.Line> trimmedMessages = chatComponentAccessor.improvedChat$getTrimmedMessages();
                    GuiMessage.Line line = trimmedMessages.get(lineNumber);

                    if ((Object) line instanceof IGuiMessageLink guiMessageLink &&
                            guiMessageLink.improvedChat$getMessage() != null) {

                        GuiMessage message = guiMessageLink.improvedChat$getMessage();

                        TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE = true;
                        TemporaryData.MESSAGE_OPTIONS_GUIMESSAGE = message;
                        TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM = lineNumber;
                        TemporaryData.MESSAGE_OPTIONS_INITIATION_X_POS = mouseX;
//                        TemporaryData.MESSAGE_OPTIONS_INITIATION_Y_POS = mouseY;
                    }
                }
            }
        } else {
            // Оригинальный путь, если чат в фокусе
            int lineNumber = chatComponentAccessor.improvedChat$getMessageLineIndexAt(chatX, chatY);

            if (lineNumber >= 0 && lineNumber < chatComponentAccessor.improvedChat$getTrimmedMessages().size()) {
                List<GuiMessage.Line> trimmedMessages = chatComponentAccessor.improvedChat$getTrimmedMessages();
                GuiMessage.Line line = trimmedMessages.get(lineNumber);

                if ((Object) line instanceof IGuiMessageLink guiMessageLink &&
                        guiMessageLink.improvedChat$getMessage() != null) {

                    GuiMessage message = guiMessageLink.improvedChat$getMessage();

                    TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE = true;
                    TemporaryData.MESSAGE_OPTIONS_GUIMESSAGE = message;
                    TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM = lineNumber;
                    TemporaryData.MESSAGE_OPTIONS_INITIATION_X_POS = mouseX;
//                    TemporaryData.MESSAGE_OPTIONS_INITIATION_Y_POS = mouseY;
                }
            }
        }
    }

    private static void openSelectedMessageFilterMenu() {

    }
}
