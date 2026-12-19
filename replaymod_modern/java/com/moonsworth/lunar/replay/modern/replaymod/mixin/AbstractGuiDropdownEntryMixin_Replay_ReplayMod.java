package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moonsworth.lunar.bridge.BridgeManager;
import com.moonsworth.lunar.bridge.blaze3d.vertex.PoseStackBridge;
import com.moonsworth.lunar.bridge.client.renderer.RenderContextModern;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.Fonts;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.client.util.UIUtils;
import com.moonsworth.lunar.ichor.annotation.On;
import com.replaymod.lib.de.johni0702.minecraft.gui.GuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.AbstractGuiClickable;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadableColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static com.moonsworth.lunar.on.MC.*;

// An entry of ReplayMod's dropdown lists. ReplayMod's 1.21.6 and later drawing was never covered.
@On(max = v1_21_5)
@Mixin(targets = "com.replaymod.lib.de.johni0702.minecraft.gui.element.advanced.AbstractGuiDropdownMenu$DropdownEntry")
public abstract class AbstractGuiDropdownEntryMixin_Replay_ReplayMod extends AbstractGuiClickable {

    @WrapOperation(
            method = "draw",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/lib/de/johni0702/minecraft/gui/GuiRenderer;drawRect(IIIILcom/replaymod/lib/de/johni0702/minecraft/gui/utils/lwjgl/ReadableColor;)V"
            )
    )
    public void lunar$replaymod$drawRect(GuiRenderer instance, int x, int y, int w, int h, ReadableColor color,
                                         Operation original) {
        if (!ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get()) {
            original.call(instance, x, y, w, h, color);
            return;
        }

        var renderContext = RenderContextModern.builder()
                .poseStack((PoseStackBridge) instance.getMatrixStack$v2_6_14$v1_16_5())
                .build();
        if (color == ReadableColor.BLACK) {
            UIUtils.btn(renderContext, instance.getOpenGlOffset().getX(), instance.getOpenGlOffset().getY(), w + 2,
                    h + 1, 4F, 0xDF000000);
        }
    }

    @WrapOperation(
            method = "draw",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/lib/de/johni0702/minecraft/gui/GuiRenderer;drawString(IILcom/replaymod/lib/de/johni0702/minecraft/gui/utils/lwjgl/ReadableColor;Ljava/lang/String;)I"
            )
    )
    public int lunar$replaymod$drawString(GuiRenderer instance, int x, int y, ReadableColor color, String text,
                                          Operation original) {
        if (!ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get()) {
            return (Integer) original.call(instance, x, y, color, text);
        }

        var renderContext = RenderContextModern.builder()
                .poseStack((PoseStackBridge) instance.getMatrixStack$v2_6_14$v1_16_5())
                .build();
        Fonts.getRoboto12Bold().drawStringWithShadow(renderContext, text, instance.getOpenGlOffset().getX() + 3F,
                instance.getOpenGlOffset().getY() + 3F, 0xFFFFFFFF);
        if (CURRENT <= v1_21_4) {
            BridgeManager.getRenderSystem().bridge$enableBlend();
            BridgeManager.getRenderSystem().bridge$tryBlendFuncSeparate(770, 771, 1, 0);
            BridgeManager.getRenderSystem().bridge$blendFunc(770, 771);
        }
        return 0;
    }

}
