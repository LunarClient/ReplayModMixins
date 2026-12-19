package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moonsworth.lunar.bridge.Bridge;
import com.moonsworth.lunar.client.logger.Logger;
import com.moonsworth.lunar.client.util.LangUtil;
import com.replaymod.render.capturer.PboOpenGlFrameCapturer;
import com.replaymod.render.utils.ByteBufferPool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import javax.swing.JOptionPane;
import java.nio.ByteBuffer;

@Mixin(PboOpenGlFrameCapturer.class)
public abstract class PboOpenGlFrameCapturerMixin_Replay_ReplayMod {

    // A render that runs out of memory used to hang the client, so it explains and quits instead
    @WrapOperation(
            method = "readFromPbo",
            at = @At(value = "INVOKE", target = "Lcom/replaymod/render/utils/ByteBufferPool;allocate(I)Ljava/nio/ByteBuffer;")
    )
    public ByteBuffer lunar$replaymod$allocate(int frameBufferSize, Operation original) {
        try {
            return (ByteBuffer) original.call(frameBufferSize);
        } catch (OutOfMemoryError ex) {
            Logger.error("PboOpenGlFrameCapturerMixin#read failed", ex);
            lunar$replaymod$shutdown();
            return null;
        }
    }

    private void lunar$replaymod$shutdown() {
        new Thread(() -> JOptionPane.showMessageDialog(
                null,
                LangUtil.format("gui.replaymod", "outOfMemoryMessage"),
                LangUtil.format("gui.replaymod", "outOfMemoryTitle"),
                JOptionPane.WARNING_MESSAGE
        )).start();
        try {
            Thread.sleep(7000);
        } catch (InterruptedException e) {
            Logger.error("PboOpenGlFrameCapturerMixin#shutdown failed", e);
        }
        Bridge.mc().bridge$shutdown();
    }
}
