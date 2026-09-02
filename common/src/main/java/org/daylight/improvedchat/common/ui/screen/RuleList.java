package org.daylight.improvedchat.common.ui.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class RuleList extends ContainerObjectSelectionList<RuleList.RuleEntry> {
    private static final int ITEM_HEIGHT = 24;
    private final EditChatFilterRuleScreen screen;

    public RuleList(EditChatFilterRuleScreen screen) {
        super(Minecraft.getInstance(), screen.width, screen.height - 70, 30, ITEM_HEIGHT);
        this.screen = screen;

        // Добавляем категории и элементы
        this.addEntry(new CategoryEntry(screen, Component.literal("Основные настройки")));
        this.addEntry(new PatternEntry(screen));
        this.addEntry(new RegexEntry(screen));
        this.addEntry(new KeyEntry(screen));
        this.addEntry(new MatchModeEntry(screen));
        this.addEntry(new IgnoreCaseEntry(screen));

        // Секция действий
        this.addEntry(new CategoryEntry(screen, Component.literal("Действия")));
        this.addEntry(new ActionsAccordionEntry(screen, this));
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);

        RuleEntry hovered = this.getHovered();
        if (hovered != null && hovered.tooltip() != null) {
            screen.setTooltipForNextRenderPass(hovered.tooltip());
        }
    }

    public EditChatFilterRuleScreen getScreen() {
        return screen;
    }

    // Абстрактный элемент списка
    public abstract static class RuleEntry extends ContainerObjectSelectionList.Entry<RuleEntry> {
        protected final EditChatFilterRuleScreen screen;
        protected final List<FormattedCharSequence> tooltip;

        public RuleEntry(EditChatFilterRuleScreen screen, List<FormattedCharSequence> tooltip) {
            this.screen = screen;
            this.tooltip = tooltip;
        }

        public List<FormattedCharSequence> tooltip() {
            return tooltip;
        }
    }
}
