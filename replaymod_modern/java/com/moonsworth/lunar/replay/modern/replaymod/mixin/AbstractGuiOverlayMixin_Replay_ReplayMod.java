package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.ichor.annotation.On;
import com.moonsworth.lunar.replay.modern.replaymod.ReplayModRuntimeState;
import com.replaymod.lib.de.johni0702.minecraft.gui.container.AbstractGuiOverlay;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import static com.moonsworth.lunar.on.MC.*;

@Mixin(AbstractGuiOverlay.class)
public class AbstractGuiOverlayMixin_Replay_ReplayMod {

    // Lunar hides its brand while one of ReplayMod's input overlays holds a screen
    @On(max = v26_1_2)
    @ModifyArg(
            method = "updateUserInputGui",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"),
            index = 0
    )
    public Screen lunar$replaymod$updateUserInput$v1_16_5(Screen screen) {
        ReplayModRuntimeState.hasInputOverlayOpen = screen != null;
        return screen;
    }

    @On(min = v26_2)
    @ModifyArg(
            method = "updateUserInputGui",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"),
            index = 0
    )
    public Screen lunar$replaymod$updateUserInput$v26_2(Screen screen) {
        ReplayModRuntimeState.hasInputOverlayOpen = screen != null;
        return screen;
    }
}
