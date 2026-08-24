package org.daylight.improvedchat.common.util.stash;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import org.daylight.improvedchat.common.data.MouseData;
import org.daylight.improvedchat.common.data.TemporaryData;
import org.daylight.improvedchat.common.dto.ChatContextMenuButton;
import org.daylight.improvedchat.common.dto.PosDefinedDoubleRect;
import org.daylight.improvedchat.common.dto.SizeDefinedIntRect;
import org.daylight.improvedchat.common.mixin.ChatComponentAccessor;
import org.daylight.improvedchat.common.mixininterface.IGuiMessageLink;

import java.util.List;
import java.util.Map;

public class ChatContextMenuTools {
    public static void clearMenuData() {
        TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE = false;
//        TemporaryData.MESSAGE_OPTIONS_GUIMESSAGE = null;
        TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM = -1;
        TemporaryData.MESSAGE_OPTIONS_INITIATION_X_POS = -1;
        TemporaryData.MESSAGE_OPTIONS_INITIATION_Y_POS = -1;
        TemporaryData.CHAT_MENU_RECT = null;
        TemporaryData.CHAT_MENU_BUTTON_RECTS.clear();
    }

    public static boolean isMouseOverButton(PosDefinedDoubleRect buttonBounds, int mouseX, int mouseY) {
        return mouseX >= buttonBounds.x1() && mouseX <= buttonBounds.x2() &&
                mouseY >= buttonBounds.y1() && mouseY <= buttonBounds.y2();
    }

    public static boolean isMouseOverButton(SizeDefinedIntRect buttonBounds, int mouseX, int mouseY) {
        return mouseX >= buttonBounds.x() && mouseX <= buttonBounds.x() + buttonBounds.width() &&
                mouseY >= buttonBounds.y() && mouseY <= buttonBounds.y() + buttonBounds.height();
    }

    public static void performButtonAction(ChatContextMenuButton buttonType) {
        switch (buttonType) {
            case COPY -> performCopyAction();
            case ADD_FILTER -> performAddFilterAction();
        }
        closeMenu();
    }

    private static void performCopyAction() {
        if(TemporaryData.MESSAGE_OPTIONS_GUIMESSAGE == null) return;

        String text = TemporaryData.MESSAGE_OPTIONS_GUIMESSAGE.content().getString();

//        GLFW.glfwSetClipboardString(Minecraft.getInstance().getWindow().getWindow(), text   );

        Minecraft.getInstance().keyboardHandler.setClipboard(text); // wow this exists
    }

    private static void performAddFilterAction() {
        TemporaryData.SHOULD_OPEN_RULE_CREATION_FROM_CHAT = true;
    }

    public static void closeMenu() {
        clearMenuData();
    };

    public static void checkContextMenuInteraction(int button) {
        boolean isOverChatMenu = TemporaryData.CHAT_MENU_RECT != null && ChatContextMenuTools.isMouseOverButton(TemporaryData.CHAT_MENU_RECT, (int) MouseData.MOUSE_X, (int) MouseData.MOUSE_Y);
//        System.out.println("Menu at: " + TemporaryData.CHAT_MENU_RECT);
//        System.out.println("Cursor: " + MouseData.MOUSE_X + ", " + MouseData.MOUSE_Y);
//        System.out.println("Over menu: " + isOverChatMenu);

        if(!isOverChatMenu) ChatContextMenuTools.closeMenu();

        if(isOverChatMenu) {
            if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                if(checkLeftClick()) return;
            }
            return;
        }

        if(button == InputConstants.MOUSE_BUTTON_RIGHT) {
            TemporaryData.MESSAGE_OPTIONS_INITIATION_X_POS = MouseData.MOUSE_PRESS_X;
            TemporaryData.MESSAGE_OPTIONS_INITIATION_Y_POS = MouseData.MOUSE_PRESS_Y;
            if(checkRightClick()) return;
        }
    }

    public static boolean checkLeftClick() { // true if click is consumed
        if(!TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE) return false;
        for(Map.Entry<ChatContextMenuButton, PosDefinedDoubleRect> button : TemporaryData.CHAT_MENU_BUTTON_RECTS.entrySet()) {
            if(ChatContextMenuTools.isMouseOverButton(button.getValue(), (int) MouseData.MOUSE_X, (int) MouseData.MOUSE_Y)) {
                ChatContextMenuTools.performButtonAction(button.getKey());
                return true;
            }
        }
        return false;
    }

    public static boolean checkRightClick() {
        if (!(Minecraft.getInstance().screen instanceof ChatScreen)) return false;
        ChatComponent chat = Minecraft.getInstance().gui.getChat();

        if (!(chat instanceof ChatComponentAccessor chatComponentAccessor)) return false;
        if (chatComponentAccessor.improvedChat$isChatHidden()) return false;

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
            return false;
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
                    java.util.List<GuiMessage.Line> trimmedMessages = chatComponentAccessor.improvedChat$getTrimmedMessages();
                    GuiMessage.Line line = trimmedMessages.get(lineNumber);

                    if ((Object) line instanceof IGuiMessageLink guiMessageLink &&
                            guiMessageLink.improvedChat$getMessage() != null) {

                        GuiMessage message = guiMessageLink.improvedChat$getMessage();

                        TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE = true;
                        TemporaryData.MESSAGE_OPTIONS_GUIMESSAGE = message;
                        TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM = lineNumber;

                        return true;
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

                    return true;
                }
            }
        }
        return false;
    }
}
