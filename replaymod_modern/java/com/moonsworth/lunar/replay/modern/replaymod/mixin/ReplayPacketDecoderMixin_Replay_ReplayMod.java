package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.google.protobuf.Any;
import com.llamalad7.mixinextras.sugar.Local;
import com.moonsworth.ichor.merge.replaymod.Replaymod;
import com.moonsworth.lunar.client.assets.AssetsClientManager;
import com.moonsworth.lunar.client.external.replay.ReplayModLink;
import com.moonsworth.lunar.client.management.Managers;
import com.moonsworth.lunar.ichor.annotation.On;
import com.replaymod.replay.ReplayModReplay;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.embedded.EmbeddedChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import static com.moonsworth.lunar.on.MC.v1_16_5;

@On(v1_16_5)
@On(min = Replaymod.v2_6_20)
@Mixin(targets = "net.minecraft.network.PacketDecoder")
public abstract class ReplayPacketDecoderMixin_Replay_ReplayMod {

    @Inject(
            method = "decode",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/ConnectionProtocol;createPacket(" +
                            "Lnet/minecraft/network/protocol/PacketFlow;I)Lnet/minecraft/network/protocol/Packet;"
            ),
            cancellable = true
    )
    private void lunar$replaymod$decodeLunarPacket$v1_16_5(ChannelHandlerContext context, ByteBuf in,
                                                         List<Object> out, CallbackInfo ci, @Local int id) {
        if (id != ReplayModLink.LUNAR_PACKET_ID || !(context.channel() instanceof EmbeddedChannel)
                || ReplayModReplay.instance.getReplayHandler() == null) {
            return;
        }
        Managers.getOptManager(AssetsClientManager.class)
                .map(AssetsClientManager::getAssetsClient)
                .ifPresent(assets -> {
                    try {
                        assets.processAny(Any.parseFrom(in.nioBuffer()));
                    } catch (Exception ignored) {}
                });
        in.skipBytes(in.readableBytes());
        ci.cancel();
    }
}
