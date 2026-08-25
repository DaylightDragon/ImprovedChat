package org.daylight.improvedchat.common.ui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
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
import java.util.Map;

public class ChatFilterScreen extends Screen {
    private final Screen lastScreen;
    protected FilterSelectionList filterSelectionList;

    protected long lastClickTime = 0;

    private Button editButton;
    private Button deleteButton;
    private Button addButton;

    public ChatFilterScreen(Screen lastScreen) {
        super(Component.translatable("improvedchat.title.filters"));
        this.lastScreen = lastScreen;
    }

    @Override
    protected void init() {
        // Пересоздаем кнопки каждый раз (стандартное поведение MC)
        this.clearWidgets();

        this.filterSelectionList = new FilterSelectionList(this, this.minecraft, this.width, this.height - 64 - 32, 32, 36);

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

        // Кнопка Назад
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, btn -> this.onClose())
                .pos(this.width / 2 - buttonWidth - spacing / 2, this.height - 28)
                .size(buttonWidth, 20)
                .build());

        // Кнопка Добавить
        this.addButton = Button.builder(Component.translatable("improvedchat.button.add"), btn -> this.openEditScreen(null))
                .pos(this.width / 2 + spacing / 2, this.height - 28)
                .size(buttonWidth, 20)
                .build();
        this.addRenderableWidget(this.addButton);

        // Группа кнопок действий над правилом (изначально неактивны)
        this.editButton = Button.builder(Component.translatable("improvedchat.button.edit"), btn -> this.editSelectedRule())
                .pos((int) ((float) this.width / 2 - buttonWidth * 2 - spacing * 1.5f), this.height - 52)
                .size(buttonWidth, 20)
                .build();

        this.deleteButton = Button.builder(Component.translatable("improvedchat.button.delete"), btn -> this.confirmDeleteSelected())
                .pos(this.width / 2 - buttonWidth - spacing / 2, this.height - 52)
                .size(buttonWidth, 20)
                .build();

        this.addRenderableWidget(this.editButton);
        this.addRenderableWidget(this.deleteButton);

        this.onSelectedChange(); // Устанавливаем начальное состояние активности
    }

    private void openEditScreen(@Nullable ChatFilterRule existingRule) {
        this.minecraft.setScreen(new ChatFilterRuleScreen(this, existingRule));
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
                } else {
                    this.minecraft.setScreen(this);
                }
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
