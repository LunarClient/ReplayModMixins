package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.replaymod.core.SettingsRegistry;
import com.replaymod.extras.FullBrightness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FullBrightness.class)
public class FullBrightnessMixin_Replay_ReplayMod {

    // Lunar has its own full brightness, so ReplayMod's always uses the gamma way
    @WrapOperation(
            method = "getType",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/core/SettingsRegistry;get(Lcom/replaymod/core/SettingsRegistry$SettingKey;)Ljava/lang/Object;"
            )
    )
    public Object lunar$replaymod$type(SettingsRegistry instance, SettingsRegistry.SettingKey key,
                                       Operation original) {
        return "Gamma";
    }

}
