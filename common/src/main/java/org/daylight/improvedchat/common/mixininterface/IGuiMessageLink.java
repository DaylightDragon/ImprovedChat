package org.daylight.improvedchat.common.mixininterface;

import net.minecraft.client.GuiMessage;

public interface IGuiMessageLink {
    GuiMessage improvedChat$getMessage();
    void improvedChat$setMessage(GuiMessage message);
}
