package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.ichor.annotation.On;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import static com.moonsworth.lunar.on.MC.*;

@On(min = v1_20_6, max = v1_21_5)
@Mixin(Screen.class)
public interface ScreenAccessor_Replay_ReplayMod {

    @Invoker("renderMenuBackground")
    void lunar$replaymod$renderMenuBackground(GuiGraphics graphics);
}
