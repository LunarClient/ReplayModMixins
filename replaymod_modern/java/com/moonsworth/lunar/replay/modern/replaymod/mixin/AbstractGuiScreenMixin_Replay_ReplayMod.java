package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moonsworth.lunar.bridge.Bridge;
import com.moonsworth.lunar.bridge.BridgeManager;
import com.moonsworth.lunar.bridge.blaze3d.vertex.PoseStackBridge;
import com.moonsworth.lunar.bridge.client.renderer.RenderContextModern;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.gui.framework.mainmenu.PanoramaRenderer;
import com.moonsworth.lunar.client.management.managers.Fonts;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.ichor.annotation.On;
import com.moonsworth.lunar.replay.modern.replaymod.ReplayModRuntimeState;
import com.replaymod.lib.de.johni0702.minecraft.gui.GuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.OffsetGuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.RenderInfo;
import com.replaymod.lib.de.johni0702.minecraft.gui.container.AbstractGuiScreen;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.GuiLabel;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.Dimension;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.Point;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.lwjgl.ReadableDimension;
import net.minecraft.client.gui.screens.Screen;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.moonsworth.lunar.on.MC.*;

@Mixin(AbstractGuiScreen.class)
public abstract class AbstractGuiScreenMixin_Replay_ReplayMod<T> {

    @On(max = v1_21_5)
    @Shadow
    public AbstractGuiScreen.Background background;

    @On(max = v1_21_5)
    @Shadow
    public abstract Screen toMinecraft();

    @On(max = v1_21_5)
    @Shadow
    public GuiLabel title;

    @Unique
    private ReadableDimension lunar$replaymod$size;

    @On(max = v1_21_5)
    @Unique
    private RenderInfo lunar$replaymod$renderInfo;

    @ModifyVariable(method = "layout", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private ReadableDimension lunar$replaymod$useInternalSize(ReadableDimension size) {
        if (size == null) {
            return this.lunar$replaymod$size;
        }
        return size;
    }

    @Inject(method = "draw", at = @At("HEAD"))
    public void lunar$replaymod$draw(GuiRenderer bottom, ReadableDimension titleSize, RenderInfo info,
                                     CallbackInfo ci) {
        this.lunar$replaymod$size = titleSize;
        if (CURRENT <= v1_21_5) {
            this.lunar$replaymod$renderInfo = info;
        }
    }

    // ReplayMod draws its own background on layer 0, and Lunar's replaces it, or vanilla's does from 1.21.6
    @ModifyExpressionValue(
            method = "draw",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/replaymod/lib/de/johni0702/minecraft/gui/RenderInfo;layer:I",
                    opcode = Opcodes.GETFIELD,
                    ordinal = 0
            )
    )
    public int lunar$replaymod$skipOwnBackground(int layer) {
        return -4;
    }

    @On(max = v1_21_5)
    @Inject(method = "draw", at = @At("HEAD"))
    public void lunar$replaymod$drawBackground$v1_16_5(GuiRenderer bottom, ReadableDimension titleSize,
                                                       RenderInfo info, CallbackInfo ci) {
        var renderContext = RenderContextModern.builder()
                .poseStack((PoseStackBridge) bottom.getMatrixStack$v2_6_14$v1_16_5())
                .bufferSource(BridgeManager.getMinecraftClient().bridge$getRenderBuffers().bridge$bufferSource())
                .packedLight(0xF0_00F0)
                .build();
        if (lunar$replaymod$renderInfo.layer != 0) {
            return;
        }

        boolean lunarUi = ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get();
        switch (this.background) {
            case NONE:
                break;
            case DIRT:
                if (!lunarUi) {
                    lunar$replaymod$drawDirt(bottom);
                    break;
                }
            case DEFAULT:
                if (lunarUi) {
                    if (Bridge.world() == null) {
                        PanoramaRenderer.renderCustomTime(renderContext, lunar$replaymod$size.getWidth(),
                                lunar$replaymod$size.getHeight(),
                                ReplayModRuntimeState.panoramaTimer + lunar$replaymod$renderInfo.getPartialTick());
                        break;
                    }
                } else {
                    lunar$replaymod$drawDefault(bottom);
                    break;
                }
            case TRANSPARENT:
                int top = -1072689136;
                int bottomColor = -804253680;
                bottom.drawRect(0, 0, lunar$replaymod$size.getWidth(), lunar$replaymod$size.getHeight(), top, top,
                        bottomColor, bottomColor);
                break;
        }

        if (this.title != null) {
            int xOffset = lunar$replaymod$size.getWidth() / 2 - titleSize.getWidth() / 2;
            OffsetGuiRenderer offsetRenderer = new OffsetGuiRenderer(bottom, new Point(xOffset, 10), new Dimension(0, 0));
            if (lunarUi) {
                String text = title.getText().toUpperCase().replace("", " ").trim();
                Fonts.getRoboto14Bold().drawCenteredString(renderContext, text,
                        lunar$replaymod$size.getWidth() / 2F, 13, 0xFFFFFFFF);
            } else {
                title.draw(offsetRenderer, titleSize, lunar$replaymod$renderInfo);
            }
        }
    }

    @Unique
    private void lunar$replaymod$drawDirt(GuiRenderer bottom) {
        if (CURRENT >= v1_20_6) {
            lunar$replaymod$drawDirt$v1_20_6(bottom);
        } else if (CURRENT >= v1_20_1) {
            lunar$replaymod$drawDirt$v1_20_1(bottom);
        } else if (CURRENT >= v1_19_4) {
            lunar$replaymod$drawDirt$v1_19_4(bottom);
        } else {
            lunar$replaymod$drawDirt$v1_16_5(bottom);
        }
    }

    @On(max = v1_18_2)
    @Unique
    private void lunar$replaymod$drawDirt$v1_16_5(GuiRenderer bottom) {
        toMinecraft().renderDirtBackground$v1_16_1(0);
    }

    @On(min = v1_19_4, max = v1_19_4)
    @Unique
    private void lunar$replaymod$drawDirt$v1_19_4(GuiRenderer bottom) {
        toMinecraft().renderDirtBackground$v1_19_4(bottom.getMatrixStack$v2_6_14$v1_16_5());
    }

    @On(min = v1_20_1, max = v1_20_4)
    @Unique
    private void lunar$replaymod$drawDirt$v1_20_1(GuiRenderer bottom) {
        toMinecraft().renderDirtBackground$v1_20_0(bottom.getContext$v2_6_14$v1_20_1());
    }

    @On(min = v1_20_6, max = v1_21_5)
    @Unique
    private void lunar$replaymod$drawDirt$v1_20_6(GuiRenderer bottom) {
        ((ScreenAccessor_Replay_ReplayMod) toMinecraft())
                .lunar$replaymod$renderMenuBackground(bottom.getContext$v2_6_14$v1_20_1());
    }

    @Unique
    private void lunar$replaymod$drawDefault(GuiRenderer bottom) {
        if (CURRENT >= v1_20_2) {
            lunar$replaymod$drawDefault$v1_20_2(bottom);
        } else if (CURRENT >= v1_20_1) {
            lunar$replaymod$drawDefault$v1_20_1(bottom);
        } else {
            lunar$replaymod$drawDefault$v1_16_5(bottom);
        }
    }

    @On(max = v1_19_4)
    @Unique
    private void lunar$replaymod$drawDefault$v1_16_5(GuiRenderer bottom) {
        toMinecraft().renderBackground$v1_16_1(bottom.getMatrixStack$v2_6_14$v1_16_5());
    }

    @On(min = v1_20_1, max = v1_20_1)
    @Unique
    private void lunar$replaymod$drawDefault$v1_20_1(GuiRenderer bottom) {
        toMinecraft().renderBackground$v1_20_0(bottom.getContext$v2_6_14$v1_20_1());
    }

    @On(min = v1_20_2, max = v1_21_5)
    @Unique
    private void lunar$replaymod$drawDefault$v1_20_2(GuiRenderer bottom) {
        toMinecraft().renderBackground$v1_20_2(bottom.getContext$v2_6_14$v1_20_1(),
                lunar$replaymod$renderInfo.mouseX, lunar$replaymod$renderInfo.mouseY,
                lunar$replaymod$renderInfo.partialTick);
    }
}
