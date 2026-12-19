package com.moonsworth.lunar.replaymod.forge.v1_12.mixin;

import com.google.protobuf.Any;
import com.moonsworth.lunar.client.assets.AssetsClient;
import com.moonsworth.lunar.client.assets.AssetsClientManager;
import com.moonsworth.lunar.client.external.replay.ReplayModLink;
import com.moonsworth.lunar.client.management.Managers;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.NettyPacketDecoder;
import net.minecraft.network.PacketBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.nio.ByteBuffer;
import java.util.List;

@Mixin(NettyPacketDecoder.class)
public abstract class NettyPacketDecoderMixin_v1_12 {

    @Inject(
            method = "decode",
            locals = LocalCapture.CAPTURE_FAILHARD,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/EnumConnectionState;getPacket(" +
                            "Lnet/minecraft/network/EnumPacketDirection;I)Lnet/minecraft/network/Packet;",
                    shift = At.Shift.BEFORE
            ),
            cancellable = true
    )
    private void ichor$deserializePacket(ChannelHandlerContext context, ByteBuf in, List<Object> out, CallbackInfo ci,
                                         PacketBuffer pb, int id) {
        if (id == ReplayModLink.LUNAR_PACKET_ID) { // Lunar protobuf packet id
            AssetsClient assets = Managers.getOptManager(AssetsClientManager.class)
                    .map(AssetsClientManager::getAssetsClient)
                    .orElse(null);
            if (assets != null) {
                try {
                    ByteBuffer buffer = ByteBuffer.allocate(pb.readableBytes());
                    pb.getBytes(pb.readerIndex(), buffer);
                    buffer.flip();
                    Any packet = Any.parseFrom(buffer);
                    assets.processAny(packet);
                    ci.cancel();
                } catch (Exception ignored) {}
            }
        }
    }
}
