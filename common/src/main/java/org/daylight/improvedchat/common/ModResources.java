package org.daylight.improvedchat.common;

import net.minecraft.resources.ResourceLocation;
import org.daylight.improvedchat.common.dto.ChatContextMenuButton;

public class ModResources {
    public static final ResourceLocation COPY_ICON = ResourceLocation.fromNamespaceAndPath(ImprovedChatCommon.MODID, "textures/gui/copy.png");
    public static final ResourceLocation FILTER_ADD_ICON = ResourceLocation.fromNamespaceAndPath(ImprovedChatCommon.MODID, "textures/gui/filter_add.png");
    public static final ResourceLocation MESSAGE_OUTLINE_BEAM_SPRITE = ResourceLocation.fromNamespaceAndPath(ImprovedChatCommon.MODID, "message_outline_beam");
    public static final ResourceLocation MESSAGE_OUTLINE_BEAM_PIXEL_SPRITE = ResourceLocation.fromNamespaceAndPath(ImprovedChatCommon.MODID, "message_outline_beam_pixel");

    public static ResourceLocation iconByButtonType(ChatContextMenuButton buttonType) {
        return switch (buttonType) {
            case COPY -> COPY_ICON;
            case ADD_FILTER -> FILTER_ADD_ICON;
        };
    }
}
