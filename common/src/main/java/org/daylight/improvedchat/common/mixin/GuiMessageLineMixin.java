package org.daylight.improvedchat.common.mixin;

import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import org.daylight.improvedchat.common.data.TemporaryData;
import org.daylight.improvedchat.common.mixininterface.IGuiMessageLink;
import org.daylight.improvedchat.common.util.TemporaryFlags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiMessage.Line.class)
public class GuiMessageLineMixin implements IGuiMessageLink {
    @Unique
    private GuiMessage improvedChat$parentMessage;

    // Chat Peek Feature, faking message age
    @Inject(
            method = "addedTime",
            at = @At("HEAD"),
            cancellable = true
    )
    public void improvedChat$addedTime(CallbackInfoReturnable<Integer> cir) {
        if(!TemporaryData.CHAT_PEEK_ACTIVE) return;
        if(TemporaryFlags.DETERMINING_MESSAGE_LINE_AGE_ON_RENDER.isSet() && TemporaryFlags.DETERMINING_MESSAGE_LINE_AGE_ON_RENDER.get()) { // From ChatComponent
            cir.cancel();
            cir.setReturnValue(Minecraft.getInstance().gui.getGuiTicks());
        }
    }

    @Override
    public GuiMessage improvedChat$getMessage() {
        return improvedChat$parentMessage;
    }

    @Override
    public void improvedChat$setMessage(GuiMessage message) {
        this.improvedChat$parentMessage = message;
    }
}
