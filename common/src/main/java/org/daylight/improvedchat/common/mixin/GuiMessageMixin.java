package org.daylight.improvedchat.common.mixin;

import net.minecraft.client.GuiMessage;
import org.daylight.improvedchat.common.filter.FilterAction;
import org.daylight.improvedchat.common.filter.FilterResult;
import org.daylight.improvedchat.common.filter.MessageFilter;
import org.daylight.improvedchat.common.mixininterface.IFilteredMessageHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiMessage.class)
public class GuiMessageMixin implements IFilteredMessageHolder {
    @Unique
    private boolean improvedChat$excludedByFilter;

    @Unique
    private boolean improvedChat$checked;

    @Override
    public boolean improvedChat$isExcludedByFilter() {
        return this.improvedChat$excludedByFilter;
    }

    @Override
    public void improvedChat$setExcludedByFilter(boolean value) {
        this.improvedChat$excludedByFilter = value;
    }

    @Override
    public void improvedChat$refilter() {
        this.improvedChat$refilter(false);
    }

    // Chat Filter Feature
    @Override
    public void improvedChat$refilter(boolean forceRefilter) {
        if(improvedChat$checked) return;
        FilterResult result = MessageFilter.getInstance().processMessage((GuiMessage) (Object) this);
//        System.out.println("Filter result: " + result);
        if(result.matched() && result.actions().contains(FilterAction.HIDE)) {
            improvedChat$setExcludedByFilter(true);
        }
        improvedChat$checked = true;
    }

//    @Inject(
//            method = "<init>",
//            at = @At(value = "INVOKE", target = "Ljava/lang/Record;<init>()V", shift = At.Shift.AFTER)
//    )
//    private void onConstruct(int addedTime, Component content, MessageSignature signature, GuiMessageTag tag, CallbackInfo ci) {
//        if (content == null) return;
//
////        GuiMessage message = (GuiMessage) (Object) this;
//        chatFilter$refilter();
//    }
}