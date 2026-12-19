package com.moonsworth.lunar.replaymod.forge.v1_12.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.replaymod.forge.v1_12.link.ReplayModGuiLink_v1_12;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadableColor;
import com.replaymod.recording.gui.GuiSavingReplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiSavingReplay.class)
public class GuiSavingReplayMixin_v1_12 {

    @WrapOperation(
            method = "<init>",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/replaymod/lib/de/johni0702/minecraft/gui/utils/Colors;BLACK:Lcom/replaymod/lib/de/johni0702/minecraft/gui/utils/lwjgl/ReadableColor;"
            )
    )
    public ReadableColor ichor$init(Operation<ReadableColor> original) {
        if (ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get()) {
            return ReadableColor.WHITE;
        }

        return original.call();
    }

    @Inject(
            method = "open",
            at = @At("HEAD")
    )
    public void ichor$open(CallbackInfo ci) {
        ReplayModGuiLink_v1_12.onSavingReplayOpened();
    }

    @Inject(
            method = "close",
            at = @At("HEAD")
    )
    public void ichor$close(CallbackInfo ci) {
        ReplayModGuiLink_v1_12.onSavingReplayClosed();
    }
}
