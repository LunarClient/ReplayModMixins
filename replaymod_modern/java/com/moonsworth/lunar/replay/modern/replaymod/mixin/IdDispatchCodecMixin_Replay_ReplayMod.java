package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.google.protobuf.Any;
import com.google.protobuf.InvalidProtocolBufferException;
import com.llamalad7.mixinextras.sugar.Local;
import com.moonsworth.lunar.client.assets.AssetsClient;
import com.moonsworth.lunar.client.assets.AssetsClientManager;
import com.moonsworth.lunar.client.external.replay.ReplayModLink;
import com.moonsworth.lunar.client.management.Managers;
import com.moonsworth.lunar.ichor.annotation.On;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.IdDispatchCodec;
import net.minecraft.network.codec.StreamCodec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.ByteBuffer;

import static com.moonsworth.lunar.on.MC.*;

/** Plays Lunar's packets (id -2) from a replay into the assets client, and hands on null in place of the packet. */
@On(min = v1_20_6)
@Mixin(IdDispatchCodec.class)
public abstract class IdDispatchCodecMixin_Replay_ReplayMod<B extends ByteBuf, V, T> implements StreamCodec<B, V> {

    @Inject(
            method = "decode(Lio/netty/buffer/ByteBuf;)Ljava/lang/Object;",
            at = @At(value = "NEW", target = "Lio/netty/handler/codec/DecoderException;", ordinal = 0),
            cancellable = true
    )
    private void lunar$replaymod$decodeProtobufPackets(B buffer, CallbackInfoReturnable<V> cir,
                                                       @Local int id) throws InvalidProtocolBufferException {
        if (id != ReplayModLink.LUNAR_PACKET_ID) { // Lunar protobuf packet id
            return;
        }
        AssetsClient assets = Managers.getOptManager(AssetsClientManager.class)
                .map(AssetsClientManager::getAssetsClient)
                .orElse(null);
        if (assets == null) {
            return;
        }
        ByteBuffer lunarPacketBuffer = ByteBuffer.allocate(buffer.readableBytes());
        buffer.getBytes(buffer.readerIndex(), lunarPacketBuffer);
        lunarPacketBuffer.flip();
        Any packet = Any.parseFrom(lunarPacketBuffer);
        assets.processAny(packet);
        buffer.readerIndex(buffer.readerIndex() + packet.getSerializedSize());
        cir.setReturnValue(null);
    }
}
