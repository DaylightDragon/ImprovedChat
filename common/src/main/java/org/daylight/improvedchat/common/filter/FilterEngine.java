package org.daylight.improvedchat.common.filter;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class FilterEngine {
    private static final Logger LOGGER = LogUtils.getLogger();

    // Правила, привязанные к ключу перевода
    private static final Map<String, List<ChatFilterRule>> indexedRules = new ConcurrentHashMap<>();

    // Глобальные правила
    private static final List<ChatFilterRule> globalRules = new CopyOnWriteArrayList<>();

    // Кэш для быстрого поиска по тексту (опционально, для частых сообщений)
    private static final Map<String, FilterResult> resultCache = new ConcurrentHashMap<>();
    private static final int CACHE_MAX_SIZE = 1000;
    private static final long CACHE_TTL_MS = 5000; // 5 секунд

    public static void addRule(ChatFilterRule rule) {
        if (rule.contentsKey().isPresent()) {
            indexedRules.computeIfAbsent(rule.contentsKey().get(), k -> new CopyOnWriteArrayList<>())
                    .add(rule);
            System.out.println(indexedRules.size());
        } else {
            globalRules.add(rule);
        }
        clearCache(); // Очищаем кэш при изменении правил
        LOGGER.info("Added filter rule: {}", rule);
    }

//    public void removeRule(ChatFilterRule rule) {
//        if (rule.contentsKey().isPresent()) {
//            List<ChatFilterRule> list = indexedRules.get(rule.contentsKey().get());
//            if (list != null) {
//                list.remove(rule);
//                if (list.isEmpty()) {
//                    System.out.println("Removing a rule key");
//                    indexedRules.remove(rule.contentsKey().get());
//                }
//            }
//        } else {
//            globalRules.remove(rule);
//        }
//        clearCache();
//    }

//    public void clearRules() {
//        indexedRules.clear();
//        globalRules.clear();
//        clearCache();
//    }

    /** Основная точка входа фильтрации с кэшированием */
    public static FilterResult process(String textContent, Optional<String> contentKey) {
        if (textContent == null || textContent.isEmpty()) {
            return FilterResult.NO_MATCH;
        }

        System.out.println("place 1");

        // Кэш-ключ для быстрого доступа
        String cacheKey = contentKey.orElse("") + "|" + textContent;
        FilterResult cached = resultCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // Оптимизация: сначала проверяем специфичные правила, затем глобальные
        FilterResult result = processRules(textContent, contentKey);

        // Кэшируем результат (только для часто повторяющихся сообщений)
        if (resultCache.size() < CACHE_MAX_SIZE) {
            resultCache.put(cacheKey, result);
        }

        return result;
    }

    private static FilterResult processRules(String textContent, Optional<String> contentKey) {
        // 1. Проверяем правила, привязанные к ключу
        if(contentKey.isPresent()) {
            List<ChatFilterRule> specificRules = indexedRules.get(contentKey.get());
            System.out.println("place 2, rules: " + specificRules);
            System.out.println(indexedRules.size());
            if (specificRules != null && !specificRules.isEmpty()) {
                FilterResult result = testRules(specificRules, textContent);
                System.out.println("place 3");
                if (result.matched() && result.stopPropagation()) {
                    return result;
                }
            }
        }

        // 2. Проверяем глобальные правила
        return testRules(globalRules, textContent);
    }

    private static FilterResult testRules(List<ChatFilterRule> rules, String text) {
        // Сортируем по приоритету один раз при добавлении, а не при каждой проверке
        for (ChatFilterRule rule : rules) {
            if(!rule.isRegex()) {
                String ruleText = rule.originalText();
                System.out.println("No Regex, text: " + ruleText + ", mode: " + rule.mode().toString());
                if(rule.mode() == MatchMode.EQUALS && text.equals(ruleText)) {
                    return new FilterResult(true, rule.shouldStopPropagation(), rule.actions());
                } else if(rule.mode() == MatchMode.STARTS_WITH && text.startsWith(ruleText)) {
                    return new FilterResult(true, rule.shouldStopPropagation(), rule.actions());
                } else if(rule.mode() == MatchMode.ENDS_WITH && text.endsWith(ruleText)) {
                    return new FilterResult(true, rule.shouldStopPropagation(), rule.actions());
                } else if(rule.mode() == MatchMode.CONTAINS && text.contains(ruleText)) {
                    return new FilterResult(true, rule.shouldStopPropagation(), rule.actions());
                }
            }

            if (rule.matches(text)) {
                return new FilterResult(true, rule.shouldStopPropagation(), rule.actions());
            }
        }
        return FilterResult.NO_MATCH;
    }

    private static void clearCache() {
        resultCache.clear();
    }

    // Метод для очистки устаревшего кэша (можно вызывать периодически)
    public static void cleanupCache() {
        // В реальном коде можно добавить очистку по времени
        if (resultCache.size() > CACHE_MAX_SIZE) {
            resultCache.clear();
        }
    }

    public static int getRulesCount() {
        return globalRules.size() + indexedRules.values().stream().mapToInt(List::size).sum();
    }
}
