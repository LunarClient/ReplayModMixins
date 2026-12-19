package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.bridge.BridgeManager;
import com.moonsworth.lunar.ichor.annotation.On;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.vector.Vector3f;
import com.replaymod.replaystudio.pathing.path.Keyframe;
import com.replaymod.simplepathing.preview.PathPreviewRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.moonsworth.lunar.on.MC.*;

@On(max = v1_16_5)
@Mixin(PathPreviewRenderer.class)
public abstract class PathPreviewRendererMixin_Replay_ReplayMod {

    // Keyframe points draw invisible on 1.16 unless the alpha test is on
    @Inject(method = "drawPoint", at = @At("HEAD"))
    public void lunar$replaymod$drawPoint(Vector3f view, Vector3f pos, Keyframe keyframe, CallbackInfo ci) {
        BridgeManager.getRenderSystem().bridge$enableAlpha();
    }

}
