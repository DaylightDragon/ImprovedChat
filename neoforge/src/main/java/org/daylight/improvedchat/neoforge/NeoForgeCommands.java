package org.daylight.improvedchat.neoforge;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.teamresourceful.resourcefulconfig.api.client.ResourcefulConfigScreen;
import com.teamresourceful.resourcefulconfig.client.ConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.daylight.improvedchat.common.ImprovedChatCommon;
import org.daylight.improvedchat.common.config.ConfigRefresher;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.common.data.TemporaryData;

import java.util.function.Function;

public class NeoForgeCommands {
    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        return Commands.literal("improvedchat")
                .then(Commands.literal("filters")
                    .executes(context -> {
                        TemporaryData.SHOULD_OPEN_RULE_LIST_SCREEN = true;
                        return Command.SINGLE_SUCCESS;
                    })
                )
                .executes(context -> {
                    TemporaryData.SHOULD_OPEN_CONFIG = true;
                    return Command.SINGLE_SUCCESS;
                });
    }
}
