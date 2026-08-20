package org.daylight.improvedchat.neoforge.util;

import net.minecraft.client.GuiMessage;

public class TemporaryFlags {
    public static final ThreadFlag<Boolean> DETERMINING_MESSAGE_LINE_AGE_ON_RENDER = new ThreadFlag<>();
    public static final ThreadFlag<Boolean> DURING_DISCONNECT = new ThreadFlag<>();
    public static final ThreadFlag<GuiMessage> ADDING_MESSAGE_TO_QUEUE = new ThreadFlag<>();
}
