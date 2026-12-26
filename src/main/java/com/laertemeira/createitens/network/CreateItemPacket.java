package com.laertemeira.createitens.network;

import com.laertemeira.createitens.ModItems;
import com.laertemeira.createitens.item.BaseType;
import com.laertemeira.createitens.item.CreatedItemData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record CreateItemPacket(String typeId, int[] pixels) {
    public CreateItemPacket(FriendlyByteBuf buffer) {
        this(buffer.readUtf(32), buffer.readVarIntArray(256));
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUtf(typeId);
        buffer.writeVarIntArray(pixels);
    }

    public static void handle(CreateItemPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !isHoldingKit(player)) {
                return;
            }
            BaseType type = BaseType.byId(packet.typeId).orElse(null);
            if (type == null || packet.pixels.length != CreatedItemData.PIXEL_COUNT) {
                return;
            }
            int rarity = player.getRandom().nextInt(10) + 1;
            ItemStack stack = CreatedItemData.create(type, packet.pixels, rarity, UUID.randomUUID());
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
            player.displayClientMessage(
                    Component.translatable("message.create_itens.created", type.getDisplayName(), rarity),
                    true
            );
        });
        context.setPacketHandled(true);
    }

    private static boolean isHoldingKit(ServerPlayer player) {
        return player.getMainHandItem().is(ModItems.DESIGNER_KIT.get())
                || player.getOffhandItem().is(ModItems.DESIGNER_KIT.get());
    }
}
