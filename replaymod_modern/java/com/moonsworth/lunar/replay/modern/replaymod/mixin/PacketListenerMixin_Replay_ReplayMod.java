package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moonsworth.ichor.merge.replaymod.Replaymod;
import com.moonsworth.lunar.client.external.replay.ReplayModLink;
import com.moonsworth.lunar.client.logger.Logger;
import com.moonsworth.lunar.ichor.annotation.On;
import com.moonsworth.lunar.replay.modern.replaymod.ReplayModPacket;
import com.moonsworth.lunar.replay.modern.replaymod.ReplayModRuntimeState;
import com.replaymod.core.versions.MCVer;
import com.replaymod.editor.gui.MarkerProcessor;
import com.replaymod.recording.packet.PacketListener;
import com.replaymod.replaystudio.PacketData;
import com.replaymod.replaystudio.protocol.Packet;
import io.netty.buffer.Unpooled;
import net.minecraft.network.ConnectionProtocol;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.moonsworth.lunar.on.MC.*;

/** Lets Lunar's packets (id -2) through ReplayMod's recorder, which would not know how to encode them. */
@Mixin(PacketListener.class)
public abstract class PacketListenerMixin_Replay_ReplayMod {

    @Shadow
    public abstract ConnectionProtocol getConnectionState();

    // ReplayMod made the encoder an instance method in 2.6.16, which its builds for 1.20.1 and older have only from
    // there, and in every 1.20.2 build, so each shape has its own wrap
    @On(max = v1_20_1)
    @On(max = Replaymod.v2_6_14)
    @WrapOperation(
            method = "save(Lnet/minecraft/network/protocol/Packet;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/recording/packet/PacketListener;encodeMcPacket(" +
                            "Lnet/minecraft/network/ConnectionProtocol;Lnet/minecraft/network/protocol/Packet;)" +
                            "Lcom/replaymod/replaystudio/protocol/Packet;"
            )
    )
    private Packet lunar$replaymod$encodeLunarPacket$v1_16_5(ConnectionProtocol protocol,
                                                             net.minecraft.network.protocol.Packet<?> packet,
                                                             Operation original) throws Exception {
        Packet lunarPacket = lunar$replaymod$lunarPacket(packet);
        return lunarPacket != null ? lunarPacket : (Packet) original.call(protocol, packet);
    }

    @On(max = v1_20_1)
    @On(min = Replaymod.v2_6_20)
    @WrapOperation(
            method = "save(Lnet/minecraft/network/protocol/Packet;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/recording/packet/PacketListener;encodeMcPacket(" +
                            "Lnet/minecraft/network/ConnectionProtocol;Lnet/minecraft/network/protocol/Packet;)" +
                            "Lcom/replaymod/replaystudio/protocol/Packet;"
            )
    )
    private Packet lunar$replaymod$encodeLunarPacketOnInstance$v1_16_5(PacketListener instance,
                                                                       ConnectionProtocol protocol,
                                                                       net.minecraft.network.protocol.Packet<?> packet,
                                                                       Operation original) throws Exception {
        Packet lunarPacket = lunar$replaymod$lunarPacket(packet);
        return lunarPacket != null ? lunarPacket : (Packet) original.call(instance, protocol, packet);
    }

    @On(min = v1_20_2)
    @WrapOperation(
            method = "save(Lnet/minecraft/network/protocol/Packet;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/replaymod/recording/packet/PacketListener;encodeMcPacket(" +
                            "Lnet/minecraft/network/ConnectionProtocol;Lnet/minecraft/network/protocol/Packet;)" +
                            "Lcom/replaymod/replaystudio/protocol/Packet;"
            )
    )
    private Packet lunar$replaymod$encodeLunarPacket$v1_20_2(PacketListener instance, ConnectionProtocol protocol,
                                                             net.minecraft.network.protocol.Packet<?> packet,
                                                             Operation original) throws Exception {
        Packet lunarPacket = lunar$replaymod$lunarPacket(packet);
        return lunarPacket != null ? lunarPacket : (Packet) original.call(instance, protocol, packet);
    }

    @WrapOperation(
            method = "save(Lcom/replaymod/replaystudio/protocol/Packet;)V",
            at = @At(value = "NEW", target = "com/replaymod/replaystudio/PacketData")
    )
    private PacketData lunar$replaymod$wrapLunarPacket(long timestamp, Packet packet,
                                                       Operation original) {
        try {
            if (packet.getId() == ReplayModLink.LUNAR_PACKET_ID) {
                return (PacketData) original.call(timestamp, lunar$replaymod$toLunarPacket(packet.getBuf().array()));
            }
        } catch (Exception e) {
            Logger.error("PacketListenerMixin#wrapLunarPacket failed", e);
        }
        return (PacketData) original.call(timestamp, packet);
    }

    @Inject(method = "addMarker(Ljava/lang/String;)V", at = @At("HEAD"))
    private void lunar$replaymod$addMarker(String name, CallbackInfo ci) {
        if (name != null && name.equals(MarkerProcessor.MARKER_NAME_END_CUT)) {
            ReplayModRuntimeState.recordedThisSession = true;
        }
    }

    @Unique
    private Packet lunar$replaymod$lunarPacket(net.minecraft.network.protocol.Packet<?> packet) {
        try {
            if (packet instanceof ReplayModPacket wrapped) {
                return lunar$replaymod$toLunarPacket(wrapped.getAssetPacket().toByteArray());
            }
        } catch (Exception e) {
            Logger.error("PacketListenerMixin#lunarPacket failed", e);
        }
        return null;
    }

    @Unique
    private Packet lunar$replaymod$toLunarPacket(byte[] bytes) {
        return new Packet(
                MCVer.getPacketTypeRegistry(getConnectionState() == ConnectionProtocol.LOGIN),
                ReplayModLink.LUNAR_PACKET_ID,
                Unpooled.wrappedBuffer(bytes)
        );
    }
}
