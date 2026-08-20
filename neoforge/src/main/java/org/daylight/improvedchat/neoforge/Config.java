package org.daylight.improvedchat.neoforge;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.daylight.improvedchat.common.ImprovedChatCommon;

@EventBusSubscriber(modid = ImprovedChatCommon.MODID)
public class  Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.BooleanValue PREFIX_FEATURE_ENABLED = BUILDER.comment("Whether to currently add a prefix to every sent message").define("prefix_enabled", false);
    private static final ModConfigSpec.BooleanValue NO_CHAT_CLEAR_FEATURE_ENABLED = BUILDER.comment("Whether to prevent chat from being cleared on disconnecting").define("no_chat_clear_enabled", false);
    private static final ModConfigSpec.BooleanValue CHAT_FILTER_FEATURE_ENABLED = BUILDER.comment("Whether the cat is currently filtered").define("filtered_chat_enabled", false);

    public static final ModConfigSpec.ConfigValue<String> PREFIX_TEXT = BUILDER.comment("The prefix to put before every message").define("prefix_text", "");

    static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean prefix_feature_enabled;
    private static boolean no_chat_clear_feature_enabled;
    private static boolean filtered_chat_enabled;
    private static String prefix_text;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        prefix_feature_enabled = PREFIX_FEATURE_ENABLED.get();
        no_chat_clear_feature_enabled = NO_CHAT_CLEAR_FEATURE_ENABLED.get();
        filtered_chat_enabled = CHAT_FILTER_FEATURE_ENABLED.get();
        prefix_text = PREFIX_TEXT.get();
    }

    public static boolean isPrefixFeatureEnabled() {
        return prefix_feature_enabled;
    }

    public static boolean isNoChatClearFeatureEnabled() {
        return no_chat_clear_feature_enabled;
    }

    public static String getPrefixText() {
        return prefix_text;
    }

    public static void setPrefixFeatureEnabled(boolean enabled) {
        PREFIX_FEATURE_ENABLED.set(enabled);
        prefix_feature_enabled = enabled;
        SPEC.save();
    }

    public static void setNoChatClearFeatureEnabled(boolean enabled) {
        NO_CHAT_CLEAR_FEATURE_ENABLED.set(enabled);
        no_chat_clear_feature_enabled = enabled;
        SPEC.save();
    }

    public static boolean isChatFilterEnabled() {
        return filtered_chat_enabled;
    }

    public static void setChatFilterEnabled(boolean enabled) {
        CHAT_FILTER_FEATURE_ENABLED.set(enabled);
        filtered_chat_enabled = enabled;
        SPEC.save();
    }

    public static void setPrefixFeatureText(String text) {
        PREFIX_TEXT.set(text);
        prefix_text = text;
        SPEC.save();
    }
}
