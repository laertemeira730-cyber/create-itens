package com.laertemeira.createitens.client;

import com.laertemeira.createitens.CreateItens;
import com.laertemeira.createitens.item.CreatedItemData;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class CreatedItemTextures {
    private static final Map<UUID, ResourceLocation> LOCATIONS = new HashMap<>();
    private static final Map<UUID, int[]> CACHED_PIXELS = new HashMap<>();
    private static final Set<ResourceLocation> REGISTERED = new HashSet<>();

    private CreatedItemTextures() {
    }

    public static ResourceLocation get(ItemStack stack) {
        int[] pixels = CreatedItemData.getPixels(stack);
        UUID id = CreatedItemData.getId(stack);
        if (id == null) {
            String key = CreatedItemData.getBaseType(stack).getId() + Arrays.toString(pixels);
            id = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
        }
        ResourceLocation location = LOCATIONS.computeIfAbsent(
                id,
                key -> ResourceLocation.fromNamespaceAndPath(CreateItens.MOD_ID, "created/" + key)
        );
        int[] cached = CACHED_PIXELS.get(id);
        if (cached != null && Arrays.equals(cached, pixels)) {
            return location;
        }
        NativeImage image = new NativeImage(16, 16, false);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                image.setPixelRGBA(x, y, argbToAbgr(pixels[y * 16 + x]));
            }
        }
        if (!REGISTERED.add(location)) {
            return location;
        }
        DynamicTexture texture = new DynamicTexture(image);
        Minecraft.getInstance().getTextureManager().register(location, texture);
        texture.upload();
        CACHED_PIXELS.put(id, pixels.clone());
        return location;
    }

    public static ResourceLocation getFallback(ItemStack stack) {
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        String path = itemId == null ? "created_pickaxe" : itemId.getPath();
        return ResourceLocation.fromNamespaceAndPath(CreateItens.MOD_ID, "item/" + path);
    }

    private static int argbToAbgr(int color) {
        int alpha = (color >>> 24) & 0xFF;
        int red = (color >>> 16) & 0xFF;
        int green = (color >>> 8) & 0xFF;
        int blue = color & 0xFF;
        return (alpha << 24) | (blue << 16) | (green << 8) | red;
    }
}
