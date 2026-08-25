package org.daylight.improvedchat.common.filter;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Map;

public record FilterRuleContainer(
        List<ChatFilterRule> globalRules,
        Map<String, List<ChatFilterRule>> indexedRules
) {
    public static final Codec<FilterRuleContainer> CONTAINER_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ChatFilterRule.CODEC.listOf().fieldOf("global_rules").forGetter(FilterRuleContainer::globalRules),

            Codec.unboundedMap(Codec.STRING, ChatFilterRule.CODEC.listOf())
                    .fieldOf("indexed_rules")
                    .forGetter(FilterRuleContainer::indexedRules)
    ).apply(instance, FilterRuleContainer::new));
}
