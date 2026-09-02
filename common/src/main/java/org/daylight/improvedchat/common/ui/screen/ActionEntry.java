package org.daylight.improvedchat.common.ui.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.common.filter.FilterAction;
import org.daylight.improvedchat.common.mixin.ScreenAccessor;
import org.daylight.improvedchat.common.ui.screen.EditChatFilterRuleScreen;
import org.daylight.improvedchat.common.ui.screen.RuleList;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ActionEntry extends RuleList.RuleEntry implements NarratableEntry {
    private final Button removeButton;
    private final CycleButton<FilterAction> actionTypeButton;
    @Nullable
    private EditBox replaceField; // Для REPLACE действия
    private final ActionsAccordionEntry parent;

    public ActionEntry(EditChatFilterRuleScreen screen, ActionsAccordionEntry parent) {
        this(screen, parent, FilterAction.HIDE);
    }

    public ActionEntry(EditChatFilterRuleScreen screen, ActionsAccordionEntry parent, FilterAction action) {
        super(screen, null);
        this.parent = parent;

        this.removeButton = Button.builder(
                        Component.literal("X"),
                        button -> {
                            parent.removeAction(this);
                        }
                )
                .bounds(0, 0, 20, 20)
                .build();

        this.actionTypeButton = CycleButton.<FilterAction>builder(filterAction -> {
            updateParameterField();
            parent.refreshList();
            return filterAction.getDisplayName();
        }
                )
                .withValues(FilterAction.values())
                .withInitialValue(FilterAction.HIDE)
                .displayOnlyValue()
                .create(0, 0, 150, 20, Component.literal("Action"));

        updateParameterField();
    }

    private void updateParameterField() {
        FilterAction action = actionTypeButton.getValue();
//        if (action == FilterAction.REPLACE) {
//            if (replaceField == null) {
//                replaceField = new EditBox(((ScreenAccessor) screen).improvedChat$getFont(), 0, 0, 100, 20, Component.literal("Replace with"));
//                replaceField.setMaxLength(100);
//            }
//        } else { // TODO
            replaceField = null;
//        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
        removeButton.setX(left);
        removeButton.setY(top);

        actionTypeButton.setX(left + 25);
        actionTypeButton.setY(top);
        actionTypeButton.setWidth(120);

        removeButton.render(guiGraphics, mouseX, mouseY, partialTick);
        actionTypeButton.render(guiGraphics, mouseX, mouseY, partialTick);

        if (replaceField != null) {
            replaceField.setX(left + 150);
            replaceField.setY(top);
            replaceField.setWidth(width - 150);
            replaceField.render(guiGraphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public List<? extends GuiEventListener> children() {
        List<GuiEventListener> children = new ArrayList<>();
        children.add(removeButton);
        children.add(actionTypeButton);
        if (replaceField != null) {
            children.add(replaceField);
        }
        return children;
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return List.of(); // children();
    }

    public FilterAction getAction() {
        return actionTypeButton.getValue();
    }

    @Override
    public NarrationPriority narrationPriority() {
        return NarrationPriority.NONE;
    }
}
