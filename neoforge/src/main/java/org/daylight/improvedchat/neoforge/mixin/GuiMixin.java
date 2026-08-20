package org.daylight.improvedchat.neoforge.mixin;

import net.minecraft.client.gui.Gui;
import org.daylight.improvedchat.neoforge.util.TemporaryFlags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Inject(
            method = "onDisconnected",
            at = @At("HEAD")
    )
    private static void improvedChat$preRender(CallbackInfo ci) {
        TemporaryFlags.DURING_DISCONNECT.set(true); // For ChatComponent
    }

    @Inject(
            method = "onDisconnected",
            at = @At("TAIL")
    )
    private static void improvedChat$postRender(CallbackInfo ci) {
        TemporaryFlags.DURING_DISCONNECT.clear();
    }
}
