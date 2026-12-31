package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.ichor.merge.replaymod.Replaymod;
import com.moonsworth.lunar.ichor.annotation.On;
import com.replaymod.recording.handler.RecordingEventHandler;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import static com.moonsworth.lunar.on.MC.*;

/**
 * ReplayMod's own mixin on the client level implements RecordingEventSender and leaves its two methods to the level
 * renderer's mixin, which Mixin's interface check (on in the integration tests) reports as missing. The level never
 * answers them: ReplayMod asks the renderer. ReplayMod 2.6.27 removed the interface, so ClientLevel would fail to load.
 */
@On(max = v26_1_2)
@On(max = Replaymod.v2_6_26)
@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin_Replay_ReplayMod implements RecordingEventHandler.RecordingEventSender {

    @Unique
    private RecordingEventHandler lunar$replaymod$recordingEventHandler;

    @Override
    public void setRecordingEventHandler(RecordingEventHandler recordingEventHandler) {
        this.lunar$replaymod$recordingEventHandler = recordingEventHandler;
    }

    @Override
    public RecordingEventHandler getRecordingEventHandler() {
        return this.lunar$replaymod$recordingEventHandler;
    }
}
