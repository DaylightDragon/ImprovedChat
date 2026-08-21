package org.daylight.improvedchat.common.util.stash;

import org.daylight.improvedchat.common.data.TemporaryData;

public class MessageContextMenuTools {
    public static void clearMenuData() {
        TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE = false;
        TemporaryData.MESSAGE_OPTIONS_GUIMESSAGE = null;
        TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM = -1;
        TemporaryData.MESSAGE_OPTIONS_INITIATION_X_POS = -1;
    }
}
