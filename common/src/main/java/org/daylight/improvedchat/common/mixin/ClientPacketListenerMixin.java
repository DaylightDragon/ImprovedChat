package org.daylight.improvedchat.common.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.common.config.category.PrefixesConfigCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    // Chat Prefixes Feature
    @ModifyArg(method = "sendChat", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundChatPacket;<init>(Ljava/lang/String;Ljava/time/Instant;JLnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/network/chat/LastSeenMessages$Update;)V"), index = 0)
    private String improvedChat$modifyChatMessage(String originalMessage) {
        if(PrefixesConfigCategory.PREFIX_FEATURE_ENABLED) return PrefixesConfigCategory.PREFIX_USER_SET_TEXT + originalMessage;
        else return originalMessage;
    }

    @Shadow
    public abstract void sendCommand(String string);

    // Chat Prefixes Feature
    @Inject(
            method = "sendChat",
            at = @At("HEAD"),
            cancellable = true
    )
    private void improvedChat$sendChat(String string, CallbackInfo ci) {
        if(PrefixesConfigCategory.PREFIX_FEATURE_ENABLED && !PrefixesConfigCategory.PREFIX_USER_SET_TEXT.isEmpty()) {
            if(PrefixesConfigCategory.PREFIX_USER_SET_TEXT.charAt(0) == '/') {
                ci.cancel();
                sendCommand(PrefixesConfigCategory.PREFIX_USER_SET_TEXT.substring(1) + string);
            }
        }
    }
}
