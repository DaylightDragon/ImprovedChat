package org.daylight.improvedchat.neoforge.filter;

import com.mojang.logging.LogUtils;
import net.minecraft.client.GuiMessage;
import org.slf4j.Logger;

public class MessageFilter {
    private static final Logger log = LogUtils.getLogger();

    public static boolean shouldHideMessage(GuiMessage message) {
//        log.info("Tag: {}", message.tag());
//        log.info("Message: {}", message.content().getString());
//        log.info("Contents class: {}", message.content().getContents().getClass().getName());
//        if(message.content().getContents() instanceof TranslatableContents translatableContents) {
//            log.info("Key: {}", translatableContents.getKey());
//            log.info("Args: {}", translatableContents.getArgs());
//        }
//        message.content().getSiblings().forEach(sibling -> {
//            log.info("Sibling: {}", sibling);
//            log.info("Sibling class: {}", sibling.getClass().getName());
//            log.info("Siblings of siblings size: {}", sibling.getSiblings().size());
//        });
        System.out.println("Null: " + (message.content() == null));
        if(message.content() == null) return false;
        return message.content().getString().contains("abc");
    }
}
