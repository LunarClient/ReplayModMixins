package com.moonsworth.lunar.replaymod.forge.v1_12.mixin;

import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.replaymod.recording.handler.GuiHandler;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiHandler.class)
public class GuiHandlerMixin_v1_12 {

    @Inject(
            method = "onGuiInit",
            at = @At(
                    value = "HEAD"
            ),
            cancellable = true
    )
    public void ichor$onGuiInit(GuiScreen settingsRegistry, CallbackInfo ci) {
        if (!ModManager.getOptMod(ReplayMod.class).map(ReplayMod::isEnabled).orElse(false)) {
            ci.cancel();
        }
    }

}
