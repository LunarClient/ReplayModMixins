package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moonsworth.lunar.replay.modern.replaymod.ReplayModRuntimeState;
import com.replaymod.core.SettingsRegistry;
import com.replaymod.recording.ServerInfoExt;
import com.replaymod.recording.Setting;
import com.replaymod.recording.handler.ConnectionEventHandler;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectionEventHandler.class)
public class ConnectionEventHandlerMixin_Replay_ReplayMod {

    // Auto start recording
    @WrapOperation(
            method = "onConnectedToServerEvent",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/core/SettingsRegistry;get(Lcom/replaymod/core/SettingsRegistry$SettingKey;)Ljava/lang/Object;"
            )
    )
    public <T> Object lunar$replaymod$autoStartSetting(SettingsRegistry instance, SettingsRegistry.SettingKey<T> key,
                                                       Operation original) {
        if (key != Setting.AUTO_START_RECORDING) {
            return original.call(instance, key);
        }
        if (!ReplayModRuntimeState.isFeatureEnabled()) {
            return false;
        }
        return original.call(instance, key);
    }

    @WrapOperation(
            method = "onConnectedToServerEvent",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/recording/ServerInfoExt;getAutoRecording()Ljava/lang/Boolean;"
            )
    )
    public Boolean lunar$replaymod$serverAutoRecording(ServerInfoExt instance, Operation original) {
        if (!ReplayModRuntimeState.isFeatureEnabled()) {
            return false;
        }
        return (Boolean) original.call(instance);
    }

    @WrapOperation(
            method = "onConnectedToServerEvent",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/core/ReplayMod;isMinimalMode()Z"
            )
    )
    public boolean lunar$replaymod$minimalMode(Operation original) {
        if (!ReplayModRuntimeState.isFeatureEnabled()) {
            return false;
        }
        return (Boolean) original.call();
    }

    @Inject(
            method = "onConnectedToServerEvent",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/core/ReplayMod;printInfoToChat(Ljava/lang/String;[Ljava/lang/Object;)V"
            )
    )
    public void lunar$replaymod$autoRecord(Connection serverInfo, CallbackInfo ci) {
        ReplayModRuntimeState.recordedThisSession = true;
    }

}
