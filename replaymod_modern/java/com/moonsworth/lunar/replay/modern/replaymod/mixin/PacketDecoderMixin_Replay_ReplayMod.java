package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.google.protobuf.Any;
import com.llamalad7.mixinextras.sugar.Local;
import com.moonsworth.lunar.client.assets.AssetsClientManager;
import com.moonsworth.lunar.client.external.replay.ReplayModLink;
import com.moonsworth.lunar.client.management.Managers;
import com.moonsworth.lunar.ichor.annotation.On;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.Attribute;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.nio.ByteBuffer;
import java.util.List;

import static com.moonsworth.lunar.on.MC.*;

/**
 * Plays Lunar's packets (id -2) from a replay into the assets client, from 1.20.2 when ReplayMod sends a replay through
 * Minecraft's decoder. See FullReplaySenderMixin_Replay_ReplayMod for the versions before.
 */
@On(min = v1_20_2)
@Mixin(targets = "net.minecraft.network.PacketDecoder")
public abstract class PacketDecoderMixin_Replay_ReplayMod {

    @On(max = v1_20_4)
    @Inject(
            method = "decode",
            locals = LocalCapture.CAPTURE_FAILHARD,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/ConnectionProtocol$CodecData;createPacket(" +
                            "ILnet/minecraft/network/FriendlyByteBuf;)Lnet/minecraft/network/protocol/Packet;",
                    shift = At.Shift.BEFORE
            ),
            cancellable = true
    )
    private void lunar$replaymod$deserializePacket$v1_20_2(ChannelHandlerContext context, ByteBuf in,
                                                           List<Object> out, CallbackInfo ci, int var4,
                                                           Attribute<?> var5, ConnectionProtocol.CodecData<?> var6,
                                                           FriendlyByteBuf pb, int id) {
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
                        // push the reader index forward by the size of the packet
                        pb.readerIndex(pb.readerIndex() + packet.getSerializedSize());
                    } catch (Exception ignored) {}
                });
    }

    // IdDispatchCodecMixin_Replay_ReplayMod turns a Lunar packet into null, so there is nothing to hand on
    @On(min = v1_20_6)
    @Inject(
            method = "decode",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/protocol/Packet;type()Lnet/minecraft/network/protocol/PacketType;"
            ),
            cancellable = true
    )
    private void lunar$replaymod$ignoreHandledLunarPackets$v1_20_6(ChannelHandlerContext ctx, ByteBuf buf,
                                                                   List<Object> objs, CallbackInfo ci,
                                                                   @Local Packet<?> packet) {
        if (packet == null) {
            ci.cancel();
        }
    }
}
