package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.bridge.BridgeManager;
import com.moonsworth.lunar.bridge.util.ResourceLocationBridge;
import com.replaymod.lib.de.johni0702.minecraft.gui.element.AbstractGuiElement;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractGuiElement.class)
public class AbstractGuiElementMixin_Replay_ReplayMod {

    @Mutable
    @Final
    @Shadow
    public static Identifier TEXTURE;

    // Every jGui element draws from this texture sheet, which Lunar's UI replaces with its own. ReplayMod can build its
    // first elements before Lunar's bridge exists on a standalone boot; the next element sets it.
    @Inject(method = "<init>()V", at = @At("TAIL"))
    public void lunar$replaymod$init(CallbackInfo ci) {
        if (BridgeManager.getImplementation() == null) {
            return;
        }
        TEXTURE = (Identifier) (Object) ResourceLocationBridge.create("lunar", "replaymod/gui.png");
    }
}
