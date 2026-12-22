package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.replay.modern.replaymod.ReplayModRuntimeState;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadableColor;
import com.replaymod.recording.gui.GuiSavingReplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiSavingReplay.class)
public class GuiSavingReplayMixin_Replay_ReplayMod {

    // The saving popup's text is black on ReplayMod's own panel, which Lunar's UI paints dark
    @ModifyExpressionValue(
            method = "<init>",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/replaymod/lib/de/johni0702/minecraft/gui/utils/Colors;BLACK:" +
                            "Lcom/replaymod/lib/de/johni0702/minecraft/gui/utils/lwjgl/ReadableColor;"
            )
    )
    public ReadableColor lunar$replaymod$textColor(ReadableColor original) {
        return ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get() ? ReadableColor.WHITE : original;
    }

    @Inject(method = "open", at = @At("HEAD"))
    public void lunar$replaymod$open(CallbackInfo ci) {
        ReplayModRuntimeState.savingReplayOpen += 1;
    }

    @Inject(method = "close", at = @At("HEAD"))
    public void lunar$replaymod$close(CallbackInfo ci) {
        ReplayModRuntimeState.savingReplayOpen = Math.max(0, ReplayModRuntimeState.savingReplayOpen - 1);
    }
}
