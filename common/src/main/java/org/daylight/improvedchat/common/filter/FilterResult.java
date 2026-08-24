package org.daylight.improvedchat.common.filter;

import java.util.List;

public record FilterResult(boolean matched, boolean stopPropagation, List<FilterAction> actions) {
    public static final FilterResult NO_MATCH = new FilterResult(false, false, List.of());

    public boolean stopProcessing() {
        return matched && stopPropagation;
    }
}
