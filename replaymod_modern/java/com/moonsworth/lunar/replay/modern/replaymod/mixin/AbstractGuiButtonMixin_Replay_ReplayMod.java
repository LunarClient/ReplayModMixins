package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.bridge.BridgeManager;
import com.moonsworth.lunar.bridge.blaze3d.vertex.PoseStackBridge;
import com.moonsworth.lunar.bridge.client.renderer.BufferSourceBridge;
import com.moonsworth.lunar.bridge.client.renderer.RenderContextModern;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.gui.framework.animations.ColorInterpAnimation;
import com.moonsworth.lunar.client.gui.framework.font.CFontRenderer;
import com.moonsworth.lunar.client.management.managers.Fonts;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.client.util.UIUtils;
import com.moonsworth.lunar.ichor.annotation.On;
import com.replaymod.lib.de.johni0702.minecraft.gui.GuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.OffsetGuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.RenderInfo;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.AbstractGuiButton;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.AbstractGuiClickable;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.IGuiButton;
import com.replaymod.lib.de.johni0702.minecraft.gui.function.Clickable;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.Point;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadableDimension;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadablePoint;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.moonsworth.lunar.on.MC.*;

// ReplayMod's 1.21.6 and later drawing goes through the GUI render state, which this never covered
@On(max = v1_21_5)
@Mixin(AbstractGuiButton.class)
public abstract class AbstractGuiButtonMixin_Replay_ReplayMod extends AbstractGuiClickable
        implements Clickable, IGuiButton {

    @Unique
    private final ColorInterpAnimation lunar$replaymod$borderColor = new ColorInterpAnimation(0x40252525, 0x40252525);

    @Unique
    private final ColorInterpAnimation lunar$replaymod$backgroundColor =
            new ColorInterpAnimation(0x20FFFFFF, 0x45FFFFFF);

    @Shadow
    public ReadablePoint spriteUV;

    @Shadow
    public ReadableDimension spriteSize;

    @Shadow
    public ReadableDimension textureSize;

    @Shadow
    public String label;

    @Shadow
    public Identifier texture;

    @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
    public void lunar$replaymod$draw(GuiRenderer renderer, ReadableDimension size, RenderInfo renderInfo,
                                     CallbackInfo ci) {
        BufferSourceBridge bufferSource = BridgeManager.getMinecraftClient().bridge$getRenderBuffers()
                .bridge$bufferSource();
        var renderContext = RenderContextModern.builder()
                .bufferSource(bufferSource)
                .poseStack((PoseStackBridge) renderer.getMatrixStack$v2_6_14$v1_16_5())
                .build();
        boolean isLunarUI = ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get();
        if (!isLunarUI || renderInfo.layer == 1) {
            return;
        }
        boolean hover = isMouseHovering(new Point(renderInfo.mouseX, renderInfo.mouseY));
        int color = 0x7FFFFFFF;
        if (!isEnabled()) {
            color = 0x808080;
        } else if (hover) {
            color = 0xffffa0;
        }

        super.draw(renderer, size, renderInfo);

        float offsetPositionX = 0F;
        float offsetPositionY = 0F;
        if (renderer instanceof OffsetGuiRenderer) {
            offsetPositionX += renderer.getOpenGlOffset().getX();
            offsetPositionY += renderer.getOpenGlOffset().getY();
        }

        renderContext.push();
        int borderColor = this.lunar$replaymod$borderColor.color(isEnabled() && hover);
        int backgroundColor = this.lunar$replaymod$backgroundColor.color(isEnabled() && hover);
        UIUtils.btn(renderContext, offsetPositionX + 1, offsetPositionY + 1, size.getWidth() - 2,
                size.getHeight() - 2, 4F, borderColor, 0x20FFFFFF, backgroundColor);

        if (CURRENT <= v1_21_4) {
            BridgeManager.getRenderSystem().bridge$enableBlend();
            BridgeManager.getRenderSystem().bridge$tryBlendFuncSeparate(770, 771, 1, 0);
            BridgeManager.getRenderSystem().bridge$blendFunc(770, 771);
        }

        if (this.texture != null) {
            renderer.bindTexture((Identifier) (Object) ReplayMod.LUNAR_RM_UI);
            if (spriteUV != null && textureSize != null) {
                ReadableDimension spriteSize = this.spriteSize != null ? this.spriteSize : getMinSize();
                renderer.drawTexturedRect(0, 0, spriteUV.getX(), spriteUV.getY(), size.getWidth(), size.getHeight(),
                        spriteSize.getWidth(), spriteSize.getHeight(), textureSize.getWidth(), textureSize.getHeight());
            } else {
                renderer.drawTexturedRect(0, 0, 0, 0, size.getWidth(), size.getHeight());
            }
        }

        if (label != null) {
            CFontRenderer font = Fonts.getRoboto14Bold();
            String text = label.toUpperCase();
            font.drawString(renderContext, text, (offsetPositionX + size.getWidth() / 2.0F + 1)
                    - font.getStringWidth(text) / 2F, offsetPositionY + size.getHeight() / 2.0F - font.getHeight() + 1,
                    0x20000000);
            font.drawString(renderContext, text, (offsetPositionX + size.getWidth() / 2.0F)
                    - font.getStringWidth(text) / 2F, offsetPositionY + size.getHeight() / 2.0F - font.getHeight(),
                    color);
        }

        renderContext.pop();

        bufferSource.bridge$endBatch();

        ci.cancel();
    }
}
