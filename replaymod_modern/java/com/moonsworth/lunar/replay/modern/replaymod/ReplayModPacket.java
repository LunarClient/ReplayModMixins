package com.moonsworth.lunar.replay.modern.replaymod;

import com.google.protobuf.Any;
import com.moonsworth.lunar.bridge.util.ResourceLocationBridge;
import com.moonsworth.lunar.ichor.annotation.On;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.Identifier;

import java.io.IOException;

import static com.moonsworth.lunar.on.MC.*;

/** Carries a Lunar protobuf packet through ReplayMod's recorder, which writes it as packet id -2. */
public class ReplayModPacket implements Packet {

    private final Any assetPacket;

    @On(min = v1_20_5)
    private PacketType type$v1_20_5;

    public ReplayModPacket(Any assetPacket) {
        this.assetPacket = assetPacket;
        if (CURRENT >= v1_20_5) {
            this.type$v1_20_5 = PacketType.newInstance(
                    PacketFlow.CLIENTBOUND,
                    (Identifier) (Object) ResourceLocationBridge.create("lunar", "scuffedreplaymodpacket")
            );
        }
    }

    @On(max = v1_16_5)
    @Override
    public void read$v1_16_1(FriendlyByteBuf buffer) throws IOException {}

    @On(max = v1_20_4)
    @Override
    public void write$v1_16_1(FriendlyByteBuf buffer) {}

    @On(min = v1_20_5)
    @Override
    public PacketType<? extends Packet> type$v1_20_5() {
        return type$v1_20_5;
    }

    @Override
    public void handle(PacketListener listener) {}

    public Any getAssetPacket() {
        return assetPacket;
    }
}
