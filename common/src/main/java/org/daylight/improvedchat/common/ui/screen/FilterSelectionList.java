package org.daylight.improvedchat.common.ui.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.daylight.improvedchat.common.ModColors;
import org.daylight.improvedchat.common.filter.ChatFilterRule;
import org.daylight.improvedchat.common.mixin.ScreenAccessor;

import java.util.List;

public class FilterSelectionList extends ObjectSelectionList<FilterSelectionList.Entry> {
    private final AllChatFiltersScreen screen;

    public FilterSelectionList(AllChatFiltersScreen screen, Minecraft minecraft, int width, int height, int y, int itemHeight) {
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
        private final AllChatFiltersScreen screen;
        private final ChatFilterRule rule;

        public Entry(AllChatFiltersScreen screen, ChatFilterRule rule) {
            this.screen = screen;
            this.rule = rule;
        }

        public ChatFilterRule getRule() {
            return rule;
        }

        private Style usualPrefixStyle = Style.EMPTY.withColor(ModColors.FILTER_RULE_PREFIX_USUAL).withBold(true);
        private Style regexPrefixStyle = Style.EMPTY.withColor(ModColors.FILTER_RULE_PREFIX_REGEX).withBold(true);
        private Style primaryTextMainStyle = Style.EMPTY.withColor(ChatFormatting.WHITE).withBold(false);
        private Style secondaryTextMainStyle = Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(true).withBold(false);
        private Style secondaryTextGrayStyle = Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true).withBold(false);

        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
            guiGraphics.fill(left - 1, top, left + width - 3, top + height, 0x88212121);

            Font font = ((ScreenAccessor) this.screen).improvedChat$getFont();

            MutableComponent prefix = rule.mode().getDisplayName().copy().withStyle(usualPrefixStyle); //switch (rule.mode()) {
//                case EQUALS -> "Equals "; // "=";
//                case STARTS_WITH -> "Starts With "; // "≫";
//                case ENDS_WITH -> "Ends With "; // "≪";
//                case CONTAINS -> "Contains "; // "~";
//            };

            MutableComponent mainText = Component.empty();
            if(!rule.isEnabled()) {
                mainText.append(Component.translatable("improvedchat.gui.allchatrulesscreen.entrystatus.disabled").withStyle(secondaryTextGrayStyle));
            }
            if(rule.isRegex()) {
                mainText.append(Component.translatable("improvedchat.gui.allchatrulesscreen.matchmode.isregex").withStyle(regexPrefixStyle));
                mainText.append(Component.literal(rule.messagePattern().pattern()).withStyle(primaryTextMainStyle));
            } else {
                mainText.append(prefix.append(Component.literal(" ")));
                mainText.append(Component.literal(rule.originalText()).withStyle(primaryTextMainStyle));
            }

            Component secondaryText = rule.contentsKey().isPresent() ?
                    Component.translatable("improvedchat.gui.allchatrulesscreen.keydetails.specified").withStyle(secondaryTextGrayStyle).append(Component.literal(rule.contentsKey().get()).withStyle(secondaryTextMainStyle)) :
                    Component.translatable("improvedchat.gui.allchatrulesscreen.keydetails.notspecified").withStyle(secondaryTextGrayStyle);

            // Background (focused is done automatically)
            if(!this.isFocused()) {
                int filterBgColor = isMouseOver(mouseX, mouseY) ? 0xFF141414 : 0xDD292929;
                guiGraphics.fill(left - 1, top, left + width - 3, top + height, filterBgColor);
            }

            // Text
            int textLeft = left + 3;
            int textTop = top + 3;

            // Main row
            guiGraphics.drawString(font, mainText, textLeft, textTop, 0xFFFFFF, false);
            // Secondary row
            if (font.lineHeight + 4 < height) {
                guiGraphics.drawString(font, secondaryText, textLeft, textTop + font.lineHeight + 6, 0xA0A0A0, false);
            }

            if(!rule.isEnabled()) {
                guiGraphics.fill(left - 1, top, left + width - 3, top + height, 0xBB1f1f1f); // Disabled ig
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
