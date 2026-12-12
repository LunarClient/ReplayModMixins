package com.moonsworth.lunar.replaymod.v1_16.mixin;

import com.google.protobuf.Any;
import com.llamalad7.mixinextras.sugar.Local;
import com.moonsworth.fabric.versioned.ModAvailable;
import com.moonsworth.lunar.client.external.replaymod.ReplayModLink;
import com.moonsworth.lunar.client.util.Ref;
import com.replaymod.replay.ReplayModReplay;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketDecoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;
import java.util.List;

@Mixin(PacketDecoder.class)
public abstract class PacketDecoderMixin_v1_16 {

    /// ReplayMod 2.6.16 sends replay packets through the vanilla decoder instead of FullReplaySender#deserializePacket
    @ModAvailable(value = "replaymod", version = ">=1.16.4-2.6.16")
    @Inject(
            method = "decode",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/ConnectionProtocol;createPacket(" +
                            "Lnet/minecraft/network/protocol/PacketFlow;I)Lnet/minecraft/network/protocol/Packet;",
                    shift = At.Shift.BEFORE
            ),
            cancellable = true
    )
    private void ichor$deserializePacket(ChannelHandlerContext context, ByteBuf in, List<Object> out,
                                         CallbackInfo ci, @Local FriendlyByteBuf pb, @Local int id) {
        // Only replays carry Lunar packets, a server could otherwise send this id
        if (id != ReplayModLink.LUNAR_PACKET_ID || ReplayModReplay.instance.getReplayHandler() == null) {
            return;
        }
        try {
            ByteBuffer buffer = ByteBuffer.allocate(pb.readableBytes());
            pb.getBytes(pb.readerIndex(), buffer);
            buffer.flip();
            Ref.client().getAssetsClient().processAny(Any.parseFrom(buffer));
        } catch (Exception ignored) {}
        pb.skipBytes(pb.readableBytes());
        ci.cancel();
    }
}
