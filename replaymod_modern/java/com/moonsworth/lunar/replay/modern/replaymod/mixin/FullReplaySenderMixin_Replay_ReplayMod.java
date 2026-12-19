package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.google.protobuf.Any;
import com.moonsworth.ichor.merge.replaymod.Replaymod;
import com.moonsworth.lunar.client.assets.AssetsClientManager;
import com.moonsworth.lunar.client.external.replay.ReplayModLink;
import com.moonsworth.lunar.client.management.Managers;
import com.moonsworth.lunar.ichor.annotation.On;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.nio.ByteBuffer;

import static com.moonsworth.lunar.on.MC.*;

/**
 * Plays Lunar's packets (id -2) from a replay into the assets client. ReplayMod decodes packets itself up to 1.20.1;
 * from 1.20.2 they go through Minecraft's decoder, see PacketDecoderMixin_Replay_ReplayMod. ReplayMod 2.6.16 and
 * later have no deserializePacket on the lines before 1.20.2.
 */
@On(max = v1_20_1)
@On(max = Replaymod.v2_6_14)
@Mixin(targets = "com.replaymod.replay.FullReplaySender")
public abstract class FullReplaySenderMixin_Replay_ReplayMod {

    @On(max = v1_16_5)
    @Inject(
            method = "deserializePacket",
            locals = LocalCapture.CAPTURE_FAILHARD,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/ConnectionProtocol;createPacket(" +
                            "Lnet/minecraft/network/protocol/PacketFlow;I)Lnet/minecraft/network/protocol/Packet;",
                    shift = At.Shift.BEFORE
            ),
            cancellable = true
    )
    private void lunar$replaymod$deserializePacket$v1_16_5(byte[] bytes, CallbackInfoReturnable<Packet<?>> cir,
                                                           ByteBuf bb, FriendlyByteBuf pb, int id) {
        lunar$replaymod$readLunarPacket(cir, pb, id);
    }

    @On(min = v1_17_1)
    @Inject(
            method = "deserializePacket",
            locals = LocalCapture.CAPTURE_FAILHARD,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/ConnectionProtocol;createPacket(" +
                            "Lnet/minecraft/network/protocol/PacketFlow;ILnet/minecraft/network/FriendlyByteBuf;" +
                            ")Lnet/minecraft/network/protocol/Packet;",
                    shift = At.Shift.BEFORE
            ),
            cancellable = true
    )
    private void lunar$replaymod$deserializePacket$v1_17_1(byte[] bytes, CallbackInfoReturnable<Packet<?>> cir,
                                                           ByteBuf bb, FriendlyByteBuf pb, int id) {
        lunar$replaymod$readLunarPacket(cir, pb, id);
    }

    private static void lunar$replaymod$readLunarPacket(CallbackInfoReturnable<Packet<?>> cir, FriendlyByteBuf pb,
                                                        int id) {
        if (id != ReplayModLink.LUNAR_PACKET_ID) { // Lunar protobuf packet id
            return;
        }
        Managers.getOptManager(AssetsClientManager.class)
                .map(AssetsClientManager::getAssetsClient)
                .ifPresent(assets -> {
                    try {
                        ByteBuffer buffer = ByteBuffer.allocate(pb.readableBytes());
                        pb.getBytes(pb.readerIndex(), buffer);
                        buffer.flip();
                        Any packet = Any.parseFrom(buffer);
                        assets.processAny(packet);
                    } catch (Exception ignored) {}
                });
        cir.setReturnValue(null);
    }
}
