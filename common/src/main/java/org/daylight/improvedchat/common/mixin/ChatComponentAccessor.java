package org.daylight.improvedchat.common.mixin;

import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(ChatComponent.class)
public interface ChatComponentAccessor {
    @Invoker("getMessageLineIndexAt")
    int improvedChat$getMessageLineIndexAt(double p_249099_, double p_250008_);

    @Invoker("screenToChatX")
    double improvedChat$screenToChatX(double x);

    @Invoker("screenToChatY")
    double improvedChat$screenToChatY(double y);

    @Accessor("trimmedMessages")
    List<GuiMessage.Line> improvedChat$getTrimmedMessages();

    @Invoker("isChatHidden")
    boolean improvedChat$isChatHidden();

    @Invoker("getWidth")
    int improvedChat$getWidth();

    @Invoker("getHeight")
    int improvedChat$getHeight();

    @Invoker("getWidth")
    int improvedChat$getWidth(double width);

    @Invoker("getHeight")
    int improvedChat$getHeight(double height);

    @Invoker("getScale")
    double improvedChat$getScale();

    @Invoker("getLineHeight")
    int improvedChat$getLineHeight();

    @Accessor("chatScrollbarPos")
    int improvedChat$getChatScrollbarPos();

    @Invoker("getLinesPerPage")
    int improvedChat$getLinesPerPage();

    @Invoker("isChatFocused")
    boolean improvedChat$isChatFocused();
}
