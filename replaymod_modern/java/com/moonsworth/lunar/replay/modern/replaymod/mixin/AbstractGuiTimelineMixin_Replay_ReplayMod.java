package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moonsworth.lunar.bridge.BridgeManager;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.replaymod.lib.de.johni0702.minecraft.gui.GuiRenderer;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.AbstractGuiElement;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.advanced.AbstractGuiTimeline;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractGuiTimeline.class)
public abstract class AbstractGuiTimelineMixin_Replay_ReplayMod extends AbstractGuiElement {

    @WrapOperation(
            method = "draw",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/lib/de/johni0702/minecraft/gui/GuiRenderer;bindTexture(Lnet/minecraft/resources/Identifier;)V"
            )
    )
    public void lunar$replaymod$bindTexture(GuiRenderer instance, Identifier identifier, Operation original) {
        if (ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get()) {
            BridgeManager.getRenderSystem().bridge$color(1F, 1F, 1F, 1F);
            identifier = (Identifier) (Object) ReplayMod.LUNAR_UI;
        }
        original.call(instance, identifier);
    }

    // The sheet's timeline strip is taller and framed differently in Lunar's texture
    @WrapOperation(
            method = "draw",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/lib/de/johni0702/minecraft/gui/utils/Utils;drawDynamicRect(Lcom/replaymod/lib/de/johni0702/minecraft/gui/GuiRenderer;IIIIIIIIII)V"
            )
    )
    public void lunar$replaymod$drawDynamicRect(GuiRenderer guiRenderer, int width, int height, int texX, int texY,
                                                int texWidth, int texHeight, int borderTop, int borderBottom,
                                                int borderLeft, int borderRight, Operation original) {
        if (ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get()) {
            width += 3;
            texHeight *= 2;
            borderTop += 2;
            borderBottom = 0;
            borderLeft += 2;
            borderRight += 6;
        }
        original.call(guiRenderer, width, height, texX, texY, texWidth, texHeight,
                borderTop, borderBottom, borderLeft, borderRight);
    }

    @WrapOperation(
            method = "drawTimelineCursor",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/lib/de/johni0702/minecraft/gui/GuiRenderer;bindTexture(Lnet/minecraft/resources/Identifier;)V"
            )
    )
    public void lunar$replaymod$bindCursorTexture(GuiRenderer instance, Identifier identifier,
                                                  Operation original) {
        if (ModManager.getModOrThrow(ReplayMod.class).getLunarUi().get()) {
            identifier = (Identifier) (Object) ReplayMod.LUNAR_UI;
        }
        original.call(instance, identifier);
    }
}
