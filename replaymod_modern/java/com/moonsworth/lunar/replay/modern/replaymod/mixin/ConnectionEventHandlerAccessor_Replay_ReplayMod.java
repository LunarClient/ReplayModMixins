package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.replaymod.recording.gui.GuiRecordingControls;
import com.replaymod.recording.handler.ConnectionEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ConnectionEventHandler.class)
public interface ConnectionEventHandlerAccessor_Replay_ReplayMod {

    @Accessor("guiControls")
    GuiRecordingControls lunar$replaymod$getGuiControls();
}
