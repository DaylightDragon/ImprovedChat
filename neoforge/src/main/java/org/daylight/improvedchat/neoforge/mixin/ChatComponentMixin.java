package org.daylight.improvedchat.neoforge.mixin;

import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.util.Mth;
import org.daylight.improvedchat.common.config.ModConfig;
import org.daylight.improvedchat.neoforge.Config;
import org.daylight.improvedchat.common.data.MouseData;
import org.daylight.improvedchat.common.data.TemporaryData;
import org.daylight.improvedchat.common.dto.ElementRect;
import org.daylight.improvedchat.common.dto.MenuRect;
import org.daylight.improvedchat.common.mixininterface.IFilteredMessageHolder;
import org.daylight.improvedchat.common.mixininterface.IGuiMessageLink;
import org.daylight.improvedchat.common.mixininterface.IRefreshableFilterElement;
import org.daylight.improvedchat.common.util.TemporaryFlags;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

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

    @Inject(
            method = "render",
            at = @At("TAIL")
    )
    private void improvedChat$afterRender(GuiGraphics guiGraphics, int tickCount, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        if(!TemporaryData.MESSAGE_OPTIONS_MENU_ACTIVE) return;
        if (!(Minecraft.getInstance().screen instanceof ChatScreen)) return;
        ChatComponent chat = Minecraft.getInstance().gui.getChat();

        if(chat instanceof ChatComponentAccessor chatComponentAccessor) {
            if (chatComponentAccessor.improvedChat$isChatHidden()) return;

            guiGraphics.pose().pushPose();
            guiGraphics.pose().setIdentity();

            try {
                // 1. Находим Y-координату верхней грани текста нажатого сообщения
                double textTopY = improvedChat$getMessageBoundsOnScreen(TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM).y1();

                // 2. Рассчитываем позицию меню относительно КЛИКА, но используя TOP текста
                MenuRect bounds = improvedChat$calculateContextMenuBounds(
                        (int) MouseData.MOUSE_X,
                        (int) MouseData.MOUSE_Y,
                        MESSAGE_OPTIONS_WIDTH,
                        MESSAGE_OPTIONS_ELEMENT_HEIGHT,
                        MESSAGE_OPTIONS_LEFT_OFFSET,
                        TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM,
                        (int) textTopY
                );

                // 3. Рисуем фон менюшки
                guiGraphics.fill(
                        bounds.x(),
                        bounds.y(),
                        bounds.x() + bounds.width(),
                        bounds.y() + bounds.height(),
                        0x88FFFFFF
                );

                // TODO: Здесь теперь можно рисовать сами кнопки кнопок (AbstractButton),
                // начиная с позиции (bounds.x(), bounds.y())

            } finally {
                guiGraphics.pose().popPose();
            }

//            guiGraphics.fill((int) messageBounds.x1(), (int) messageBounds.y1(), (int) messageBounds.x2(), (int) messageBounds.y2(), 0x88FF0000);

//            renderSomethingAboveLine(guiGraphics, tickCount, TemporaryData.MESSAGE_OPTIONS_MENU_LINE_NUM, getLineHeight() + 2);
        }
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
    public ElementRect improvedChat$getMessageBoundsOnScreen(int messageIndexInList) {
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

        return new ElementRect(x1, lineTop, x2, lineBottom);
    }

    @Unique
    public MenuRect improvedChat$calculateContextMenuBounds(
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

        return new MenuRect(posX, posY, menuWidth, menuHeight);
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
