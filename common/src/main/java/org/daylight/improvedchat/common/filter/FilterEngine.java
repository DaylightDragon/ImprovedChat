package org.daylight.improvedchat.common.filter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.util.GsonHelper;
import org.daylight.improvedchat.common.data.TemporaryData;
import org.daylight.improvedchat.common.util.TemporaryFlags;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class FilterEngine {
    private static final Logger LOGGER = LogUtils.getLogger();

    // Правила, привязанные к ключу перевода
    private static final Map<String, List<ChatFilterRule>> indexedRules = new ConcurrentHashMap<>();

    // Глобальные правила
    private static final List<ChatFilterRule> globalRules = new CopyOnWriteArrayList<>();

    public static List<ChatFilterRule> globalRules() {
        return globalRules;
    }

    public static Map<String, List<ChatFilterRule>> indexedRules() {
        return indexedRules;
    }

    // Кэш для быстрого поиска по тексту (опционально, для частых сообщений)
    private static final Map<String, FilterResult> resultCache = new ConcurrentHashMap<>();
    private static final int CACHE_MAX_SIZE = 1000;
    private static final long CACHE_TTL_MS = 5000; // 5 секунд

    public static void addRule(ChatFilterRule rule) {
        if (rule.contentsKey().isPresent()) {
            indexedRules.computeIfAbsent(rule.contentsKey().get(), k -> new CopyOnWriteArrayList<>())
                    .add(rule);
//            System.out.println(indexedRules.size());
        } else {
            globalRules.add(rule);
        }
        saveFilters();
        clearCache(); // Очищаем кэш при изменении правил
//        LOGGER.info("Added filter rule: {}", rule);
    }

    public static void removeRule(ChatFilterRule rule) {
        if (rule.contentsKey().isPresent()) {
            List<ChatFilterRule> list = indexedRules.get(rule.contentsKey().get());
            if (list != null) {
                list.remove(rule);
                if (list.isEmpty()) {
//                    System.out.println("Removing a rule key");
                    indexedRules.remove(rule.contentsKey().get());
                }
            }
        } else {
            globalRules.remove(rule);
        }
        saveFilters();
        clearCache();
    }

    public static void clearRules() {
        indexedRules.clear();
        globalRules.clear();
        clearCache();
    }

    /** Основная точка входа фильтрации с кэшированием */
    public static FilterResult process(String textContent, Optional<String> contentKey) {
        if (textContent == null || textContent.isEmpty()) {
            return FilterResult.NO_MATCH;
        }

//        System.out.println("place 1");

        // Кэш-ключ для быстрого доступа
        String cacheKey = contentKey.orElse("") + "|" + textContent;
        FilterResult cached = resultCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // Оптимизация: сначала проверяем специфичные правила, затем глобальные
        FilterResult result = processRules(textContent, contentKey);

        // Кэшируем результат (только для часто повторяющихся сообщений)
        if (resultCache.size() >= CACHE_MAX_SIZE) {
            resultCache.remove(resultCache.keySet().iterator().next());
        }
        resultCache.put(cacheKey, result);

        return result;
    }

    private static FilterResult processRules(String textContent, Optional<String> contentKey) {
        // 1. Проверяем правила, привязанные к ключу
        if(contentKey.isPresent()) {
            List<ChatFilterRule> specificRules = indexedRules.get(contentKey.get());
//            System.out.println("place 2, rules: " + specificRules);
//            System.out.println(indexedRules.size());
            if (specificRules != null && !specificRules.isEmpty()) {
                FilterResult result = testRules(specificRules, textContent);
//                System.out.println("place 3");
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
            if(rule.onlyCheckedOnReceiving() && !TemporaryFlags.ADDING_COMPLETELY_NEW_MESSAGE.get()) return FilterResult.NO_MATCH;
            if(!rule.isRegex()) {
                String ruleText = rule.originalText();
                String localText = text;

                if(rule.ignoreCase()) {
                    ruleText = ruleText.toLowerCase(Locale.ROOT); // TODO figure locales out
                    localText = localText.toLowerCase(Locale.ROOT);
                }

                if(rule.mode() == MatchMode.EQUALS && localText.equals(ruleText)) {
                    return new FilterResult(true, rule.shouldStopPropagation(), rule.actions());
                } else if(rule.mode() == MatchMode.STARTS_WITH && localText.startsWith(ruleText)) {
                    return new FilterResult(true, rule.shouldStopPropagation(), rule.actions());
                } else if(rule.mode() == MatchMode.ENDS_WITH && localText.endsWith(ruleText)) {
                    return new FilterResult(true, rule.shouldStopPropagation(), rule.actions());
                } else if(rule.mode() == MatchMode.CONTAINS && localText.contains(ruleText)) {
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

    private static final Path CONFIG_PATH = Paths.get("config", "improvedchat-filters.json"); // TODO make sure it's correct on all systems
    private static final Gson GSON_PRETTY = new GsonBuilder().setPrettyPrinting().create();

    public static void saveFilters() {
        try {
            // 1. Собираем данные во временный контейнер
            FilterRuleContainer container = new FilterRuleContainer(
                    new ArrayList<>(globalRules),
                    indexedRules.entrySet().stream()
                            .collect(Collectors.toMap(Map.Entry::getKey, e -> new ArrayList<>(e.getValue())))
            );

            // 2. Кодируем в JsonElement через DFU
            DataResult<JsonElement> result = FilterRuleContainer.CONTAINER_CODEC.encodeStart(JsonOps.INSTANCE, container);

            if (result.error().isPresent()) {
                LOGGER.error("Failed to encode filter rules: {}", result.error().get().message());
                return;
            }

            Files.createDirectories(CONFIG_PATH.getParent());

            // 3. Превращаем JsonElement в строку через Gson (как в вашем примере)
            String jsonString = GSON_PRETTY.toJson(result.result().get());
            Files.writeString(CONFIG_PATH, jsonString, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        } catch (IOException e) {
            LOGGER.error("Could not save chat filters to disk", e);
        }
    }

    public static void loadFilters() {
        try {
            if (!Files.exists(CONFIG_PATH)) {
                // Если файла нет — генерируем его из дефолтных значений
                clearRules();
                saveFilters();
                return;
            }

            String data = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);

            // Парсим сырую строку в JsonObject (аналог WebServerUtils.GSON.fromJson)
            JsonObject object = GsonHelper.parse(data);

            // Декодируем JSON обратно в наш DTO
            DataResult<FilterRuleContainer> result = FilterRuleContainer.CONTAINER_CODEC.parse(JsonOps.INSTANCE, object);

            if (result.error().isPresent()) {
                LOGGER.error("Failed to parse filter rules file: {}", result.error().get().message());
                LOGGER.info("Regenerating config with default values...");
                clearRules();
                saveFilters();
                return;
            }

            // Очищаем старое состояние перед загрузкой нового
            clearRules();

            FilterRuleContainer loaded = result.result().get();
            loaded.globalRules().forEach(globalRules::add);
            loaded.indexedRules().forEach((key, list) -> indexedRules.put(key, new CopyOnWriteArrayList<>(list)));

        } catch (IOException | IllegalArgumentException e) {
            LOGGER.error("Could not load chat filters from disk", e);
        }
    }
}
