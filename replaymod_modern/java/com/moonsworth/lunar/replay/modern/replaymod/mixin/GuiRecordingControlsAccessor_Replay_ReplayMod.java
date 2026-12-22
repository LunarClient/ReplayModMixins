package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.replaymod.recording.gui.GuiRecordingControls;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiRecordingControls.class)
public interface GuiRecordingControlsAccessor_Replay_ReplayMod {

    @Accessor("paused")
    void lunar$replaymod$setPaused(boolean paused);

    @Accessor("stopped")
    void lunar$replaymod$setStopped(boolean stopped);

    @Invoker("updateState")
    void lunar$replaymod$updateState();
}
