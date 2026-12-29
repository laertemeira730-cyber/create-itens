package com.laertemeira.createitens.network;

import com.laertemeira.createitens.client.CreatedItemClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record CreationRollPacket(String colorId, int rarity) {
    public CreationRollPacket(FriendlyByteBuf buffer) {
        this(buffer.readUtf(32), buffer.readVarInt());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUtf(colorId);
        buffer.writeVarInt(rarity);
    }

    public static void handle(CreationRollPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> CreatedItemClient.onRoll(packet.colorId, packet.rarity)
        ));
        context.setPacketHandled(true);
    }
}
