package com.laertemeira.createitens.client;

import com.laertemeira.createitens.item.BaseType;
import com.laertemeira.createitens.item.Skill;
import com.laertemeira.createitens.network.ConfirmCreationPacket;
import com.laertemeira.createitens.network.CreateItemPacket;
import com.laertemeira.createitens.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public final class CreatedItemClient {
    private static BlockEntityWithoutLevelRenderer renderer;
    private static BaseType pendingType;
    private static int[] pendingPixels;

    private CreatedItemClient() {
    }

    public static void register(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    Minecraft minecraft = Minecraft.getInstance();
                    renderer = new CreatedItemRenderer(
                            minecraft.getBlockEntityRenderDispatcher(),
                            minecraft.getEntityModels()
                    );
                }
                return renderer;
            }
        });
    }

    public static void openDesigner() {
        Minecraft.getInstance().setScreen(new DesignerScreen());
    }

    public static void startCreation(BaseType type, int[] pixels) {
        pendingType = type;
        pendingPixels = pixels.clone();
        ModNetwork.CHANNEL.sendToServer(new CreateItemPacket(type.getId(), pendingPixels));
    }

    public static void onRoll(String colorId, int rarity) {
        if (pendingType == null || pendingPixels == null) {
            return;
        }
        Minecraft.getInstance().setScreen(new RarityWheelScreen(colorId, rarity, () -> openSkillMenu(rarity)));
    }

    private static void openSkillMenu(int rarity) {
        if (pendingType == null || pendingPixels == null) {
            return;
        }
        Minecraft.getInstance().setScreen(new SkillMenuScreen(pendingType, pendingPixels, rarity));
    }

    public static void confirmSkill(Skill skill) {
        ModNetwork.CHANNEL.sendToServer(new ConfirmCreationPacket(skill.getId()));
        clearPending();
        Minecraft.getInstance().setScreen(null);
    }

    public static void cancelCreation() {
        clearPending();
        Minecraft.getInstance().setScreen(null);
    }

    private static void clearPending() {
        pendingType = null;
        pendingPixels = null;
    }
}
