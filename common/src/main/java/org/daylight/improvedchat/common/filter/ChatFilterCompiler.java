package org.daylight.improvedchat.common.filter;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class ChatFilterCompiler {
    private static final int MAX_PATTERN_LENGTH = 2048;
    private static final int MAX_REGEX_LENGTH = 1024; // Для безопасности regex

    public static ChatFilterRule compileFromUi(
            String rawInput,
            boolean useRegex,
            MatchMode mode,
            Optional<String> key,
            List<FilterAction> actions,
            int priority,
            boolean ignoreCase) throws IllegalArgumentException {

        if (rawInput == null || rawInput.isBlank()) {
            throw new IllegalArgumentException("Filter pattern cannot be empty");
        }

        if (rawInput.length() > MAX_PATTERN_LENGTH) {
            throw new IllegalArgumentException("Pattern too long (max " + MAX_PATTERN_LENGTH + " chars)");
        }

        Pattern pattern;
        String originalText;

        if (useRegex) {
            // Режим Regex с безопасной проверкой
            if (rawInput.length() > MAX_REGEX_LENGTH) {
                throw new IllegalArgumentException("Regex too complex (max " + MAX_REGEX_LENGTH + " chars)");
            }

            // Проверяем на потенциально опасные паттерны
            if (isDangerousRegex(rawInput)) {
                throw new IllegalArgumentException("Regex contains potentially dangerous patterns");
            }

            try {
                int flags = Pattern.UNICODE_CASE | Pattern.DOTALL;
                if (ignoreCase) {
                    flags |= Pattern.CASE_INSENSITIVE;
                }
                pattern = Pattern.compile(rawInput, flags);
                originalText = rawInput;
            } catch (PatternSyntaxException e) {
                throw new IllegalArgumentException("Invalid regex syntax: " + e.getMessage(), e);
            }
        } else {
            // Режим шаблона с экранированием
            String escaped = Pattern.quote(rawInput);
            originalText = rawInput;

            String regexBody = switch (mode) {
                case CONTAINS -> ".*" + escaped + ".*";
                case STARTS_WITH -> "^.*?" + escaped + ".*";
                case ENDS_WITH -> ".*" + escaped + "$";
                case EQUALS -> "^" + escaped + "$";
            };

            int flags = Pattern.UNICODE_CASE | Pattern.DOTALL;
            if (ignoreCase) {
                flags |= Pattern.CASE_INSENSITIVE;
            }

            try {
                pattern = Pattern.compile(regexBody, flags);
            } catch (PatternSyntaxException e) {
                throw new IllegalArgumentException("Failed to compile pattern: " + e.getMessage(), e);
            }
        }

        return new ChatFilterRule(
                originalText,
                pattern,
                useRegex,
                key,
                actions,
                priority,
                ignoreCase,
                mode,
                true,
                shouldCheckOnlyOnReceiving(actions)
        );
    }

    public static boolean shouldCheckOnlyOnReceiving(List<FilterAction> actions) {
        for (FilterAction action : actions) {
            if(action == FilterAction.SEND_MESSAGE) return true;
        }
        return false;
    }

    public static ChatFilterRule createEnabledOrDisabled(ChatFilterRule oldRule, boolean enabled) {
        return new ChatFilterRule(
                oldRule.originalText(),
                oldRule.messagePattern(),
                oldRule.isRegex(),
                oldRule.contentsKey(),
                oldRule.actions(),
                oldRule.priority(),
                oldRule.ignoreCase(),
                oldRule.mode(),
                enabled,
                oldRule.onlyCheckedOnReceiving()
        );
    }

    private static boolean isDangerousRegex(String regex) {
        // Проверка на потенциально опасные паттерны (ReDoS)
        // Это упрощенная проверка, в реальном коде можно использовать более сложные алгоритмы
        String dangerousPatterns = "(?i)(?:(?:a+)+|(?:a*)*|(?:a?)?|(?:a+)*|(?:a*)+|(?:a?)+|(?:a+)?|(?:a*)?)";
        return regex.matches(".*" + dangerousPatterns + ".*");
    }
}
