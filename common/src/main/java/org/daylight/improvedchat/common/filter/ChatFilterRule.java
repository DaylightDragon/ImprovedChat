package org.daylight.improvedchat.common.filter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

public record ChatFilterRule(
        String originalText, // regex
        Pattern messagePattern, // no regex
        boolean isRegex,
        Optional<String> contentsKey,
        List<FilterAction> actions,
        int priority,
        boolean ignoreCase,
        MatchMode mode
) implements Comparable<ChatFilterRule> {
    // Используем WeakHashMap для кэширования без хранения в record
    private static final Map<ChatFilterRule, Boolean> stopPropagationCache =
            new WeakHashMap<>();

    public boolean shouldStopPropagation() {
        return stopPropagationCache.computeIfAbsent(this,
                rule -> rule.actions().stream().anyMatch(FilterAction::isBlocking)
        );
    }

    public boolean matches(String cleanText) {
        if (cleanText == null || cleanText.isEmpty()) return false;

        String patternStr = messagePattern.pattern();

        if (mode == MatchMode.STARTS_WITH && cleanText.length() < patternStr.length() - 4) {
            return false;
        }
        if (mode == MatchMode.ENDS_WITH && cleanText.length() < patternStr.length() - 4) {
            return false;
        }
        if (mode == MatchMode.CONTAINS && cleanText.length() < patternStr.length() - 4) {
            return false;
        }

        return messagePattern.matcher(cleanText).find();
    }

    private static String stripLiteralMarkers(String quoted) {
        if (quoted.startsWith("\\Q") && quoted.endsWith("\\E")) {
            return quoted.substring(2, quoted.length() - 2);
        }
        return quoted;
    }

    @Override
    public int compareTo(ChatFilterRule other) {
        // Сортировка по приоритету (выше приоритет = меньше число)
        return Integer.compare(this.priority, other.priority);
    }

    // Для очистки кэша при необходимости
    public static void clearCache() {
        stopPropagationCache.clear();
    }
}
