package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.client.external.replay.ReplayModLink;
import com.replaymod.core.KeyBindingRegistry;
import com.replaymod.core.ReplayMod;
import com.replaymod.recording.ReplayModRecording;
import com.replaymod.recording.packet.PacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import static com.moonsworth.lunar.on.MC.*;

@Mixin(ReplayModRecording.class)
public abstract class ReplayModRecordingMixin_Replay_ReplayMod {

    /**
     * @author Tre - Was too lazy to inject into runnable.
     */
    @Overwrite
    public void registerKeyBindings(KeyBindingRegistry registry) {
        // SDL_SCANCODE_M (16) on 26.3+, GLFW_KEY_M (77) on <= 26.2.
        registry.registerKeyBinding("replaymod.input.marker", CURRENT >= v26_3 ? 16 : 77, () -> {
            PacketListener packetListener = ReplayModRecording.instance.getConnectionEventHandler().getPacketListener();
            if (packetListener != null && ReplayModLink.get().map(ReplayModLink::isRecording).orElse(true)) {
                packetListener.addMarker(null);
                ReplayMod.instance.printInfoToChat("replaymod.chat.addedmarker");
            }

        }, false);
    }
}
