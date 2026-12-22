package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.bridge.BridgeManager;
import com.moonsworth.lunar.bridge.blaze3d.vertex.PoseStackBridge;
import com.moonsworth.lunar.bridge.client.renderer.RenderContextModern;
import com.moonsworth.lunar.bridge.util.ResourceLocationBridge;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.Fonts;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.client.util.UIUtils;
import com.moonsworth.lunar.ichor.annotation.On;
import com.replaymod.lib.de.johni0702.minecraft.gui.GuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.RenderInfo;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.AbstractComposedGuiElement;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.advanced.AbstractGuiDropdownMenu;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadableDimension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Function;

import static com.moonsworth.lunar.on.MC.*;

// ReplayMod's 1.21.6 and later drawing goes through the GUI render state, which this never covered
@On(max = v1_21_5)
@Mixin(AbstractGuiDropdownMenu.class)
public abstract class AbstractGuiDropdownMenuMixin_Replay_ReplayMod extends AbstractComposedGuiElement {

    @Shadow
    public Function<Object, String> toString;

    @Shadow
    public abstract Object getSelectedValue();

    @Unique
    private final ResourceLocationBridge lunar$replaymod$downArrowIcon =
            ResourceLocationBridge.create("lunar", "icons/down-arrow-16x16.png");

    @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
    public void lunar$replaymod$draw(GuiRenderer renderer, ReadableDimension size, RenderInfo renderInfo,
                                     CallbackInfo ci) {
        var renderContext = RenderContextModern.builder()
                .poseStack((PoseStackBridge) renderer.getMatrixStack$v2_6_14$v1_16_5())
                .build();
        boolean isLunarUI = ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get();
        if (!isLunarUI || renderInfo.layer == 1) {
            return;
        }

        super.draw(renderer, size, renderInfo);

        if (renderInfo.layer == 0) {
            UIUtils.btn(renderContext, renderer.getOpenGlOffset().getX(), renderer.getOpenGlOffset().getY(),
                    size.getWidth(), size.getHeight(), 4F, 0x99000000);

            String selected = toString.apply(getSelectedValue()).toUpperCase();
            float strWidth = Fonts.getRoboto14Bold().getStringWidth(selected);
            if (strWidth >= size.getWidth() - 10F) {
                List<String> wrapped = Fonts.getRoboto10Bold().wrapWords(selected, size.getWidth() - 10F);
                float height = 0F;
                for (String line : wrapped) {
                    Fonts.getRoboto10Bold().drawCenteredStringWithShadow(renderContext, line,
                            renderer.getOpenGlOffset().getX() + size.getWidth() / 2F - 4,
                            renderer.getOpenGlOffset().getY() + 4 + height, 0xFFFFFFFF);
                    height += 6F;
                }
            } else {
                Fonts.getRoboto14Bold().drawCenteredStringWithShadow(renderContext, selected,
                        renderer.getOpenGlOffset().getX() + size.getWidth() / 2F - 4,
                        renderer.getOpenGlOffset().getY() + (size.getHeight() - 8) / 2F, 0xFFFFFFFF);
            }
            UIUtils.drawTexture(renderContext, lunar$replaymod$downArrowIcon, 4F,
                    renderer.getOpenGlOffset().getX() + size.getWidth() - 12F,
                    renderer.getOpenGlOffset().getY() + 6F, 0xFFFFFFFF);
            if (CURRENT <= v1_21_4) {
                BridgeManager.getRenderSystem().bridge$enableBlend();
                BridgeManager.getRenderSystem().bridge$tryBlendFuncSeparate(770, 771, 1, 0);
                BridgeManager.getRenderSystem().bridge$blendFunc(770, 771);
            }
        }
        ci.cancel();
    }
}
