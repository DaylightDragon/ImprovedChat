package org.daylight.improvedchat.common.ui.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.common.filter.MatchMode;
import org.daylight.improvedchat.common.mixin.ScreenAccessor;
import org.daylight.improvedchat.common.ui.screen.EditChatFilterRuleScreen;
import org.daylight.improvedchat.common.ui.screen.RuleList;

import java.util.List;
import java.util.Optional;

public class MatchModeEntry extends RuleList.RuleEntry {
    private final CycleButton<MatchMode> button;

    public MatchModeEntry(EditChatFilterRuleScreen screen) {
        super(screen, null);
        this.button = new CycleButton<MatchMode>(
                MatchMode::getDisplayName,
                List.of(MatchMode.values()),
                Optional.of(MatchMode.CONTAINS),
                screen.getMatchMode(),
                null,
                screen::setMatchMode
        ).create(0, 0, 150, 20, Component.literal("Match Mode"));
    }

    @Override
    public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
        guiGraphics.drawString(
                ((ScreenAccessor) screen).improvedChat$getFont(),
                Component.translatable("improvedchat.gui.editchatrulescreen.label.matchmode"),
                left,
                top + 5,
                0xAAAAAA
        );
        this.button.setX(left + 120);
        this.button.setY(top + 2);
        this.button.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return List.of(button);
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return List.of(button);
    }
}

