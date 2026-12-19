package com.moonsworth.lunar.replaymod.forge.v1_12.mixin;

import com.moonsworth.lunar.bridge.client.renderer.RenderContextLegacy;
import com.moonsworth.lunar.bridge.util.ResourceLocationBridge;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.Fonts;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.replaymod.lib.de.johni0702.minecraft.gui.GuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.RenderInfo;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.AbstractComposedGuiElement;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.advanced.AbstractGuiDropdownMenu;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadableDimension;
import net.minecraft.client.renderer.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Function;
import com.moonsworth.lunar.client.util.UIUtils;

@Mixin(AbstractGuiDropdownMenu.class)
public abstract class AbstractGuiDropdownMenuMixin_v1_12<V, T extends AbstractGuiDropdownMenu<V, T>> extends AbstractComposedGuiElement {

    @Shadow
    private Function<V, String> toString;

    @Shadow
    public abstract V getSelectedValue();

    private final ResourceLocationBridge downArrowIcon = ResourceLocationBridge.create("lunar", "icons/down-arrow-16x16.png");

    @Inject(
            method = "draw",
            at = @At(value = "HEAD"),
            cancellable = true
    )
    public void draw(GuiRenderer renderer, ReadableDimension size, RenderInfo renderInfo, CallbackInfo ci) {
        var renderContext = RenderContextLegacy.ofLegacy();

        boolean isLunarUI = ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get();
        if (!isLunarUI || renderInfo.layer == 1) {
            return;
        }
        super.draw(renderer, size, renderInfo);
        if (renderInfo.layer == 0) {
            UIUtils.btn(renderContext, renderer.getOpenGlOffset().getX(), renderer.getOpenGlOffset().getY(), size.getWidth(), size.getHeight(), 4F, 0x99000000);
            String s = toString.apply(getSelectedValue()).toUpperCase();
            float strWidth = Fonts.getRoboto14Bold().getStringWidth(s);
            if (strWidth >= size.getWidth() - 10F) {
                List<String> wrapped = Fonts.getRoboto10Bold().wrapWords(s, size.getWidth() - 10F);
                float height = 0F;
                for (String s1 : wrapped) {
                    Fonts.getRoboto10Bold().drawCenteredStringWithShadow(renderContext, s1, renderer.getOpenGlOffset().getX() + size.getWidth() / 2F - 4, renderer.getOpenGlOffset().getY() + 4 + height, 0xFFFFFFFF);
                    height += 6F;
                }
            } else {
                Fonts.getRoboto14Bold().drawCenteredStringWithShadow(renderContext, s, renderer.getOpenGlOffset().getX() + size.getWidth() / 2F - 4, renderer.getOpenGlOffset().getY() + (size.getHeight() - 8) / 2F, 0xFFFFFFFF);
            }
            UIUtils.drawTexture(renderContext, downArrowIcon, 4F, renderer.getOpenGlOffset().getX() + size.getWidth() - 12F, renderer.getOpenGlOffset().getY() + 6F, 0xFFFFFFFF);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.blendFunc(770, 771);
        }

        ci.cancel();
    }

}
