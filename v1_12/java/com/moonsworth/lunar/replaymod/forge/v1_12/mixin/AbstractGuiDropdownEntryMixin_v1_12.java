package com.moonsworth.lunar.replaymod.forge.v1_12.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moonsworth.lunar.bridge.client.renderer.RenderContextLegacy;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.Fonts;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.client.util.UIUtils;
import com.replaymod.lib.de.johni0702.minecraft.gui.GuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.AbstractGuiClickable;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadableColor;
import net.minecraft.client.renderer.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.replaymod.lib.de.johni0702.minecraft.gui.element.advanced.AbstractGuiDropdownMenu$DropdownEntry")
public abstract class AbstractGuiDropdownEntryMixin_v1_12 extends AbstractGuiClickable {

    @WrapOperation(
            method = "draw",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/lib/de/johni0702/minecraft/gui/GuiRenderer;drawRect(IIIILcom/replaymod/lib/de/johni0702/minecraft/gui/utils/lwjgl/ReadableColor;)V"
            )
    )
    public void ichor$draw$rect(GuiRenderer instance, int x, int y, int w, int h, ReadableColor readableColor,
                                Operation<Void> original) {
        var renderContext = RenderContextLegacy.ofLegacy();

        boolean isLunarUI = ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get();
        if (!isLunarUI) {
            original.call(instance, x, y, w, h, readableColor);
            return;
        }
        if (readableColor == ReadableColor.BLACK) {
            UIUtils.btn(renderContext, instance.getOpenGlOffset().getX(), instance.getOpenGlOffset().getY(), w + 2, h + 1, 4F, 0xDF000000);
        }
    }

    @WrapOperation(
            method = "draw",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/lib/de/johni0702/minecraft/gui/GuiRenderer;drawString(IILcom/replaymod/lib/de/johni0702/minecraft/gui/utils/lwjgl/ReadableColor;Ljava/lang/String;)I"
            )
    )
    public int ichor$draw$string(GuiRenderer instance, int x, int y, ReadableColor readableColor, String s,
                                 Operation<Integer> original) {
        var renderContext = RenderContextLegacy.ofLegacy();

        boolean isLunarUI = ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get();
        if (!isLunarUI) {
            return original.call(instance, x, y, readableColor, s);
        }
        Fonts.getRoboto12Bold().drawStringWithShadow(renderContext, s, instance.getOpenGlOffset().getX() + 3F, instance.getOpenGlOffset().getY() + 3F, 0xFFFFFFFF);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.blendFunc(770, 771);
        return 0;
    }

}
