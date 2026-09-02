package org.daylight.improvedchat.common.ui.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.common.mixin.ScreenAccessor;
import org.daylight.improvedchat.common.ui.screen.EditChatFilterRuleScreen;
import org.daylight.improvedchat.common.ui.screen.RuleList;

import java.util.List;

public class KeyEntry extends RuleList.RuleEntry {
    private final EditBox input;

    public KeyEntry(EditChatFilterRuleScreen screen) {
        super(screen, null);
        this.input = new EditBox(((ScreenAccessor) screen).improvedChat$getFont(), 0, 0, 150, 20, Component.literal("Key"));
        this.input.setValue(screen.getKeyText());
        this.input.setMaxLength(128);
        this.input.setResponder(screen::setKeyText);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
        guiGraphics.drawString(
                ((ScreenAccessor) screen).improvedChat$getFont(),
                Component.translatable("improvedchat.gui.editchatrulescreen.label.key"),
                left,
                top + 5,
                0xAAAAAA
        );
        this.input.setX(left + 120);
        this.input.setY(top + 2);
        this.input.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return List.of(input);
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return List.of(input);
    }
}
