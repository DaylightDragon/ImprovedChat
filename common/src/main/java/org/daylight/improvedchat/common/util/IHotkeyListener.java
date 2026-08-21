package org.daylight.improvedchat.common.util;

public interface IHotkeyListener {
    void tick();
    void onRawKeyInput(int action, int key);
    default void resetState() {}
}
