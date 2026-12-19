package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.replaymod.replay.ReplayHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReplayHandler.class)
public abstract class ReplayHandlerMixin_Replay_ReplayMod {

    @Shadow
    public abstract int getReplayDuration();

    // Jumping to the very end of a replay leaves the world in a state ReplayMod can't continue from
    @Inject(method = "doJump", at = @At("HEAD"), cancellable = true)
    public void lunar$replaymod$doJump(int targetTime, boolean cam, CallbackInfo ci) {
        if (getReplayDuration() == targetTime) {
            ci.cancel();
        }
    }

}
