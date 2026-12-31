package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.client.util.LangUtil;
import com.replaymod.core.ReplayMod;
import com.replaymod.simplepathing.SPTimeline;
import com.replaymod.simplepathing.Setting;
import com.replaymod.simplepathing.gui.GuiPathing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiPathing.class)
public class GuiPathingMixin_Replay_ReplayMod {

    @Inject(
            method = "toggleKeyframe",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/simplepathing/gui/GuiKeyframeTimeline;getCursorPosition()I"
            )
    )
    public void lunar$replaymod$toggleKeyframe(SPTimeline.SPPath camera, boolean spectatedId, CallbackInfo ci) {
        if (!ReplayMod.instance.getSettingsRegistry().get(Setting.PATH_PREVIEW)) {
            ReplayMod.instance.printWarningToChat(LangUtil.format("gui.replaymod", "pathPreviewHidden"));
        }
    }
}
