package org.daylight.improvedchat.common.filter;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public enum MatchMode {
    CONTAINS("Содержит"),
    STARTS_WITH("Начинается с"),
    ENDS_WITH("Заканчивается на"),
    EQUALS("Полное совпадение");

    private final Component displayName;

    MatchMode(String name) {
        this.displayName = Component.literal(name);
    }

    public Component getDisplayName() {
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
