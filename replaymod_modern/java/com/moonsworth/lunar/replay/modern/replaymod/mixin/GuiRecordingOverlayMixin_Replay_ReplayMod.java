package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.replaymod.recording.gui.GuiRecordingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// ReplayModRecordingIndicatorChildHud draws the recording indicator instead
@Mixin(GuiRecordingOverlay.class)
public class GuiRecordingOverlayMixin_Replay_ReplayMod {

    @Inject(method = "renderRecordingIndicator", at = @At("HEAD"), cancellable = true)
    public void lunar$replaymod$hideIndicator(CallbackInfo ci) {
        ci.cancel();
    }
}
