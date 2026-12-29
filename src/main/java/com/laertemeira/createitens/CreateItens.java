package com.laertemeira.createitens;

import com.laertemeira.createitens.events.CreatedItemEvents;
import com.laertemeira.createitens.network.ModNetwork;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CreateItens.MOD_ID)
public final class CreateItens {
    public static final String MOD_ID = "create_itens";

    public CreateItens() {
        ModItems.ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModNetwork.register();
        MinecraftForge.EVENT_BUS.addListener(CreatedItemEvents::onBreak);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::addCreativeTabItems);
    }

    private void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.DESIGNER_KIT.get());
            event.accept(ModItems.CREATED_PICKAXE.get());
            event.accept(ModItems.CREATED_AXE.get());
            event.accept(ModItems.CREATED_SHOVEL.get());
            event.accept(ModItems.CREATED_HOE.get());
            event.accept(ModItems.CREATED_SWORD.get());
        }
    }
}
