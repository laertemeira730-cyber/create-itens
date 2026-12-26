package com.laertemeira.createitens;

import com.laertemeira.createitens.item.CreatedAxeItem;
import com.laertemeira.createitens.item.CreatedHoeItem;
import com.laertemeira.createitens.item.CreatedPickaxeItem;
import com.laertemeira.createitens.item.CreatedShovelItem;
import com.laertemeira.createitens.item.CreatedSwordItem;
import com.laertemeira.createitens.item.DesignerKitItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreateItens.MOD_ID);

    public static final RegistryObject<CreatedPickaxeItem> CREATED_PICKAXE = ITEMS.register(
            "created_pickaxe", () -> new CreatedPickaxeItem(properties()));
    public static final RegistryObject<CreatedAxeItem> CREATED_AXE = ITEMS.register(
            "created_axe", () -> new CreatedAxeItem(properties()));
    public static final RegistryObject<CreatedShovelItem> CREATED_SHOVEL = ITEMS.register(
            "created_shovel", () -> new CreatedShovelItem(properties()));
    public static final RegistryObject<CreatedHoeItem> CREATED_HOE = ITEMS.register(
            "created_hoe", () -> new CreatedHoeItem(properties()));
    public static final RegistryObject<CreatedSwordItem> CREATED_SWORD = ITEMS.register(
            "created_sword", () -> new CreatedSwordItem(properties()));
    public static final RegistryObject<DesignerKitItem> DESIGNER_KIT = ITEMS.register(
            "designer_kit", () -> new DesignerKitItem(new Item.Properties().stacksTo(1)));

    private ModItems() {
    }

    private static Item.Properties properties() {
        return new Item.Properties().stacksTo(1).durability(Tiers.IRON.getUses());
    }
}
