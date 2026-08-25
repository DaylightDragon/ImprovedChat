package org.daylight.improvedchat.common.ui.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;
import org.daylight.improvedchat.common.filter.ChatFilterRule;
import org.daylight.improvedchat.common.filter.MatchMode;
import org.daylight.improvedchat.common.mixin.ScreenAccessor;

public class FilterSelectionList extends ObjectSelectionList<FilterSelectionList.Entry> {
    private final ChatFilterScreen screen;

    public FilterSelectionList(ChatFilterScreen screen, Minecraft minecraft, int width, int height, int y, int itemHeight) {
        super(minecraft, width, height, y, itemHeight);
        this.screen = screen;
    }

    @Override
    public int addEntry(Entry entry) {
        return super.addEntry(entry);
    }

    @Override
    protected boolean removeEntry(Entry entry) {
        return super.removeEntry(entry);
    }

    @Override
    public int getRowWidth() {
        return Math.min(this.width - 10, 350);
    }

    @Override
    public boolean isFocused() {
        // Проверяем фокус относительно текущего экрана
        return this.screen.getFocused() == this;
    }

    /** Публичный геттер для правила */
    public Entry getSelectedEntry() {
        return (Entry) this.getSelected();
    }

    void refreshButtonActivity() {
        this.screen.onSelectedChange();
    }

    public static class Entry extends ObjectSelectionList.Entry<Entry> {
        private final ChatFilterScreen screen;
        private final ChatFilterRule rule;

        public Entry(ChatFilterScreen screen, ChatFilterRule rule) {
            this.screen = screen;
            this.rule = rule;
        }

        public ChatFilterRule getRule() {
            return rule;
        }

        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
            Font font = ((ScreenAccessor) this.screen).improvedChat$getFont();

            String prefix = switch (rule.mode()) {
                case EQUALS -> "=";
                case STARTS_WITH -> "≫";
                case ENDS_WITH -> "≪";
                case CONTAINS -> "~";
            };

            Component mainText = Component.literal(prefix + " ").append(Component.literal(rule.originalText()).withStyle(ChatFormatting.WHITE));
            String keyPart = rule.contentsKey().orElse("global");
            String regexPart = rule.isRegex() ? "[R]" : "";
            Component subText = Component.literal(keyPart + " " + regexPart).withStyle(ChatFormatting.DARK_GRAY);

            int textLeft = left + 3;
            int textTop = top + 1;

            // Рисуем основной текст
            guiGraphics.drawString(font, mainText, textLeft, textTop, 0xFFFFFF, false);
            // Рисуем вторичный текст
            if (font.lineHeight + 4 < height) {
                guiGraphics.drawString(font, subText, textLeft, textTop + font.lineHeight + 2, 0xA0A0A0, false);
            }

            // --- ЗАМЕНА isHoveredOrFocused ---
            // Проверяем либо фокус самого элемента (когда он выбран стрелками),
            // либо совпадение координат мыши со строкой.
            if (this.isFocused() || this.isMouseOver(mouseX, mouseY)) {
                int color = this.isSelected() ? 0x4D80A0F0 : 0x4DA0A0A0;
                guiGraphics.fill(left, top, left + width, top + height, color);
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            this.screen.filterSelectionList.setSelected(this);

            if (Util.getMillis() - this.screen.lastClickTime < 250L) {
                this.screen.editSelectedRule();
            }
            this.screen.lastClickTime = Util.getMillis();

            this.screen.filterSelectionList.refreshButtonActivity();
            return true;
        }

        @Override
        public Component getNarration() {
            return Component.translatable("narrator.select", this.rule.originalText());
        }

        private boolean isSelected() {
            // Корректная проверка выделения через родительский список
            return this.screen.filterSelectionList.getSelected() == this;
        }
    }
}
