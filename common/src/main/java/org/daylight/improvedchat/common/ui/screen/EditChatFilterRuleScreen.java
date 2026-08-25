package org.daylight.improvedchat.common.ui.screen;

import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.GuiMessage;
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
    private final GuiMessage sourceMessage;
    private final boolean isEditing;

    // UI Components
    private EditBox patternField;
    private EditBox keyField;
    private CycleButton<MatchMode> matchModeButton;
    private CycleButton<Boolean> ignoreCaseButton;
    private CycleButton<Boolean> isRegexButton;
    private Button saveButton;
    private Button cancelButton;

    // Данные правила
    private String patternText = "";
    private String keyText = "";
    private MatchMode matchMode = MatchMode.CONTAINS;
    private boolean ignoreCase = true;
    private boolean isRegex = false;

    public EditChatFilterRuleScreen(Screen parent, @Nullable GuiMessage sourceMessage) {
        super(TITLE);
        this.parent = parent;
        this.sourceMessage = sourceMessage;
        this.existingRule = Optional.empty();
        this.isEditing = false;

        if (this.sourceMessage != null) {
            autoFillFromMessage(this.sourceMessage);
        }
    }

    public EditChatFilterRuleScreen(Screen parent, ChatFilterRule existingRule) {
        super(TITLE);
        this.parent = parent;
        this.existingRule = Optional.ofNullable(existingRule); // TODO figure out why null got here
        this.sourceMessage = null;
        this.isEditing = true;

        this.existingRule.ifPresent(this::loadExistingRule);
    }

    private void autoFillFromMessage(GuiMessage message) {
        String text = message.content().getString();

        // Автоматически определяем оптимальный режим
        if (text.length() <= 3) {
            this.matchMode = MatchMode.EQUALS;
        } else if (text.contains(" ")) {
            this.matchMode = MatchMode.CONTAINS;
        } else {
            this.matchMode = MatchMode.CONTAINS;
        }

        this.patternText = text;
        this.ignoreCase = true;
        this.keyText = extractContentKey(message).orElse("");
    }

    private void loadExistingRule(ChatFilterRule rule) {
        if(rule.isRegex()) {
            String pattern = rule.messagePattern().pattern();

            if (pattern.startsWith("\\Q") && pattern.endsWith("\\E")) {
                pattern = pattern.substring(2, pattern.length() - 2);
            } else if (pattern.startsWith("^.*?") && pattern.endsWith(".*")) {
                pattern = pattern.substring(4, pattern.length() - 2);
            } else if (pattern.startsWith(".*") && pattern.endsWith(".*")) {
                pattern = pattern.substring(2, pattern.length() - 2);
            } else if (pattern.startsWith(".*") && pattern.endsWith("$")) {
                pattern = pattern.substring(2, pattern.length() - 1);
            } else if (pattern.startsWith("^") && pattern.endsWith("$")) {
                pattern = pattern.substring(1, pattern.length() - 1);
            }

            this.patternText = pattern;
        } else {
            this.patternText = rule.originalText();
        }
        this.matchMode = rule.mode();
        this.ignoreCase = rule.ignoreCase();
        this.keyText = rule.contentsKey().orElse("");
    }

    private Optional<String> extractContentKey(GuiMessage message) {
        try {
            var contents = message.content().getContents();
            if (contents instanceof net.minecraft.network.chat.contents.TranslatableContents translatable) {
                return Optional.of(translatable.getKey());
            }
        } catch (Exception ignored) {
            // Игнорируем ошибки
        }
        return Optional.empty();
    }

    private EditBox addField(int fieldPosX, int fieldPosY, int fieldWidth, int fieldHeight, Component text) {
        EditBox editBox = new EditBox(
                this.font,
                fieldPosX,
                fieldPosY,
                fieldWidth,
                fieldHeight,
                text
        );
        addRenderableWidget(editBox);
        return editBox;
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int fieldWidth = 150;
        int fieldHeight = 20;
        int startY = centerY - 90;
        int rowHeight = 24;
        int labelWidth = 70;

        int fieldPosX = centerX - fieldWidth / 2 + labelWidth;
        int rowPosY = startY;

        // pattern field
        this.patternField = addField(fieldPosX, rowPosY, fieldWidth, fieldHeight, Component.literal("Pattern"));
        patternField.setValue(patternText);
        patternField.setMaxLength(256);
        patternField.setResponder(this::onPatternChanged);

        rowPosY += rowHeight;

        // wheter is regex
        this.isRegexButton = CycleButton.<Boolean>builder(value -> {
                        onRegexButtonUpdated();
                        return Component.translatable(value ? "improvedchat.gui.general.yes" : "improvedchat.gui.general.no");
                })
                .withValues(true, false)
                .withInitialValue(isRegex)
                .displayOnlyValue()
                .create(
                        fieldPosX,
                        rowPosY,
                        fieldWidth,
                        fieldHeight,
                        Component.literal("Use Regex")
                );
        addRenderableWidget(isRegexButton);

        rowPosY += rowHeight;

        // Поле ключа (опционально)
        this.keyField = addField(fieldPosX, rowPosY, fieldWidth, fieldHeight, Component.literal("Key"));
        keyField.setValue(keyText);
        keyField.setMaxLength(128);
        keyField.setResponder(this::onKeyChanged);
        keyField.setHint(Component.literal(""));

        rowPosY += rowHeight;

        // Кнопка режима сравнения
        this.matchModeButton = CycleButton.<MatchMode>builder(MatchMode::getDisplayName)
                .withValues(MatchMode.values())
                .withInitialValue(matchMode)
                .displayOnlyValue()
                .create(
                        fieldPosX,
                        rowPosY,
                        fieldWidth,
                        fieldHeight,
                        Component.literal("Match Mode")
                );
        matchModeButton.setValue(matchMode); // should trigger createLabelForValue
        addRenderableWidget(matchModeButton);

        rowPosY += rowHeight;

        // Кнопка игнорирования регистра
        this.ignoreCaseButton = CycleButton.<Boolean>builder(value ->
                        Component.translatable(value ? "improvedchat.gui.general.yes" : "improvedchat.gui.general.no"))
                .withValues(true, false)
                .withInitialValue(ignoreCase)
                .displayOnlyValue()
                .create(
                        fieldPosX,
                        rowPosY,
                        fieldWidth,
                        fieldHeight,
                        Component.literal("Ignore Case")
                );
        addRenderableWidget(ignoreCaseButton);

        rowPosY += rowHeight + 15;

        // Кнопка сохранения
        this.saveButton = Button.builder(
                        Component.translatable(isEditing ? "improvedchat.gui.editchatrulescreen.label.update" : "improvedchat.gui.editchatrulescreen.label.add"),
                        this::onSave
                )
                .pos(centerX - fieldWidth / 2, rowPosY)
                .width(fieldWidth / 2 - 5)
                .build();
        addRenderableWidget(saveButton);

        // Кнопка отмены
        this.cancelButton = Button.builder(
                        Component.translatable("improvedchat.gui.editchatrulescreen.label.cancel"),
                        this::onCancel
                )
                .pos(centerX + 5, rowPosY)
                .width(fieldWidth / 2 - 5)
                .build();
        addRenderableWidget(cancelButton);

        updateSaveButtonState();
        onRegexButtonUpdated();
    }

    private void onPatternChanged(String text) {
        this.patternText = text;
        updateSaveButtonState();
    }

    private void onKeyChanged(String text) {
        this.keyText = text;
    }

    private void updateSaveButtonState() {
        boolean valid = patternText != null && !patternText.trim().isEmpty();
        saveButton.active = valid;
    }

    private void onSave(Button button) {
        try {
            // current values
            MatchMode currentMode = matchModeButton.getValue();
            boolean currentIgnoreCase = ignoreCaseButton.getValue();
            boolean currentIsRegexValue = isRegexButton.getValue();

            // getting translation key
            Optional<String> contentKey = keyText.trim().isEmpty() ?
                    Optional.empty() :
                    Optional.of(keyText.trim());

            // Создаем правило с действием HIDE
            ChatFilterRule rule = ChatFilterCompiler.compileFromUi(
                    patternText.trim(),
                    currentIsRegexValue,
                    currentMode,
                    contentKey,
                    List.of(FilterAction.HIDE),
                    0, // Приоритет по умолчанию
                    currentIgnoreCase
            );

            // Сохраняем правило
            if (isEditing && existingRule.isPresent()) {
                FilterEngine.removeRule(existingRule.get()); // TODO bring back
            }
            FilterEngine.addRule(rule);

            // Закрываем экран
            onClose();

        } catch (IllegalArgumentException e) {
            // Показываем ошибку
            if (minecraft != null && minecraft.player != null) {
                minecraft.player.sendSystemMessage(
                        Component.translatable("improvedchat.gui.editchatrulescreen.label.error", e.getMessage())
                );
            }
        }
    }

    private void onCancel(Button button) {
        onClose();
    }

    private void onRegexButtonUpdated() {
        if(isRegexButton == null) return;
        boolean currentRegexValue = isRegexButton.getValue();
        matchModeButton.active = !currentRegexValue;
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int fieldWidth = 220;
        int startY = centerY - 70;
        int rowHeight = 24;
        int labelWidth = 70;

        int labelPosX = centerX - fieldWidth / 2 - 30;

        int extraY = 6;

        // Рисуем заголовок
        guiGraphics.drawCenteredString(
                font,
                Component.translatable(isEditing ? "improvedchat.gui.editchatrulescreen.title.editrule" : "improvedchat.gui.editchatrulescreen.title.addrule"),
                width / 2,
                startY - 45,
                0xFFFFFF
        );

        // Подписи к полям
        guiGraphics.drawString(
                font,
                Component.translatable("improvedchat.gui.editchatrulescreen.label.pattern"),
                labelPosX,
                patternField.getY() + extraY,
                0xAAAAAA
        );

        guiGraphics.drawString(
                font,
                Component.translatable("improvedchat.gui.editchatrulescreen.label.regex"),
                labelPosX,
                isRegexButton.getY() + extraY,
                0xAAAAAA
        );

        guiGraphics.drawString(
                font,
                Component.translatable("improvedchat.gui.editchatrulescreen.label.key"),
                labelPosX,
                keyField.getY() + extraY,
                0xAAAAAA
        );

        guiGraphics.drawString(
                font,
                Component.translatable("improvedchat.gui.editchatrulescreen.label.matchmode"),
                labelPosX,
                matchModeButton.getY() + extraY,
                0xAAAAAA
        );

        guiGraphics.drawString(
                font,
                Component.translatable("improvedchat.gui.editchatrulescreen.label.ignorecase"),
                labelPosX,
                ignoreCaseButton.getY() + extraY,
                0xAAAAAA
        );

        // Информация о действии
//        guiGraphics.drawString(
//                font,
//                "Action: HIDE",
//                centerX - fieldWidth / 2,
//                startY + rowHeight * 4 - 10,
//                0x88FF88
//        );
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) { // ESC
            onClose();
            return true;
        }
        if (keyCode == 257 || keyCode == 335) { // Enter
            if (saveButton.active) {
                onSave(saveButton);
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
