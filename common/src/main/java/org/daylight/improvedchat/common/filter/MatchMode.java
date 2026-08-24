package org.daylight.improvedchat.common.filter;

import net.minecraft.network.chat.Component;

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
}
