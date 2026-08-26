package org.daylight.improvedchat.common.ui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.common.filter.*;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AllChatFiltersScreen extends Screen {
    private final Screen lastScreen;
    protected FilterSelectionList filterSelectionList;

    protected long lastClickTime = 0;

    private Button editButton;
    private Button deleteButton;
    private Button addButton;
    private Button toggleActiveButton;

    public AllChatFiltersScreen(Screen lastScreen) {
        super(Component.translatable("improvedchat.title.filters"));
        this.lastScreen = lastScreen;
    }

    @Override
    protected void init() {
        // Пересоздаем кнопки каждый раз (стандартное поведение MC)
        this.clearWidgets();

        this.filterSelectionList = new FilterSelectionList(this, this.minecraft, this.width, this.height - 36 - 32, 32, 36);

        List<ChatFilterRule> rules = new ArrayList<>();
        rules.addAll(FilterEngine.globalRules());
        FilterEngine.indexedRules().values().forEach(rules::addAll);

        rules.sort(Comparator.comparingInt(ChatFilterRule::priority).reversed());
        for (ChatFilterRule rule : rules) {
            this.filterSelectionList.addEntry(new FilterSelectionList.Entry(this, rule)); // <-- ИСПРАВЛЕНО: было ).addEntry(
        }

        this.addWidget(this.filterSelectionList); // Для списков используем addWidget
        this.createButtons();
    }

    private void createButtons() {
        int buttonWidth = 74;
        int spacing = 4;

        int buttonsPerRow = 4;

        int xPos = (int) ((float) this.width / 2 - buttonWidth * 2 - spacing);
        int yPos1Row = this.height - 28;

        this.addButton = Button.builder(Component.translatable("improvedchat.button.add"), btn -> this.openEditScreen(null))
                .pos(xPos, yPos1Row)
                .size(buttonWidth, 20)
                .build();
        this.addRenderableWidget(this.addButton);

        xPos += buttonWidth + spacing;

        this.editButton = Button.builder(Component.translatable("improvedchat.button.edit"), btn -> this.editSelectedRule())
                .pos(xPos, yPos1Row)
                .size(buttonWidth, 20)
                .build();
        this.addRenderableWidget(this.editButton);

        xPos += buttonWidth + spacing;

//        this.toggleActiveButton = CycleButton.<Boolean>builder(value -> {
//                    onToggleActiveButtonPressed(value);
//                    return Component.translatable(value ? "improvedchat.gui.allchatrulesscreen.toggleactive.enable" : "improvedchat.gui.allchatrulesscreen.toggleactive.disable");
//                })
//                .withValues(true, false)
//                .withInitialValue(toggleActiveButtonShowsEnable)
//                .displayOnlyValue()
//                .create(
//                        xPos, yPos1Row,
//                        buttonWidth, 20,
//                        Component.literal("Toggle Active")
//                );
        this.toggleActiveButton = Button.builder(Component.translatable(
                "improvedchat.gui.allchatrulesscreen.toggleactive.disable"
                ), btn -> this.onToggleActiveButtonPressed())
                .pos(xPos, yPos1Row)
                .size(buttonWidth, 20)
                .build();
        this.addRenderableWidget(this.toggleActiveButton);

        xPos += buttonWidth + spacing;

        this.deleteButton = Button.builder(Component.translatable("improvedchat.button.delete"), btn -> this.confirmDeleteSelected())
                .pos(xPos, yPos1Row)
                .size(buttonWidth, 20)
                .build();
        this.addRenderableWidget(this.deleteButton);

        xPos += buttonWidth + spacing;

//        this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, btn -> this.onClose())
//                .pos(xPos, yPos1Row)
//                .size(buttonWidth, 20)
//                .build());

        this.onSelectedChange(); // Устанавливаем начальное состояние активности
    }

    private void openEditScreen(@Nullable ChatFilterRule existingRule) {
        this.minecraft.setScreen(new EditChatFilterRuleScreen(this, existingRule));
    }

    protected void editSelectedRule() {
        FilterSelectionList.Entry entry = this.filterSelectionList.getSelectedEntry();
        if (entry != null) {
            this.openEditScreen(entry.getRule());
        }
    }

    private void confirmDeleteSelected() {
        FilterSelectionList.Entry entry = this.filterSelectionList.getSelectedEntry();
        if (entry != null) {
            Component title = Component.translatable("improvedchat.delete.confirm.title");
            Component content = Component.translatable("improvedchat.delete.confirm.text", entry.getRule().originalText());
            this.minecraft.setScreen(new ConfirmScreen(bool -> {
                if (bool) {
                    this.deleteSelectedRule();
                }
                this.minecraft.setScreen(this);
            }, title, content, CommonComponents.GUI_PROCEED, CommonComponents.GUI_CANCEL));
        }
    }

    private void deleteSelectedRule() {
        FilterSelectionList.Entry entry = this.filterSelectionList.getSelectedEntry();
        if (entry != null) {
            // Удаляем из движка
            if (entry.getRule().contentsKey().isPresent()) {
                FilterEngine.removeRule(entry.getRule());
            } else {
                FilterEngine.globalRules().remove(entry.getRule());
            }

            this.filterSelectionList.removeEntry(entry);

            this.filterSelectionList.setSelected(null);
            this.onSelectedChange();
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.lastScreen);
    }

    public void onRuleSaved(ChatFilterRule savedRule) {
        if (savedRule.contentsKey().isPresent()) {
            FilterEngine.addRule(savedRule);
        } else {
            FilterEngine.globalRules().removeIf(r -> r.equals(savedRule));
            FilterEngine.globalRules().add(savedRule);
        }
        this.rebuildList();
    }

    private void rebuildList() {
        this.init(); // Самый надежный способ обновить весь UI целиком
    }

    protected void onSelectedChange() {
        FilterSelectionList.Entry selected = this.filterSelectionList.getSelectedEntry();
        boolean hasSelection = selected != null;

        if (this.editButton != null) this.editButton.active = hasSelection;
        if (this.deleteButton != null) this.deleteButton.active = hasSelection;
        if (this.toggleActiveButton != null) {
            this.toggleActiveButton.active = hasSelection && selected.getRule() != null;
            if(hasSelection && selected.getRule() != null) this.toggleActiveButton.setMessage(Component.translatable(selected.getRule().isEnabled() ? "improvedchat.gui.allchatrulesscreen.toggleactive.disable" : "improvedchat.gui.allchatrulesscreen.toggleactive.enable"));
        }
    }

    private void onToggleActiveButtonPressed() {
        FilterSelectionList.Entry selected = this.filterSelectionList.getSelectedEntry();
        if(selected != null) {
            ChatFilterRule rule = selected.getRule();

            FilterEngine.removeRule(rule);
            ChatFilterRule newRule = ChatFilterCompiler.createEnabledOrDisabled(rule, !rule.isEnabled());
            FilterEngine.addRule(newRule);

            rebuildList();

            for(FilterSelectionList.Entry entry : filterSelectionList.children()) {
                if(entry.getRule() == newRule) {
                    filterSelectionList.setSelected(entry);
                    filterSelectionList.setFocused(true);
                    onSelectedChange();
                    break;
                }
            }

            FilterEngine.saveFilters();
        }
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        if (CommonInputs.selected(keyCode)) { // Enter
            if (this.filterSelectionList.getSelected() != null) {
                this.editSelectedRule();
                return true;
            }
        }
        if (keyCode == InputConstants.KEY_DELETE) {
            if (this.filterSelectionList.getSelected() != null) {
                this.confirmDeleteSelected();
                return true;
            }
        }
        return false;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
//        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.filterSelectionList.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFF);
    }
}
