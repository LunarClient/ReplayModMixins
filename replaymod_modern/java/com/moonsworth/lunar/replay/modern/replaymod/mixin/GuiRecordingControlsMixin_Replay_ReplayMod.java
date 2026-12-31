package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.replay.modern.replaymod.ReplayModRuntimeState;
import com.replaymod.recording.gui.GuiRecordingControls;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

@Mixin(GuiRecordingControls.class)
public class GuiRecordingControlsMixin_Replay_ReplayMod {

    @Shadow
    public boolean paused;

    @Shadow
    public boolean stopped;

    @Inject(method = "updateState", at = @At("HEAD"))
    public void lunar$replaymod$updateState(CallbackInfo ci) {
        ReplayModRuntimeState.recordingPaused = paused;
        ReplayModRuntimeState.recordingStopped = stopped;
    }

    @Inject(method = "injectIntoIngameMenu", at = @At("HEAD"), cancellable = true)
    public void lunar$replaymod$injectIntoIngameMenu(Screen guiScreen, Collection<?> buttonList,
                                                     CallbackInfo ci) {
        if (guiScreen instanceof PauseScreen && !ReplayModRuntimeState.isFeatureEnabled()) {
            ci.cancel();
        }
    }
}
