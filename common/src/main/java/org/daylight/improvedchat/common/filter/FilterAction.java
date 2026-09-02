package org.daylight.improvedchat.common.filter;


import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public enum FilterAction {
    HIDE("Hide", true),
//    COLOR("Recolor", false),
//    PLAY_SOUND("Play Sound", false),
//    REPLACE("Replace", false),
//    LOG("Log", false),
    SEND_MESSAGE("Send Message", false);

    private final String label;
    private final boolean blocksPropagation;

    FilterAction(String label, boolean blocks) {
        this.label = label;
        this.blocksPropagation = blocks;
        this.displayName = Component.literal(label); // Component.translatable("improvedchat.general.matchmode." + name);
    }

    public boolean isBlocking() {
        return blocksPropagation;
    }

    private final MutableComponent displayName;

    public MutableComponent getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return label;
    }

    public static final Codec<FilterAction> CODEC = Codec.STRING.comapFlatMap(
            name -> {
                try {
                    return DataResult.success(FilterAction.valueOf(name));
                } catch (IllegalArgumentException e) {
                    return DataResult.error(() -> "Invalid FilterAction: '" + name + "'");
                }
            }, Enum::name);
}