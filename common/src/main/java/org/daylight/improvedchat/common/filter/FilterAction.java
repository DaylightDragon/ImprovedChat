package org.daylight.improvedchat.common.filter;


import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

public enum FilterAction {
    HIDE("Hide", true),
    COLOR("Recolor", false),
    PLAY_SOUND("Play Sound", false),
    REPLACE("Replace", false),
    LOG("Log", false);

    private final String label;
    private final boolean blocksPropagation;

    FilterAction(String label, boolean blocks) {
        this.label = label;
        this.blocksPropagation = blocks;
    }

    public boolean isBlocking() {
        return blocksPropagation;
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