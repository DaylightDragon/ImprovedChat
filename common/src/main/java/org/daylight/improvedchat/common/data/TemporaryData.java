package org.daylight.improvedchat.common.data;

import net.minecraft.client.GuiMessage;
import org.daylight.improvedchat.common.dto.ChatContextMenuButton;
import org.daylight.improvedchat.common.dto.PosDefinedDoubleRect;
import org.daylight.improvedchat.common.dto.SizeDefinedIntRect;

import java.util.HashMap;
import java.util.Map;

public class TemporaryData {
    public static boolean SHOULD_OPEN_CONFIG = false;
    public static boolean SHOULD_OPEN_RULE_CREATION_FROM_CHAT = false;
    public static boolean SHOULD_OPEN_RULE_LIST_SCREEN = false;

    public static boolean CHAT_PEEK_ACTIVE = false;
    public static boolean MESSAGE_OPTIONS_MENU_ACTIVE = false;

    public static GuiMessage MESSAGE_OPTIONS_GUIMESSAGE = null;
    public static int MESSAGE_OPTIONS_MENU_LINE_NUM = -1;
    public static double MESSAGE_OPTIONS_INITIATION_X_POS = -1;
    public static double MESSAGE_OPTIONS_INITIATION_Y_POS = -1;
    public static SizeDefinedIntRect CHAT_MENU_RECT = null;
    public static Map<ChatContextMenuButton, PosDefinedDoubleRect> CHAT_MENU_BUTTON_RECTS = new HashMap<>();

}
