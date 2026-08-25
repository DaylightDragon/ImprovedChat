package org.daylight.improvedchat.common.ui.screen;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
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

public class ChatFilterRuleScreen extends Screen {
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
    private Button saveButton;
    private Button cancelButton;

    // Данные правила
    private String patternText = "";
    private String keyText = "";
    private MatchMode matchMode = MatchMode.CONTAINS;
    private boolean ignoreCase = true;

    public ChatFilterRuleScreen(Screen parent, @Nullable GuiMessage sourceMessage) {
        super(TITLE);
        this.parent = parent;
        this.sourceMessage = sourceMessage;
        this.existingRule = Optional.empty();
        this.isEditing = false;

        if (this.sourceMessage != null) {
            autoFillFromMessage(this.sourceMessage);
        }
    }

    public ChatFilterRuleScreen(Screen parent, ChatFilterRule existingRule) {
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

        // Извлекаем паттерн из правила
        String pattern = rule.messagePattern().pattern();
        // Убираем экранирование для отображения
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

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int fieldWidth = 220;
        int startY = centerY - 70;
        int rowHeight = 24;
        int labelWidth = 70;

        // Поле ввода паттерна
        this.patternField = new EditBox(
                this.font,
                centerX - fieldWidth / 2 + labelWidth,
                startY,
                fieldWidth - labelWidth,
                20,
                Component.literal("Pattern")
        );
        patternField.setValue(patternText);
        patternField.setMaxLength(256);
        patternField.setResponder(this::onPatternChanged);
        addRenderableWidget(patternField);

        // Поле ключа (опционально)
        this.keyField = new EditBox(
                this.font,
                centerX - fieldWidth / 2 + labelWidth,
                startY + rowHeight,
                fieldWidth - labelWidth,
                20,
                Component.literal("Key")
        );
        keyField.setValue(keyText);
        keyField.setMaxLength(128);
        keyField.setResponder(this::onKeyChanged);
        keyField.setHint(Component.literal("Optional"));
        addRenderableWidget(keyField);

        // Кнопка режима сравнения
        this.matchModeButton = CycleButton.<MatchMode>builder(MatchMode::getDisplayName)
                .withValues(MatchMode.values())
                .withInitialValue(matchMode)
                .displayOnlyValue()
                .create(
                        centerX - fieldWidth / 2 + labelWidth,
                        startY + rowHeight * 2,
                        fieldWidth - labelWidth,
                        20,
                        Component.literal("")
                );
        addRenderableWidget(matchModeButton);

        // Кнопка игнорирования регистра
        this.ignoreCaseButton = CycleButton.<Boolean>builder(value ->
                        Component.literal(value ? "Yes" : "No"))
                .withValues(true, false)
                .withInitialValue(ignoreCase)
                .displayOnlyValue()
                .create(
                        centerX - fieldWidth / 2 + labelWidth + 60,
                        startY + rowHeight * 3,
                        80,
                        20,
                        Component.literal("")
                );
        addRenderableWidget(ignoreCaseButton);

        // Кнопка сохранения
        this.saveButton = Button.builder(
                        Component.literal(isEditing ? "Update" : "Add"),
                        this::onSave
                )
                .pos(centerX - fieldWidth / 2, startY + rowHeight * 4 + 15)
                .width(fieldWidth / 2 - 5)
                .build();
        addRenderableWidget(saveButton);

        // Кнопка отмены
        this.cancelButton = Button.builder(
                        Component.literal("Cancel"),
                        this::onCancel
                )
                .pos(centerX + 5, startY + rowHeight * 4 + 15)
                .width(fieldWidth / 2 - 5)
                .build();
        addRenderableWidget(cancelButton);

        updateSaveButtonState();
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
            log.info("Saving rule...");

            // Получаем текущие значения
            MatchMode currentMode = matchModeButton.getValue();
            boolean currentIgnoreCase = ignoreCaseButton.getValue();

            // Подготавливаем ключ (если пустой - Optional.empty())
            Optional<String> contentKey = keyText.trim().isEmpty() ?
                    Optional.empty() :
                    Optional.of(keyText.trim());

            // Создаем правило с действием HIDE
            ChatFilterRule rule = ChatFilterCompiler.compileFromUi(
                    patternText.trim(),
                    false, // Всегда false, используем обычный режим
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
                        Component.literal("Error: " + e.getMessage())
                );
            }
        }
    }

    private void onCancel(Button button) {
        onClose();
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

        // Рисуем заголовок
        guiGraphics.drawCenteredString(
                font,
                isEditing ? "Edit Filter Rule" : "Add Filter Rule",
                width / 2,
                startY - 45,
                0xFFFFFF
        );

        // Подписи к полям
        guiGraphics.drawString(
                font,
                "Pattern:",
                centerX - fieldWidth / 2,
                startY + 6,
                0xAAAAAA
        );

        guiGraphics.drawString(
                font,
                "Key:",
                centerX - fieldWidth / 2,
                startY + rowHeight + 6,
                0xAAAAAA
        );

        guiGraphics.drawString(
                font,
                "Match Mode:",
                centerX - fieldWidth / 2,
                startY + rowHeight * 2 + 6,
                0xAAAAAA
        );

        guiGraphics.drawString(
                font,
                "Ignore Case:",
                centerX - fieldWidth / 2,
                startY + rowHeight * 3 + 6,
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
