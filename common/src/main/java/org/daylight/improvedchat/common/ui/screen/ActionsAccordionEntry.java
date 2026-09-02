package org.daylight.improvedchat.common.ui.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.common.filter.FilterAction;

import java.util.ArrayList;
import java.util.List;

public class ActionsAccordionEntry extends RuleList.RuleEntry {
    private boolean expanded = false;
    private final List<ActionEntry> actionEntries;
    private Button toggleButton = null;
    private final Button addButton;
    private final RuleList ruleList;

    public ActionsAccordionEntry(EditChatFilterRuleScreen screen, RuleList ruleList) {
        super(screen, null);
        this.ruleList = ruleList;
        this.actionEntries = new ArrayList<>();

        // Загружаем существующие действия
        // (здесь нужно получить actions из screen)

        this.toggleButton = Button.builder(
                        Component.literal("Действия (" + actionEntries.size() + ") ▼"),
                        button -> {
                            expanded = !expanded;
                            if(toggleButton != null) toggleButton.setMessage(Component.literal("Действия (" + actionEntries.size() + ") " + (expanded ? "▲" : "▼")));
                            refreshList();
                        }
                )
                .bounds(0, 0, 200, 20)
                .build();

        this.addButton = Button.builder(
                        Component.literal("+"),
                        button -> {
                            actionEntries.add(new ActionEntry(screen, this));
                            refreshList();
                        }
                )
                .bounds(0, 0, 20, 20)
                .build();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
        toggleButton.setX(left);
        toggleButton.setY(top);
        toggleButton.setWidth(width - 25);

        addButton.setX(left + width - 20);
        addButton.setY(top);

        toggleButton.render(guiGraphics, mouseX, mouseY, partialTick);
        addButton.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public List<? extends GuiEventListener> children() {
        List<GuiEventListener> children = new ArrayList<>();
        children.add(toggleButton);
        children.add(addButton);
        if (expanded) {
            children.addAll(actionEntries);
        }
        return children;
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return children();
    }

    public void refreshList() {
        screen.refreshList();
    }

    public void addAction(FilterAction action) {
        actionEntries.add(new ActionEntry(screen, this, action));
    }

    public void removeAction(ActionEntry entry) {
        actionEntries.remove(entry);
        refreshList();
    }

    public List<ActionEntry> getActionEntries() {
        return actionEntries;
    }
}
