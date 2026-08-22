package org.daylight.improvedchat.common.data;

import net.minecraft.client.GuiMessage;
import org.daylight.improvedchat.common.dto.SizeDefinedRect;

public class TemporaryData {
    public static boolean SHOULD_OPEN_CONFIG = false;

    public static boolean CHAT_PEEK_ACTIVE = false;
    public static boolean MESSAGE_OPTIONS_MENU_ACTIVE = false;

    public static GuiMessage MESSAGE_OPTIONS_GUIMESSAGE = null;
    public static int MESSAGE_OPTIONS_MENU_LINE_NUM = -1;
    public static double MESSAGE_OPTIONS_INITIATION_X_POS = -1;
}
