package com.laertemeira.createitens.network;

import com.laertemeira.createitens.item.BaseType;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CreationManager {
    private static final long EXPIRATION_MILLIS = 300_000L;
    private static final Map<UUID, PendingCreation> PENDING = new ConcurrentHashMap<>();

    private CreationManager() {
    }

    public static void put(ServerPlayer player, BaseType type, int[] pixels, int rarity) {
        PENDING.put(player.getUUID(), new PendingCreation(type, pixels.clone(), rarity, System.currentTimeMillis() + EXPIRATION_MILLIS));
    }

    public static PendingCreation get(ServerPlayer player) {
        PendingCreation pending = PENDING.get(player.getUUID());
        if (pending == null) {
            return null;
        }
        if (pending.expiresAt() < System.currentTimeMillis()) {
            PENDING.remove(player.getUUID());
            return null;
        }
        return pending;
    }

    public static void remove(ServerPlayer player) {
        PENDING.remove(player.getUUID());
    }

    public record PendingCreation(BaseType type, int[] pixels, int rarity, long expiresAt) {
    }
}
