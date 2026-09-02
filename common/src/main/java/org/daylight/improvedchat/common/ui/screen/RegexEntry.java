package org.daylight.improvedchat.common.ui.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.common.mixin.ScreenAccessor;
import org.daylight.improvedchat.common.ui.screen.EditChatFilterRuleScreen;
import org.daylight.improvedchat.common.ui.screen.RuleList;

import java.util.List;

public class RegexEntry extends RuleList.RuleEntry {
    private final CycleButton<Boolean> checkbox;

    public RegexEntry(EditChatFilterRuleScreen screen) {
        super(screen, null);
        this.checkbox = CycleButton.onOffBuilder(screen.isRegex())
                .displayOnlyValue()
                .create(0, 0, 44, 20, Component.literal("Regex"), (button, value) -> {
                    screen.setRegex(value);
                    // Обновляем зависимые элементы
                    screen.refreshList();
                });
    }

    @Override
    public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
        guiGraphics.drawString(
                ((ScreenAccessor) screen).improvedChat$getFont(),
                Component.translatable("improvedchat.gui.editchatrulescreen.label.regex"),
                left,
                top + 5,
                0xAAAAAA
        );
        this.checkbox.setX(left + 120);
        this.checkbox.setY(top + 2);
        this.checkbox.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return List.of(checkbox);
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return List.of(checkbox);
    }
}
