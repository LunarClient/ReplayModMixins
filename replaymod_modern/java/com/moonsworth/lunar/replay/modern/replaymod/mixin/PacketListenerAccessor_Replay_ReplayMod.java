package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.replaymod.recording.packet.PacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.nio.file.Path;

@Mixin(PacketListener.class)
public interface PacketListenerAccessor_Replay_ReplayMod {

    @Accessor("outputPath")
    Path lunar$replaymod$getOutputPath();
}
