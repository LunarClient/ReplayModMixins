package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.replaymod.simplepathing.gui.GuiPathing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// GuiPathing's runnable that cancels a running path preview
@Mixin(targets = "com.replaymod.simplepathing.gui.GuiPathing$10")
public class GuiPathingPlayerMixin_Replay_ReplayMod {

    @Shadow
    public GuiPathing this$0;

    @Inject(
            method = "run",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/google/common/util/concurrent/ListenableFuture;cancel(Z)Z",
                    shift = At.Shift.AFTER
            )
    )
    public void lunar$replaymod$tickPlayer(CallbackInfo ci) {
        ((GuiPathingAccessor_Replay_ReplayMod) this.this$0).lunar$replaymod$getPlayer().onTick();
    }
}
