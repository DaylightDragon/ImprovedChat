package org.daylight.improvedchat.common.filter;

import com.mojang.logging.LogUtils;
import net.minecraft.client.GuiMessage;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.slf4j.Logger;

import java.util.Optional;

public class MessageFilter {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static MessageFilter INSTANCE;

    public static MessageFilter getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new MessageFilter();
        }
        return INSTANCE;
    }

    private final FilterEngine filterEngine = new FilterEngine();

    public FilterResult processMessage(GuiMessage message) {
        if (message == null || message.content() == null) {
            return FilterResult.NO_MATCH;
        }

        String cleanText = message.content().getString();
        if (cleanText.isEmpty()) {
            return FilterResult.NO_MATCH;
        }

        Optional<String> keyOpt = extractContentKey(message);

        // Проверяем через движок фильтрации
        return filterEngine.process(cleanText, keyOpt);
    }

    private static Optional<String> extractContentKey(GuiMessage message) {
        try {
            var contents = message.content().getContents();
            if (contents instanceof TranslatableContents translatable) {
                return Optional.of(translatable.getKey());
            }
        } catch (Exception e) {
            LOGGER.debug("Failed to extract content key: {}", e.getMessage());
        }
        return Optional.empty();
    }

    public void addRule(ChatFilterRule rule) {
        filterEngine.addRule(rule);
    }

    public void removeRule(ChatFilterRule rule) {
//        filterEngine.removeRule(rule);
    }

    public void clearRules() {
//        filterEngine.clearRules();
    }
}
