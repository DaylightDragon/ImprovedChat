package org.daylight.improvedchat.common.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.daylight.improvedchat.common.ModResources;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.common.data.MouseData;
import org.daylight.improvedchat.common.data.TemporaryData;
import org.daylight.improvedchat.common.dto.ChatContextMenuButton;
import org.daylight.improvedchat.common.dto.PosDefinedDoubleRect;
import org.daylight.improvedchat.common.dto.SizeDefinedIntRect;
import org.daylight.improvedchat.common.mixininterface.IFilteredMessageHolder;
import org.daylight.improvedchat.common.mixininterface.IGuiMessageLink;
import org.daylight.improvedchat.common.mixininterface.IRefreshableFilterElement;
import org.daylight.improvedchat.common.util.TemporaryFlags;
import org.daylight.improvedchat.common.util.stash.ChatContextMenuTools;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin implements IRefreshableFilterElement {
    @Shadow
    protected abstract void refreshTrimmedMessages();

    @Shadow
    @Final
    private List<GuiMessage> allMessages;

    @Shadow
    @Final
    private List<GuiMessage.Line> trimmedMessages;

    @Shadow
    public abstract double getScale();

    @Shadow
    protected abstract int getLineHeight();

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private int chatScrollbarPos;

    @Shadow
    public abstract int getLinesPerPage();

    @Shadow
    public abstract int getWidth();

    @Inject(
            method = "render",
            at = @At("HEAD")
    )
    private static void improvedChat$preRender(CallbackInfo ci) {
        TemporaryFlags.DETERMINING_MESSAGE_LINE_AGE_ON_RENDER.set(true); // for GuiMessage.Line
    }

    @Inject(
            method = "render",
            at = @At("TAIL")
    )
    private static void improvedChat$postRender(CallbackInfo ci) {
        TemporaryFlags.DETERMINING_MESSAGE_LINE_AGE_ON_RENDER.clear();
    }

    @Inject(
            method = "clearMessages",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void improvedChat$clearMessages(CallbackInfo ci) {
        if(!ModConfig.DONT_CLEAR_CHAT_FEATURE_ENABLED) return;
        if(TemporaryFlags.DURING_DISCONNECT.isSet() && TemporaryFlags.DURING_DISCONNECT.get()) { // From Gui
            ci.cancel();
        }
    }

//    @Inject(
//            method = "refreshTrimmedMessages",
//            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;addMessageToDisplayQueue(Lnet/minecraft/client/GuiMessage;)V"),
//            cancellable = true
//    )
//    private void filterOnAdd(CallbackInfo ci, @Local GuiMessage guimessage) {
//
//        if (MessageFilter.shouldHideMessage(guimessage)) {
//            ci.cancel();
//        }
//    }

    @Inject(
            method = "addMessageToDisplayQueue",
            at = @At("HEAD"),
            cancellable = true
    )
    private void improvedChat$onAddingMessageToDisplayQueue(GuiMessage message, CallbackInfo ci) {
        TemporaryFlags.ADDING_MESSAGE_TO_QUEUE.set(message);
        if(ModConfig.CHAT_FILTER_FEATURE_ENABLED) {
            if ((Object) message instanceof IFilteredMessageHolder messageHolder) {
                messageHolder.improvedChat$refilter();
                if (messageHolder.improvedChat$isExcludedByFilter()) {
                    ci.cancel();
                }
            }
        }
    }

    @Inject(
            method = "addMessageToDisplayQueue",
            at = @At("TAIL")
    )
    private void improvedChat$afterAddingMessageToDisplayQueue(CallbackInfo ci) {
        TemporaryFlags.ADDING_MESSAGE_TO_QUEUE.clear();
    }

    @Override
    public void improvedChat$refreshTrimmedChat() {
        refreshTrimmedMessages();
    }

    @Override
    public void improvedChat$refreshFilterForAll() {
        allMessages.forEach(message -> {
            if((Object) message instanceof IFilteredMessageHolder messageHolder) {
                messageHolder.improvedChat$refilter(true);
            }
        });
    }

//    @ModifyVariable(
//            method = "addMessageToDisplayQueue",
//            at = @At(value = "INVOKE", target = "Ljava/util/List;add(ILjava/lang/Object;)V"),
//            ordinal = 1,
//            argsOnly = false
//    )
//    private GuiMessage.Line captureCreatedLine(GuiMessage.Line line) {
//        System.out.println(line.content());
//        return line;
//    }

    @Inject(
            method = "addMessageToDisplayQueue",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;add(ILjava/lang/Object;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void improvedChat$afterAdd(GuiMessage message, CallbackInfo ci) {
        GuiMessage.Line line = this.trimmedMessages.getFirst();
        if(((Object) line) instanceof IGuiMessageLink guiMessageLink) {
            guiMessageLink.improvedChat$setMessage(message);
        }

//        TemporaryFlags.ADDING_MESSAGE_TO_QUEUE.isSet() && //TODO delete later
//        TemporaryFlags.ADDING_MESSAGE_TO_QUEUE.get()
    }

//    @ModifyArg(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/GuiMessage;<init>(ILnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/gui/components/GuiMessageTag;)V"), index = 0)
//    private String chatFilter$onAddMessage(GuiMessage message, CallbackInfo ci) {
//    }

    @Unique
    private static final int MESSAGE_OPTIONS_ELEMENT_WIDTH = 10;
    @Unique
    private static final int MESSAGE_OPTIONS_ELEMENT_HEIGHT = MESSAGE_OPTIONS_ELEMENT_WIDTH;

    @Unique
    private static final int MESSAGE_OPTIONS_ELEMENTS_COUNT = 2;

    @Unique
    private static final int MESSAGE_OPTIONS_WIDTH = MESSAGE_OPTIONS_ELEMENT_WIDTH * MESSAGE_OPTIONS_ELEMENTS_COUNT;
    @Unique
    private static final int MESSAGE_OPTIONS_LEFT_OFFSET = (int) (0.5 * MESSAGE_OPTIONS_WIDTH);

    @Unique
    private static final Map<Integer, PosDefinedDoubleRect> improvedChat$BUTTON_BOUNDS_CACHE = new HashMap<>();

    private static final List<ChatContextMenuButton> chatContextMenuButtons = List.of(ChatContextMenuButton.COPY, ChatContextMenuButton.ADD_FILTER);

    @Inject(
            method = "render",
            at = @At("TAIL")
    )
    @Unique
    private void improvedChat$afterRender(GuiGraphics guiGraphics, int tickCount, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        if (!TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE) return;
        if (!(Minecraft.getInstance().screen instanceof ChatScreen)) return;
        ChatComponent chat = Minecraft.getInstance().gui.getChat();

        if(chatContextMenuButtons.size() != MESSAGE_OPTIONS_ELEMENTS_COUNT) return; // check

        if (chat instanceof ChatComponentAccessor chatComponentAccessor) {
            if (chatComponentAccessor.improvedChat$isChatHidden()) return;

            guiGraphics.pose().pushPose();
            guiGraphics.pose().setIdentity();
            guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);

            try {
                // Параметры меню
                final int MENU_PADDING = 3; // Отступ от края меню до кнопок
                final int MENU_BORDER = 1; // Толщина обводки
                final int ELEMENT_GAP = 7; // Отступ между кнопками
                final int ELEMENT_SIZE = MESSAGE_OPTIONS_ELEMENT_WIDTH;

                // Общая ширина меню = padding*2 + (element_size * count) + (gap * (count-1)) + border*2
                int menuWidth = MENU_PADDING * 2 + (ELEMENT_SIZE * MESSAGE_OPTIONS_ELEMENTS_COUNT) + (ELEMENT_GAP * (MESSAGE_OPTIONS_ELEMENTS_COUNT - 1)) + MENU_BORDER * 2;
                int menuHeight = MENU_PADDING * 2 + ELEMENT_SIZE + MENU_BORDER * 2;

                // 1. Находим Y-координату верхней грани текста нажатого сообщения
                PosDefinedDoubleRect messageBounds = improvedChat$getMessageBoundsOnScreen(TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM);
                if (messageBounds == null) return;

                double textTopY = messageBounds.y1();

                // 2. Рассчитываем позицию меню
                SizeDefinedIntRect menuBounds = improvedChat$calculateContextMenuBounds(
                        (int) TemporaryData.MESSAGE_OPTIONS_INITIATION_X_POS,
                        (int) TemporaryData.MESSAGE_OPTIONS_INITIATION_Y_POS,
                        menuWidth,
                        menuHeight,
                        MESSAGE_OPTIONS_LEFT_OFFSET,
                        TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM,
                        (int) textTopY
                );

                // 3. Рисуем фон менюшки (с учетом обводки)
                int menuX = menuBounds.x();
                int menuY = menuBounds.y();

                // Фон меню
                guiGraphics.fill(
                        menuX + MENU_BORDER,
                        menuY + MENU_BORDER,
                        menuX + menuWidth - MENU_BORDER,
                        menuY + menuHeight - MENU_BORDER,
                        0xFF333333
                );

                TemporaryData.CHAT_MENU_RECT = new SizeDefinedIntRect(
                        menuX + MENU_BORDER,
                        menuY + MENU_BORDER,
                        menuX + menuWidth - MENU_BORDER,
                        menuY + menuHeight - MENU_BORDER
                ); // optimize later or maybe compiler does already???

                // Обводка (рисуем 4 прямоугольника по краям)
                int borderColor = 0xFF555555;
                // Верхняя
                guiGraphics.fill(menuX, menuY, menuX + menuWidth, menuY + MENU_BORDER, borderColor);
                // Нижняя
                guiGraphics.fill(menuX, menuY + menuHeight - MENU_BORDER, menuX + menuWidth, menuY + menuHeight, borderColor);
                // Левая
                guiGraphics.fill(menuX, menuY, menuX + MENU_BORDER, menuY + menuHeight, borderColor);
                // Правая
                guiGraphics.fill(menuX + menuWidth - MENU_BORDER, menuY, menuX + menuWidth, menuY + menuHeight, borderColor);

                int outlineBeamHalfLength = 64;

//                RenderSystem.setShaderTexture(0, ModResources.MESSAGE_OUTLINE_BEAM_SPRITE);
                RenderSystem.enableBlend(); // look for changes in Gui class, on hotbar rendering

                improvedChat$drawMessageOutlineBeam(guiGraphics, (int) TemporaryData.MESSAGE_OPTIONS_INITIATION_X_POS, (int) messageBounds.y1());
                improvedChat$drawMessageOutlineBeam(guiGraphics, (int) TemporaryData.MESSAGE_OPTIONS_INITIATION_X_POS, (int) messageBounds.y2());

                // 4. Рисуем кнопки с отступами
                int buttonStartX = menuX + MENU_BORDER + MENU_PADDING;
                int buttonY = menuY + MENU_BORDER + MENU_PADDING;

                // Очищаем кэш перед обновлением
                improvedChat$BUTTON_BOUNDS_CACHE.clear();

                // Рисуем каждую кнопку
                for (int buttonNum = 0; buttonNum < MESSAGE_OPTIONS_ELEMENTS_COUNT; buttonNum++) {
                    ChatContextMenuButton buttonType = chatContextMenuButtons.get(buttonNum);

                    int buttonX = buttonStartX + buttonNum * (ELEMENT_SIZE + ELEMENT_GAP);

                    // Сохраняем bounding box кнопки в кэш
                    PosDefinedDoubleRect buttonBounds = new PosDefinedDoubleRect(
                            buttonX,
                            buttonY,
                            buttonX + ELEMENT_SIZE,
                            buttonY + ELEMENT_SIZE
                    );
                    TemporaryData.CHAT_MENU_BUTTON_RECTS.put(buttonType, buttonBounds);
                    improvedChat$BUTTON_BOUNDS_CACHE.put(buttonNum, buttonBounds); // TODO remove legacy

                    // Выбираем иконку
                    ResourceLocation icon = ModResources.iconByButtonType(buttonType);

                    // Центрируем иконку в кнопке (иконка 8x8, кнопка 10x10)
                    int iconSize = 8;
                    int iconX = buttonX + (ELEMENT_SIZE - iconSize) / 2;
                    int iconY = buttonY + (ELEMENT_SIZE - iconSize) / 2;

                    // Рисуем иконку с помощью blit (не blitSprite!)
                    guiGraphics.blit(
                            icon,
                            iconX, iconY,
                            50, // blitOffset - поверх фона
                            0, 0, // uOffset, vOffset
                            iconSize, iconSize, // width, height
                            iconSize, iconSize  // textureWidth, textureHeight
                    );

                    // Подсветка при наведении
                    if (ChatContextMenuTools.isMouseOverButton(buttonBounds, mouseX, mouseY)) {
                        int hoverExtension = 3;
                        guiGraphics.fill(
                                buttonX - hoverExtension,
                                buttonY - hoverExtension,
                                buttonX + ELEMENT_SIZE + hoverExtension,
                                buttonY + ELEMENT_SIZE + hoverExtension,
                                0x40FFFFFF
                        );
                    }

                    // Вертикальный разделитель между кнопками (как внешняя граница)
                    if (buttonNum + 1 < MESSAGE_OPTIONS_ELEMENTS_COUNT) {
                        // Находим правый край текущей кнопки
                        int rightEdge = buttonX + ELEMENT_SIZE;

                        // Рисуем вертикальную линию на расстоянии ELEMENT_GAP/2 от правого края
                        // (это середина отступа между кнопками)
                        int separatorX = rightEdge + ((int) ELEMENT_GAP / 2);

                        // Рисуем вертикальную линию такой же толщины, как внешняя граница
                        guiGraphics.fill(
                                separatorX,
                                menuY, // начинаем с верхней границы меню
                                separatorX + MENU_BORDER,
                                menuY + menuHeight, // заканчиваем на нижней границе
                                borderColor
                        );
                    }
                }

            } finally {
                guiGraphics.pose().popPose();
            }
        }
    }

    @Unique
    private void improvedChat$drawMessageOutlineBeam(GuiGraphics guiGraphics, int initiation_pos_x, int line_pos_y) {
        int textureLength = 64;
        int separationX = getWidth() - textureLength + 7;

        guiGraphics.blitSprite(
                ModResources.MESSAGE_OUTLINE_BEAM_PIXEL_SPRITE,
                0, // x
                line_pos_y, // y
                100, // blitOffset
                separationX, // width
                1 // height
        );

        guiGraphics.blitSprite(
                ModResources.MESSAGE_OUTLINE_BEAM_SPRITE,
                separationX,
                line_pos_y,
                textureLength,
                1
        );
    }

    // Метод для получения bounding box кнопки по индексу (для кликов)
    @Unique
    public PosDefinedDoubleRect improvedChat$getButtonBounds(int buttonIndex) {
        return improvedChat$BUTTON_BOUNDS_CACHE.get(buttonIndex);
    }

    //TODO determine real screen clamped y position and that doesn't cover the message
    //TODO and the message x pos too
    @Unique
    public void improvedChat$renderSomethingAboveLine(GuiGraphics guiGraphics, int tickCount, int messageIndexInList, int customOffset) {
        float f = (float)this.getScale();

        // Приводим графику к тому же состоянию, что и в начале цикла рендера
        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(f, f, 1.0F);
        guiGraphics.pose().translate(4.0F, 0.0F, 0.0F);

        int l = guiGraphics.guiHeight();
        int m = Mth.floor((l - 40) / f);
        int o = this.getLineHeight();
        double g = this.minecraft.options.chatLineSpacing().get();
        int p = (int)Math.round(-8.0 * (g + 1.0) + 4.0 * g);

        // 1. Позиция на экране с учетом скролла
        int r = messageIndexInList - this.chatScrollbarPos;

        // Проверяем, попадает ли сообщение вообще на экран
        if (r >= 0 && r < this.getLinesPerPage()) {
            // 2. Нижняя граница строки
            int lineBottomY = m - r * o;

            // 3. Координата для рисования над текстом (customOffset — например, 9 для высоты шрифта)
            int drawY = lineBottomY + p - customOffset;

            int preferredWidth = 40;

            // 4. Координата X (например, начало текста)
            int drawX = ((int) (getWidth() / getScale())) - preferredWidth;

            // Пример отрисовки прямоугольника 10x10 над сообщением
            guiGraphics.fill(drawX, drawY, drawX + preferredWidth, drawY + 10, 0xFFFF0000); // Красный квадрат
        }

        guiGraphics.pose().popPose();
    }

    @Unique
    public PosDefinedDoubleRect improvedChat$getMessageBoundsOnScreen(int messageIndexInList) {
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();
        float f = (float) this.getScale();

        // Параметры из render()
        int o = this.getLineHeight();
        double g = this.minecraft.options.chatLineSpacing().get();
        int p = (int) Math.round(-8.0 * (g + 1.0) + 4.0 * g);
        int r = messageIndexInList - this.chatScrollbarPos;

        // Проверяем видимость
        if (r < 0 || r >= this.getLinesPerPage()) {
            return null;
        }

        // Глобальные координаты фона строки (с небольшим запасом по бокам)
        double x1 = 0; // Левый край визуального блока чата
        double x2 = Mth.ceil(this.getWidth() / f) + 8; // Правый край (+4 слева и +4 справа как в fill())

        // Нижняя граница строки (до применения отступа 'p')
        double lineBottom = screenHeight - 40 - (r * o) * f;
        // Верхняя граница строки
        double lineTop = lineBottom - o * f;

        // Координата верхнего края текста (учитывая стандартный шрифт height=9 и смещение 'p')
        double textTop = lineBottom - (Minecraft.getInstance().font.lineHeight + p) * f;

        return new PosDefinedDoubleRect(x1, lineTop, x2, lineBottom);
    }

    @Unique
    public SizeDefinedIntRect improvedChat$calculateContextMenuBounds(
            int clickX, int clickY, // Это координаты клика мыши
            int menuWidth, int menuHeight,
            int leftOffset,
            int messageIndexInList, // Передаем индекс строки!
            int textTopY // Добавили верхнюю границу текста как параметр
    ) {
        final int MARGIN = 2;
        Minecraft mc = Minecraft.getInstance();
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        // 1. Базовые предпочтительные координаты
        int posX = clickX - leftOffset;

        // Пытаемся встать НАД текстом (выше его верхней границы)
        int posY = textTopY - menuHeight - MARGIN;

        boolean fitsAbove = (posY >= 0);

        if (!fitsAbove) {
            // Если не влезли наверх, ставим ПОД текст (ниже нижней границы клика)
            // Используем mouseY (clickY), так как он точнее отражает низ нажатой строки
            posY = clickY + MARGIN;
        }

        // --- Проверки границ экрана ---
        // Горизонталь: привязываемся к X клика
        if (posX + menuWidth > screenW) {
            posX = screenW - menuWidth;
        }
        if (posX < 0) {
            posX = 0;
        }

        // Вертикаль: проверка низа (актуально для fallback-подхода "под текстом")
        if (posY + menuHeight > screenH) {
            posY = screenH - menuHeight;
            if (posY < 0) posY = 0;
        }

        return new SizeDefinedIntRect(posX, posY, menuWidth, menuHeight);
    }

    @Unique
    public int improvedChat$getClickedMessageTextTopY(int messageIndexInList) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null) return -1;

        int screenHeight = mc.getWindow().getGuiScaledHeight();
        float f = (float) this.getScale();

        // Параметры из render()
        int o = this.getLineHeight();
        double g = mc.options.chatLineSpacing().get();
        int p = (int) Math.round(-8.0 * (g + 1.0) + 4.0 * g);
        int r = messageIndexInList - this.chatScrollbarPos;

        // Проверяем видимость
        if (r < 0 || r >= this.getLinesPerPage()) {
            return -1; // Сообщение за пределами экрана
        }

        // Нижняя граница фона строки в глобальных пикселях
        double lineBottom = screenHeight - 40 - (r * o) * f;

        // Координата верхнего края ТЕКСТА внутри этой строки
        // Мы берем низ блока и поднимаемся на высоту шрифта + смещение 'p'
        return (int) Math.round(lineBottom - (Minecraft.getInstance().font.lineHeight + p) * f);
    }
}
