package org.daylight.improvedchat.neoforge.mixin;

import net.minecraft.client.GuiMessage;
import org.daylight.improvedchat.neoforge.filter.MessageFilter;
import org.daylight.improvedchat.neoforge.mixininterface.IFilteredMessageHolder;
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

    @Override
    public void improvedChat$refilter(boolean forceRefilter) {
        if(improvedChat$checked) return;
        boolean excluded = MessageFilter.shouldHideMessage((GuiMessage) (Object) this);
        System.out.println("Excluded: " + excluded);
        improvedChat$setExcludedByFilter(excluded);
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