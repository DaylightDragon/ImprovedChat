package org.daylight.improvedchat.common.filter;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public enum MatchMode {
    CONTAINS("contains"),
    STARTS_WITH("startswith"),
    ENDS_WITH("endswith"),
    EQUALS("equals");

    private final MutableComponent displayName;

    MatchMode(String name) {
        this.displayName = Component.translatable("improvedchat.general.matchmode." + name);
    }

    public MutableComponent getDisplayName() {
        return displayName;
    }

    private static final Map<String, MatchMode> NAME_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(mode -> mode.name().toLowerCase(Locale.ROOT), mode -> mode));

    public static final Codec<MatchMode> CODEC = Codec.STRING.comapFlatMap(
            name -> {
                MatchMode mode = NAME_MAP.get(name.toLowerCase(Locale.ROOT));
                if (mode == null) {
                    return DataResult.error(() -> "Invalid MatchMode: '" + name + "'");
                }
                return DataResult.success(mode);
            },
            mode -> mode.name().toLowerCase(Locale.ROOT)
    );
}
