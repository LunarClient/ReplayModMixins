package com.moonsworth.lunar.replaymod.v1_16.mixin;

import com.moonsworth.fabric.versioned.ModAvailable;
import com.moonsworth.lunar.client.util.Ref;
import com.google.protobuf.Any;
import com.moonsworth.lunar.client.external.replaymod.ReplayModLink;
import com.replaymod.replay.FullReplaySender;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.nio.ByteBuffer;

@Mixin(FullReplaySender.class)
public abstract class FullReplaySenderMixin_v1_16 {

    /// ReplayMod 2.6.16 removed deserializePacket, PacketDecoderMixin_v1_16 handles newer versions
    @ModAvailable(value = "replaymod", version = "<1.16.4-2.6.16")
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
    private void ichor$deserializePacket(byte[] bytes, CallbackInfoReturnable<Packet> cir,
                                         ByteBuf  bb, FriendlyByteBuf pb, int id) {
        if (id == ReplayModLink.LUNAR_PACKET_ID) {
            try {
                ByteBuffer buffer = ByteBuffer.allocate(pb.readableBytes());
                pb.getBytes(pb.readerIndex(), buffer);
                buffer.flip();
                Any packet = Any.parseFrom(buffer);
                Ref.client().getAssetsClient().processAny(packet);
                cir.setReturnValue(null);
            } catch (Exception ignored) {}
        }
    }
}
