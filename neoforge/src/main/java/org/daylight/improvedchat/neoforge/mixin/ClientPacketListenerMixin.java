package org.daylight.improvedchat.neoforge.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import org.daylight.improvedchat.neoforge.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @ModifyArg(method = "sendChat", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundChatPacket;<init>(Ljava/lang/String;Ljava/time/Instant;JLnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/network/chat/LastSeenMessages$Update;)V"), index = 0)
    private String improvedChat$modifyChatMessage(String originalMessage) {
        if(Config.isPrefixFeatureEnabled()) return Config.getPrefixText() + originalMessage;
        else return originalMessage;
    }

    @Shadow
    public abstract void sendCommand(String string);

    @Inject(
            method = "sendChat",
            at = @At("HEAD"),
            cancellable = true
    )
    private void improvedChat$sendChat(String string, CallbackInfo ci) {
        if(Config.isPrefixFeatureEnabled() && !Config.getPrefixText().isEmpty()) {
            if(Config.getPrefixText().charAt(0) == '/') {
                ci.cancel();
                sendCommand(Config.getPrefixText().substring(1) + string);
            }
        }
    }
}
