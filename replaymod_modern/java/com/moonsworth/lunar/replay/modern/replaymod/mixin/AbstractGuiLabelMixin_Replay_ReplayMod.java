package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.AbstractGuiLabel;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadableColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractGuiLabel.class)
public abstract class AbstractGuiLabelMixin_Replay_ReplayMod {

    /**
     * @author Alexandre
     * @reason The Lunar UI has a black background, so we don't want to draw black text
     */
    @Inject(
            method = "setColor(Lcom/replaymod/lib/de/johni0702/minecraft/gui/utils/lwjgl/ReadableColor;)" +
                    "Lcom/replaymod/lib/de/johni0702/minecraft/gui/element/AbstractGuiLabel;",
            at = @At("HEAD"),
            cancellable = true
    )
    public void lunar$replaymod$setColor(ReadableColor color, CallbackInfoReturnable<Object> cir) {
        if (ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get() && color == ReadableColor.BLACK) {
            cir.setReturnValue(this);
        }
    }

}
