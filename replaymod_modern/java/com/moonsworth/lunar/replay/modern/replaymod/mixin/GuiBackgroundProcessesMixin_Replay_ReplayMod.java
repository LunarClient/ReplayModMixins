package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.bridge.client.gui.ScreenInjectorBridge;
import com.moonsworth.lunar.client.gui.framework.LCUI;
import com.moonsworth.lunar.client.gui.framework.mainmenu.MainMenuBaseLCUI;
import com.replaymod.core.gui.GuiBackgroundProcesses;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiBackgroundProcesses.class)
public class GuiBackgroundProcessesMixin_Replay_ReplayMod {

    // ReplayMod's background process list stays off Lunar's own screens, except the main menu it belongs on
    @Inject(method = "onGuiInit", at = @At("HEAD"), cancellable = true)
    public void lunar$replaymod$onGuiInit(Screen screen, CallbackInfo ci) {
        if (screen instanceof ScreenInjectorBridge injector && injector.getCustomScreen() instanceof LCUI
                && !(injector.getCustomScreen() instanceof MainMenuBaseLCUI)) {
            ci.cancel();
        }
    }
}
