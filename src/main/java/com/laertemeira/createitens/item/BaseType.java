package com.laertemeira.createitens.item;

import com.laertemeira.createitens.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.Optional;

public enum BaseType {
    PICKAXE("pickaxe"),
    AXE("axe"),
    SHOVEL("shovel"),
    HOE("hoe"),
    SWORD("sword");

    private final String id;

    BaseType(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public Item getItem() {
        return switch (this) {
            case PICKAXE -> ModItems.CREATED_PICKAXE.get();
            case AXE -> ModItems.CREATED_AXE.get();
            case SHOVEL -> ModItems.CREATED_SHOVEL.get();
            case HOE -> ModItems.CREATED_HOE.get();
            case SWORD -> ModItems.CREATED_SWORD.get();
        };
    }

    public Component getDisplayName() {
        return Component.translatable("base_type.create_itens." + id);
    }

    public static Optional<BaseType> byId(String id) {
        for (BaseType type : values()) {
            if (type.id.equals(id)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
