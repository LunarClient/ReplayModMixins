package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moonsworth.lunar.bridge.blaze3d.vertex.PoseStackBridge;
import com.moonsworth.lunar.bridge.client.renderer.RenderContextModern;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.Fonts;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.ichor.annotation.On;
import com.replaymod.lib.de.johni0702.minecraft.gui.GuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.OffsetGuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.advanced.AbstractGuiTimelineTime;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadableColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static com.moonsworth.lunar.on.MC.*;

// ReplayMod's 1.21.6 and later drawing goes through the GUI render state, which this never covered
@On(max = v1_21_5)
@Mixin(AbstractGuiTimelineTime.class)
public abstract class AbstractGuiTimelineTimeMixin_Replay_ReplayMod {

    @WrapOperation(
            method = "drawTime",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/lib/de/johni0702/minecraft/gui/GuiRenderer;drawCenteredString(IILcom/replaymod/lib/de/johni0702/minecraft/gui/utils/lwjgl/ReadableColor;Ljava/lang/String;Z)I"
            )
    )
    public int lunar$replaymod$drawTime(GuiRenderer instance, int positionX, int positionY, ReadableColor color,
                                        String text, boolean shadow, Operation original) {
        if (!ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get()) {
            return (Integer) original.call(instance, positionX, positionY, color, text, shadow);
        }

        var renderContext = RenderContextModern.builder()
                .poseStack((PoseStackBridge) instance.getMatrixStack$v2_6_14$v1_16_5())
                .build();
        float offsetPositionX = 0F;
        float offsetPositionY = 0F;
        if (instance instanceof OffsetGuiRenderer) {
            offsetPositionX += instance.getOpenGlOffset().getX();
            offsetPositionY += instance.getOpenGlOffset().getY();
        }
        Fonts.getRoboto13Medium().drawCenteredStringWithShadow(renderContext, text, positionX + offsetPositionX,
                offsetPositionY, 0xFFFFFFFF);
        return 0;
    }
}
