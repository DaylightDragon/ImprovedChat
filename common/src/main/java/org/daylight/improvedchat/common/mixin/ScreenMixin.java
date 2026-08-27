package org.daylight.improvedchat.common.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.daylight.improvedchat.common.data.MouseData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenMixin {
    // Platform-independent mouse position update before most of the ui is drawn
    @Inject(
            method = "render",
            at = @At("HEAD")
    )
    private void improvedChat$render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        MouseData.MOUSE_X = mouseX;
        MouseData.MOUSE_Y = mouseY;
    }
}
