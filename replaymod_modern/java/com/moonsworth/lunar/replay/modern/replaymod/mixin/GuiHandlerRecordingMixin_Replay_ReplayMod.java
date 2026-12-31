package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.replay.modern.replaymod.ReplayModRuntimeState;
import com.replaymod.recording.handler.GuiHandler;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiHandler.class)
public class GuiHandlerRecordingMixin_Replay_ReplayMod {

    @Inject(method = "onGuiInit", at = @At("HEAD"), cancellable = true)
    public void lunar$replaymod$onGuiInit(Screen screen, CallbackInfo ci) {
        if (!ReplayModRuntimeState.isFeatureEnabled()) {
            ci.cancel();
        }
    }

}
