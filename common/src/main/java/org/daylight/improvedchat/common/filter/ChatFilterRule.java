package org.daylight.improvedchat.common.filter;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

public record ChatFilterRule(
        String originalText,
        Pattern messagePattern,
        boolean isRegex,
        Optional<String> contentsKey,
        List<FilterAction> actions,
        int priority,
        boolean ignoreCase,
        MatchMode mode,
        boolean isEnabled,
        boolean onlyCheckedOnReceiving
) implements Comparable<ChatFilterRule> {
    public static final Codec<ChatFilterRule> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("original_text").forGetter(ChatFilterRule::originalText),
            Codec.STRING.fieldOf("message_pattern").xmap(
                    str -> (str.isEmpty()) ? null : Pattern.compile(str),
                    pattern -> (pattern == null) ? "" : pattern.pattern()
            ).forGetter(rule -> rule.messagePattern != null ? rule.messagePattern : Pattern.compile("")),
            Codec.BOOL.fieldOf("is_regex").forGetter(ChatFilterRule::isRegex),
            Codec.STRING.optionalFieldOf("contents_key").forGetter(ChatFilterRule::contentsKey),
            FilterAction.CODEC.listOf().fieldOf("actions").forGetter(ChatFilterRule::actions),
            Codec.INT.fieldOf("priority").forGetter(ChatFilterRule::priority),
            Codec.BOOL.fieldOf("ignore_case").forGetter(ChatFilterRule::ignoreCase),
            MatchMode.CODEC.fieldOf("mode").forGetter(ChatFilterRule::mode),
            Codec.BOOL.fieldOf("is_enabled").forGetter(ChatFilterRule::isEnabled),
            Codec.BOOL.fieldOf("only_checked_on_receiving").forGetter(ChatFilterRule::onlyCheckedOnReceiving)
            ).apply(instance, ChatFilterRule::new));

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
