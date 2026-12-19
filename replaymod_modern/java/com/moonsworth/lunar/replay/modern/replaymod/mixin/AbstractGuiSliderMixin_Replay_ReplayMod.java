package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.bridge.BridgeManager;
import com.moonsworth.lunar.bridge.blaze3d.vertex.PoseStackBridge;
import com.moonsworth.lunar.bridge.client.renderer.RenderContextModern;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.Fonts;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.client.util.UIUtils;
import com.moonsworth.lunar.ichor.annotation.On;
import com.replaymod.lib.de.johni0702.minecraft.gui.GuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.OffsetGuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.RenderInfo;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.AbstractGuiElement;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.AbstractGuiSlider;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadableDimension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.moonsworth.lunar.on.MC.*;

// ReplayMod's 1.21.6 and later drawing goes through the GUI render state, which this never covered
@On(max = v1_21_5)
@Mixin(AbstractGuiSlider.class)
public abstract class AbstractGuiSliderMixin_Replay_ReplayMod extends AbstractGuiElement {

    @Shadow public String text;

    @Shadow public int value;

    @Shadow public int steps;

    @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
    public void lunar$replaymod$draw(GuiRenderer renderer, ReadableDimension size, RenderInfo renderInfo,
                                     CallbackInfo ci) {
        var renderContext = RenderContextModern.builder()
                .poseStack((PoseStackBridge) renderer.getMatrixStack$v2_6_14$v1_16_5())
                .build();
        boolean isLunarUI = ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get();
        if (!isLunarUI) {
            return;
        }
        super.draw(renderer, size, renderInfo);
        int width = size.getWidth();
        int height = size.getHeight();
        float offsetX = 0;
        float offsetY = 0;
        int sliderX = (width - 8) * value / steps;
        if (renderer instanceof OffsetGuiRenderer) {
            offsetX = renderer.getOpenGlOffset().getX();
            offsetY = renderer.getOpenGlOffset().getY();
        }

        UIUtils.btn(renderContext, offsetX, offsetY, size.getWidth(), size.getHeight(), 4F, 0x99000000);
        Fonts.getRoboto12Bold().drawCenteredStringWithShadow(renderContext, text, offsetX + width / 2F, offsetY + 1F,
                0xFFFFFFFF);
        UIUtils.rect(renderContext, offsetX + 3f, offsetY + height - 7.5F, width - 6F, 3F, 0xAF1A1B1B);
        UIUtils.drawCircle(renderContext, offsetX + sliderX + 4, offsetY + height - 6, 4F, 0xFF4f94fc);
        BridgeManager.getRenderSystem().bridge$color(1F, 1F, 1F, 1F);
        if (CURRENT <= v1_21_4) {
            BridgeManager.getRenderSystem().bridge$enableBlend();
            BridgeManager.getRenderSystem().bridge$tryBlendFuncSeparate(770, 771, 1, 0);
            BridgeManager.getRenderSystem().bridge$blendFunc(770, 771);
        }
        ci.cancel();
    }

}
