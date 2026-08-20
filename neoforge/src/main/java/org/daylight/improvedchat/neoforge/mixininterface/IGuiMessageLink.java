package org.daylight.improvedchat.neoforge.mixininterface;

import net.minecraft.client.GuiMessage;

public interface IGuiMessageLink {
    GuiMessage improvedChat$getMessage();
    void improvedChat$setMessage(GuiMessage message);
}
