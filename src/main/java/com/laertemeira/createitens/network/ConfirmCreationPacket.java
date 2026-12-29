package com.laertemeira.createitens.network;

import com.laertemeira.createitens.item.CreatedItemData;
import com.laertemeira.createitens.item.Skill;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record ConfirmCreationPacket(String skillId) {
    public ConfirmCreationPacket(FriendlyByteBuf buffer) {
        this(buffer.readUtf(64));
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUtf(skillId);
    }

    public static void handle(ConfirmCreationPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            CreationManager.PendingCreation pending = CreationManager.get(player);
            if (pending == null) {
                player.displayClientMessage(Component.translatable("message.create_itens.creation_expired"), true);
                return;
            }
            Skill skill = Skill.byId(packet.skillId).orElse(null);
            if (skill == null || !skill.isAvailableFor(pending.type(), pending.rarity())) {
                player.displayClientMessage(Component.translatable("message.create_itens.invalid_skill"), true);
                return;
            }
            ItemStack stack = CreatedItemData.create(
                    pending.type(),
                    pending.pixels(),
                    pending.rarity(),
                    UUID.randomUUID(),
                    skill
            );
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
            CreationManager.remove(player);
            player.displayClientMessage(
                    Component.translatable(
                            "message.create_itens.created_with_skill",
                            pending.type().getDisplayName(),
                            pending.rarity(),
                            skill.getDisplayName()
                    ),
                    true
            );
        });
        context.setPacketHandled(true);
    }
}
