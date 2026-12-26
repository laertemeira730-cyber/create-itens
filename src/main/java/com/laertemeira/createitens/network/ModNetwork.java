package com.laertemeira.createitens.network;

import com.laertemeira.createitens.CreateItens;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(CreateItens.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.messageBuilder(CreateItemPacket.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CreateItemPacket::encode)
                .decoder(CreateItemPacket::new)
                .consumerMainThread(CreateItemPacket::handle)
                .add();
    }
}
