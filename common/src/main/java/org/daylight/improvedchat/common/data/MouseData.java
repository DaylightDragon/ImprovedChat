package org.daylight.improvedchat.common.data;

import net.minecraft.client.Minecraft;

public class MouseData {
    public static double MOUSE_X = 0;
    public static double MOUSE_Y = 0;

    public static double MOUSE_PRESS_X = 0;
    public static double MOUSE_PRESS_Y = 0;

    public static void updateOnMovement() {
        Minecraft client = Minecraft.getInstance();

        MouseData.MOUSE_X = client.mouseHandler.xpos() * client.getWindow().getGuiScaledWidth()
                / client.getWindow().getScreenWidth();

        MouseData.MOUSE_Y = client.mouseHandler.ypos() * client.getWindow().getGuiScaledHeight()
                / client.getWindow().getScreenHeight();
    }

    public static void updateOnClick() {
        updateOnMovement();

        MouseData.MOUSE_PRESS_X = MouseData.MOUSE_X;
        MouseData.MOUSE_PRESS_Y = MouseData.MOUSE_Y;
    }
}
