package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moonsworth.ichor.merge.replaymod.Replaymod;
import com.moonsworth.lunar.bridge.Bridge;
import com.moonsworth.lunar.ichor.annotation.On;
import com.moonsworth.lunar.replay.modern.replaymod.ReplayModRuntimeState;
import com.replaymod.lib.de.johni0702.minecraft.gui.function.KeyInput;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadablePoint;
import com.replaymod.replay.gui.screen.GuiReplayViewer;
import com.replaymod.replaystudio.replay.ReplayMetaData;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.moonsworth.lunar.on.MC.*;

@Mixin(GuiReplayViewer.GuiReplayList.class)
public class GuiReplayListMixin_Replay_ReplayMod {

    // A replay with no duration can't be played, so it is left out of the list instead of failing it
    @On(max = v1_21_11)
    @ModifyExpressionValue(
            method = "lambda$new$3(Lcom/replaymod/lib/de/johni0702/minecraft/gui/utils/Consumer;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/replaystudio/replay/ReplayFile;getMetaData()Lcom/replaymod/replaystudio/replay/ReplayMetaData;"
            )
    )
    private ReplayMetaData lunar$replaymod$onReplayLoad$v1_16_5(ReplayMetaData metaData) {
        return lunar$replaymod$checkDuration(metaData);
    }

    @On(min = v26_1)
    @ModifyExpressionValue(
            method = "lambda$new$0",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/replaystudio/replay/ReplayFile;getMetaData()Lcom/replaymod/replaystudio/replay/ReplayMetaData;"
            )
    )
    private ReplayMetaData lunar$replaymod$onReplayLoad$v26_1(ReplayMetaData metaData) {
        return lunar$replaymod$checkDuration(metaData);
    }

    @Unique
    private static ReplayMetaData lunar$replaymod$checkDuration(ReplayMetaData metaData) {
        if (metaData.getDuration() == 0) {
            throw new IllegalStateException("[Lunar] Invalid replay detected, with zero length, skipping: " + metaData);
        }
        return metaData;
    }

    // Escape closes the viewer, unless a saving popup is open on top of it. ReplayMod 2.6.25+ replaced typeKey
    // with handleKey, and 1.21 to 1.21.8 have builds of both shapes, so either may be missing there.
    @On(max = v1_21_8)
    @Inject(method = "typeKey", at = @At("HEAD"), cancellable = true, require = 0)
    public void lunar$replaymod$typeKey$v1_16_5(ReadablePoint mousePosition, int keyCode, char keyChar,
                                                boolean ctrlDown, boolean shiftDown,
                                                CallbackInfoReturnable<Boolean> cir) {
        lunar$replaymod$onKey(keyCode, cir);
    }

    @On(min = v1_21_0, max = v1_21_8)
    @On(min = Replaymod.v2_6_27)
    @Inject(
            method = "handleKey",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private void lunar$replaymod$handleKey$v1_21_0(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
        lunar$replaymod$onKey(input.key, cir);
    }

    @On(min = v1_21_9)
    @Inject(method = "handleKey", at = @At("HEAD"), cancellable = true)
    private void lunar$replaymod$handleKey$v1_21_9(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
        lunar$replaymod$onKey(input.key, cir);
    }

    @Unique
    private static void lunar$replaymod$onKey(int keyCode, CallbackInfoReturnable<Boolean> cir) {
        // SDL_SCANCODE_ESCAPE (41) on 26.3+, GLFW_KEY_ESCAPE (256) on <= 26.2.
        if (keyCode == (CURRENT >= v26_3 ? 41 : GLFW.GLFW_KEY_ESCAPE)) {
            Bridge.mc().bridge$displayScreen(null);
            cir.setReturnValue(true);
            return;
        }
        if (ReplayModRuntimeState.savingReplayOpen > 0) {
            cir.setReturnValue(false);
        }
    }
}
