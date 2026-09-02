package org.daylight.improvedchat.common.ui.screen;

import com.mojang.logging.LogUtils;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.common.filter.*;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;

public class EditChatFilterRuleScreen extends Screen {
    private static final Logger log = LogUtils.getLogger();
    private static final Component TITLE = Component.literal("Filter Rule");

    private final Screen parent;
    private final Optional<ChatFilterRule> existingRule;
    private final boolean isEditing;
    private final List<FilterAction> actions;

    // UI Components
    private RuleList ruleList;
    private Button saveButton;
    private Button cancelButton;

    // Данные правила
    private String patternText = "";
    private String keyText = "";
    private MatchMode matchMode = MatchMode.CONTAINS;
    private boolean ignoreCase = true;
    private boolean isRegex = false;

    public EditChatFilterRuleScreen(Screen parent, @Nullable GuiMessage sourceMessage, ChatFilterRule existingRule) { // todo sourcemessage missed
        super(TITLE);
        this.parent = parent;
        this.existingRule = Optional.ofNullable(existingRule);
        this.isEditing = existingRule != null;
        this.actions = existingRule != null ? existingRule.actions() : List.of();

        if (existingRule != null) {
            loadExistingRule(existingRule);
        }
    }

    private void loadExistingRule(ChatFilterRule rule) {
        if (rule.isRegex()) {
            String pattern = rule.messagePattern().pattern();
            // Упрощенная логика для извлечения паттерна
            this.patternText = pattern;
        } else {
            this.patternText = rule.originalText();
        }
        this.matchMode = rule.mode();
        this.ignoreCase = rule.ignoreCase();
        this.keyText = rule.contentsKey().orElse("");
        this.isRegex = rule.isRegex();
    }

    @Override
    protected void init() {
        super.init();

        // Создаем скроллящийся список
        this.ruleList = new RuleList(this);
        this.addRenderableWidget(this.ruleList);

        // Кнопки внизу
        int buttonWidth = 100;
        int buttonHeight = 20;
        int buttonY = this.height - 30;

        this.saveButton = Button.builder(
                        Component.translatable(isEditing ?
                                "improvedchat.gui.editchatrulescreen.label.update" :
                                "improvedchat.gui.editchatrulescreen.label.add"),
                        this::onSave
                )
                .bounds(this.width / 2 - 105, buttonY, buttonWidth, buttonHeight)
                .build();

        this.cancelButton = Button.builder(
                        Component.translatable("improvedchat.gui.editchatrulescreen.label.cancel"),
                        button -> this.onClose()
                )
                .bounds(this.width / 2 + 5, buttonY, buttonWidth, buttonHeight)
                .build();

        this.addRenderableWidget(this.saveButton);
        this.addRenderableWidget(this.cancelButton);

        updateSaveButtonState();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.drawCenteredString(
                this.font,
                Component.translatable(isEditing ?
                        "improvedchat.gui.editchatrulescreen.title.editrule" :
                        "improvedchat.gui.editchatrulescreen.title.addrule"),
                this.width / 2,
                10,
                0xFFFFFF
        );

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    private void onSave(Button button) {
        try {
            ChatFilterRule rule = ChatFilterCompiler.compileFromUi(
                    patternText.trim(),
                    isRegex,
                    matchMode,
                    keyText.trim().isEmpty() ? Optional.empty() : Optional.of(keyText.trim()),
                    actions,
                    0,
                    ignoreCase
            );

            if (isEditing && existingRule.isPresent()) {
                FilterEngine.removeRule(existingRule.get());
            }
            FilterEngine.addRule(rule);

            onClose();
        } catch (IllegalArgumentException e) {
            if (minecraft != null && minecraft.player != null) {
                minecraft.player.sendSystemMessage(
                        Component.translatable("improvedchat.gui.editchatrulescreen.label.error", e.getMessage())
                );
            }
        }
    }

    // Геттеры/сеттеры для вложенных классов
    public void setPatternText(String text) { this.patternText = text; }
    public String getPatternText() { return patternText; }

    public void setKeyText(String text) { this.keyText = text; }
    public String getKeyText() { return keyText; }

    public void setMatchMode(MatchMode mode) { this.matchMode = mode; }
    public MatchMode getMatchMode() { return matchMode; }

    public void setIgnoreCase(boolean value) { this.ignoreCase = value; }
    public boolean isIgnoreCase() { return ignoreCase; }

    public void setRegex(boolean value) { this.isRegex = value; }
    public boolean isRegex() { return isRegex; }

    public void updateSaveButtonState() {
        boolean valid = patternText != null && !patternText.trim().isEmpty();
        if (saveButton != null) {
            saveButton.active = valid;
        }
    }

    public void refreshList() {
        this.init();
    }
}
