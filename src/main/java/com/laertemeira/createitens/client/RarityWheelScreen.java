package com.laertemeira.createitens.client;

import com.laertemeira.createitens.item.RarityWheel;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class RarityWheelScreen extends Screen {
    private static final ResourceLocation WHEEL = ResourceLocation.fromNamespaceAndPath("create_itens", "textures/gui/rarity_wheel.png");
    private static final ResourceLocation ARROW = ResourceLocation.fromNamespaceAndPath("create_itens", "textures/gui/rarity_arrow.png");
    private static final int DURATION_MILLIS = 2500;

    private final String colorId;
    private final int rarity;
    private final Runnable onFinished;
    private long startTime;
    private float rotation;
    private boolean finished;

    public RarityWheelScreen(String colorId, int rarity, Runnable onFinished) {
        super(Component.translatable("screen.create_itens.rarity_wheel"));
        this.colorId = colorId;
        this.rarity = rarity;
        this.onFinished = onFinished;
    }

    @Override
    protected void init() {
        startTime = Util.getMillis();
        rotation = 0.0F;
        finished = false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 18, 0xFFFFFF);
        float progress = Math.min(1.0F, (Util.getMillis() - startTime) / (float) DURATION_MILLIS);
        float eased = 1.0F - (float) Math.pow(1.0F - progress, 3.0);
        RarityWheel.Color color = RarityWheel.Color.byId(colorId).orElse(RarityWheel.Color.RED);
        float targetRotation = 720.0F - RarityWheel.sectorCenter(color);
        rotation = targetRotation * eased;

        int size = 228;
        int x = (width - size) / 2;
        int y = 70;
        graphics.pose().pushPose();
        graphics.pose().translate(x + size / 2.0F, y + size / 2.0F, 0.0F);
        graphics.pose().mulPose(Axis.ZP.rotationDegrees(rotation));
        graphics.blit(WHEEL, -size / 2, -size / 2, size, size, 0.0F, 0.0F, 76, 76, 76, 76);
        graphics.pose().popPose();

        int arrowX = x + size / 2 - 105;
        int arrowY = y - 60;
        graphics.blit(ARROW, arrowX, arrowY, size, size, 0.0F, 0.0F, 76, 76, 76, 76);
        Component message = progress >= 1.0F
                ? Component.translatable("screen.create_itens.result", rarity)
                : Component.translatable("screen.create_itens.spinning");
        graphics.drawCenteredString(font, message, width / 2, height - 36, 0xFFFF00);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (progress >= 1.0F && !finished) {
            finished = true;
            if (minecraft != null) {
                minecraft.execute(onFinished);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        CreatedItemClient.cancelCreation();
    }
}
