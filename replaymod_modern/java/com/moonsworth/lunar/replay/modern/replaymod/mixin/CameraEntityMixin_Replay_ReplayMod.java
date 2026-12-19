package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.replaymod.core.utils.Utils;
import com.replaymod.replay.camera.CameraEntity;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CameraEntity.class)
public class CameraEntityMixin_Replay_ReplayMod {

    @Unique
    private long lunar$replaymod$lastUpdate;

    @Shadow public float roll;

    /**
     * @reason Fix camera roll being framerate dependent
     */
    @WrapOperation(
            method = "update",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/KeyMapping;isDown()Z"
            ),
            expect = 2,
            require = 2
    )
    public boolean lunar$replaymod$roll(KeyMapping instance, Operation original) {
        long now = System.currentTimeMillis();
        if ((Boolean) original.call(instance)) {
            long timePassed = now - this.lunar$replaymod$lastUpdate;
            float speed = (Utils.isCtrlDown() ? 0.2f : 1f) * timePassed * 0.05f;
            if (instance.getName().contains("rollclockwise")) {
                roll += speed;
            } else {
                roll -= speed;
            }
        }
        return false;
    }

    @Inject(method = "update", at = @At("TAIL"))
    public void lunar$replaymod$updateLastUpdate(CallbackInfo ci) {
        this.lunar$replaymod$lastUpdate = System.currentTimeMillis();
    }

}
