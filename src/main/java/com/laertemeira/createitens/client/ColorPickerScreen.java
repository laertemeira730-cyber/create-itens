package com.laertemeira.createitens.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;
import java.util.function.IntConsumer;

public class ColorPickerScreen extends Screen {
    private final Screen parent;
    private final IntConsumer onApply;
    private float hue;
    private float saturation;
    private float value;
    private int selectedColor;
    private int wheelX;
    private int wheelY;
    private int wheelSize;
    private int sliderX;
    private int sliderY;
    private int sliderWidth;
    private int sliderHeight;
    private boolean updatingWheel;
    private boolean updatingSlider;
    private ResourceLocation wheelTexture;
    private DynamicTexture wheelDynamicTexture;
    private float cachedValue = -1.0F;

    public ColorPickerScreen(int initialColor, Screen parent, IntConsumer onApply) {
        super(Component.translatable("screen.create_itens.color_picker"));
        this.parent = parent;
        this.onApply = onApply;
        this.selectedColor = initialColor == 0 ? 0xFF000000 : initialColor;
        int rgb = this.selectedColor & 0xFFFFFF;
        this.hue = hue(rgb);
        this.saturation = saturation(rgb);
        this.value = brightness(rgb);
    }

    @Override
    protected void init() {
        wheelSize = Math.max(96, Math.min(200, height - 170));
        wheelX = (width - wheelSize) / 2;
        wheelY = 40;
        sliderX = wheelX;
        sliderY = wheelY + wheelSize + 16;
        sliderWidth = wheelSize;
        sliderHeight = 12;
        addRenderableWidget(Button.builder(Component.translatable("button.create_itens.use_color"), button -> apply())
                .bounds(width / 2 - 150, height - 32, 145, 20)
                .build());
        addRenderableWidget(Button.builder(Component.translatable("button.create_itens.cancel"), button -> onClose())
                .bounds(width / 2 + 5, height - 32, 145, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 10, 0xFFFFFF);
        ensureWheelTexture();
        graphics.blit(
                wheelTexture,
                wheelX,
                wheelY,
                wheelSize,
                wheelSize,
                0.0F,
                0.0F,
                wheelSize,
                wheelSize,
                wheelSize,
                wheelSize
        );
        int centerX = wheelX + wheelSize / 2;
        int centerY = wheelY + wheelSize / 2;
        drawPixelCircle(graphics, centerX, centerY, wheelSize / 2, 0xFFFFFFFF, 2);
        drawSelector(graphics, centerX, centerY);
        drawSlider(graphics);
        graphics.fill(sliderX, sliderY + 20, sliderX + 16, sliderY + 36, selectedColor);
        graphics.drawString(
                font,
                Component.literal(String.format("#%06X", selectedColor & 0xFFFFFF)),
                sliderX + 22,
                sliderY + 22,
                0xFFFFFF,
                false
        );
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (isInWheel(mouseX, mouseY)) {
                updatingWheel = true;
                updateFromWheel(mouseX, mouseY);
                return true;
            }
            if (isInSlider(mouseX, mouseY)) {
                updatingSlider = true;
                updateFromSlider(mouseX);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && updatingWheel) {
            updateFromWheel(mouseX, mouseY);
            return true;
        }
        if (button == 0 && updatingSlider) {
            updateFromSlider(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        updatingWheel = false;
        updatingSlider = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    @Override
    public void removed() {
        if (wheelTexture != null && minecraft != null) {
            minecraft.getTextureManager().release(wheelTexture);
            wheelTexture = null;
            wheelDynamicTexture = null;
        }
    }

    private void apply() {
        onApply.accept(selectedColor);
        onClose();
    }

    private void ensureWheelTexture() {
        if (wheelDynamicTexture != null && cachedValue == value) {
            return;
        }
        NativeImage image = new NativeImage(wheelSize, wheelSize, false);
        int center = wheelSize / 2;
        for (int y = 0; y < wheelSize; y++) {
            for (int x = 0; x < wheelSize; x++) {
                double dx = x - center + 0.5;
                double dy = y - center + 0.5;
                double distance = Math.sqrt(dx * dx + dy * dy) / center;
                if (distance > 1.0) {
                    image.setPixelRGBA(x, y, 0);
                    continue;
                }
                float hue = (float) (Math.atan2(dy, dx) / (2.0 * Math.PI) + 0.5);
                float saturation = (float) Math.min(1.0, distance);
                image.setPixelRGBA(x, y, argbToAbgr(hsvToRgb(hue, saturation, value)));
            }
        }
        if (wheelDynamicTexture == null) {
            wheelTexture = ResourceLocation.fromNamespaceAndPath("create_itens", "color_picker/" + UUID.randomUUID());
            wheelDynamicTexture = new DynamicTexture(image);
            Minecraft.getInstance().getTextureManager().register(wheelTexture, wheelDynamicTexture);
        } else {
            wheelDynamicTexture.getPixels().close();
            wheelDynamicTexture.setPixels(image);
        }
        wheelDynamicTexture.upload();
        cachedValue = value;
    }

    private void drawSelector(GuiGraphics graphics, int centerX, int centerY) {
        double angle = (hue - 0.5) * 2.0 * Math.PI;
        double distance = saturation * (wheelSize / 2.0);
        int x = centerX + (int) Math.round(Math.cos(angle) * distance);
        int y = centerY + (int) Math.round(Math.sin(angle) * distance);
        drawPixelCircle(graphics, x, y, 6, 0xFF000000, 3);
        drawPixelCircle(graphics, x, y, 6, 0xFFFFFFFF, 2);
    }

    private void drawSlider(GuiGraphics graphics) {
        int fullColor = hsvToRgb(hue, saturation, 1.0F);
        for (int x = 0; x < sliderWidth; x++) {
            float progress = sliderWidth <= 1 ? 1.0F : x / (float) (sliderWidth - 1);
            int color = lerpColor(0xFF000000, fullColor, progress);
            graphics.fill(sliderX + x, sliderY, sliderX + x + 1, sliderY + sliderHeight, color);
        }
        int selectorX = sliderX + Math.round(value * sliderWidth);
        int selectorY = sliderY + sliderHeight / 2;
        drawPixelCircle(graphics, selectorX, selectorY, 6, 0xFF000000, 3);
        drawPixelCircle(graphics, selectorX, selectorY, 6, 0xFFFFFFFF, 2);
    }

    private void updateFromWheel(double mouseX, double mouseY) {
        int centerX = wheelX + wheelSize / 2;
        int centerY = wheelY + wheelSize / 2;
        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        double maxDistance = wheelSize / 2.0;
        if (distance > maxDistance) {
            dx *= maxDistance / distance;
            dy *= maxDistance / distance;
            distance = maxDistance;
        }
        hue = (float) (Math.atan2(dy, dx) / (2.0 * Math.PI) + 0.5);
        if (hue < 0.0F) {
            hue += 1.0F;
        }
        saturation = (float) Math.min(1.0, distance / maxDistance);
        selectedColor = hsvToRgb(hue, saturation, value);
    }

    private void updateFromSlider(double mouseX) {
        value = (float) Math.max(0.0, Math.min(1.0, (mouseX - sliderX) / sliderWidth));
        selectedColor = hsvToRgb(hue, saturation, value);
    }

    private boolean isInWheel(double mouseX, double mouseY) {
        int centerX = wheelX + wheelSize / 2;
        int centerY = wheelY + wheelSize / 2;
        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        return dx * dx + dy * dy <= (wheelSize / 2.0) * (wheelSize / 2.0);
    }

    private boolean isInSlider(double mouseX, double mouseY) {
        return mouseX >= sliderX && mouseX <= sliderX + sliderWidth && mouseY >= sliderY && mouseY <= sliderY + sliderHeight;
    }

    private static void drawPixelCircle(GuiGraphics graphics, int centerX, int centerY, int radius, int color, int pixelSize) {
        for (int index = 0; index < 64; index++) {
            double angle = index * 2.0 * Math.PI / 64.0;
            int x = centerX + (int) Math.round(Math.cos(angle) * radius);
            int y = centerY + (int) Math.round(Math.sin(angle) * radius);
            graphics.fill(x - pixelSize / 2, y - pixelSize / 2, x - pixelSize / 2 + pixelSize, y - pixelSize / 2 + pixelSize, color);
        }
    }

    private static int hsvToRgb(float hue, float saturation, float value) {
        float h = (hue - (float) Math.floor(hue)) * 6.0F;
        int sector = (int) Math.floor(h);
        float f = h - sector;
        float p = value * (1.0F - saturation);
        float q = value * (1.0F - saturation * f);
        float t = value * (1.0F - saturation * (1.0F - f));
        float r;
        float g;
        float b;
        switch (sector % 6) {
            case 0 -> {
                r = value;
                g = t;
                b = p;
            }
            case 1 -> {
                r = q;
                g = value;
                b = p;
            }
            case 2 -> {
                r = p;
                g = value;
                b = t;
            }
            case 3 -> {
                r = p;
                g = q;
                b = value;
            }
            case 4 -> {
                r = t;
                g = p;
                b = value;
            }
            default -> {
                r = value;
                g = p;
                b = q;
            }
        }
        int red = Math.round(r * 255.0F);
        int green = Math.round(g * 255.0F);
        int blue = Math.round(b * 255.0F);
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }

    private static int lerpColor(int start, int end, float progress) {
        int alpha = Math.round(((start >>> 24) & 0xFF) + (((end >>> 24) & 0xFF) - ((start >>> 24) & 0xFF)) * progress);
        int red = Math.round(((start >>> 16) & 0xFF) + (((end >>> 16) & 0xFF) - ((start >>> 16) & 0xFF)) * progress);
        int green = Math.round(((start >>> 8) & 0xFF) + (((end >>> 8) & 0xFF) - ((start >>> 8) & 0xFF)) * progress);
        int blue = Math.round((start & 0xFF) + ((end & 0xFF) - (start & 0xFF)) * progress);
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    private static int argbToAbgr(int color) {
        int alpha = (color >>> 24) & 0xFF;
        int red = (color >>> 16) & 0xFF;
        int green = (color >>> 8) & 0xFF;
        int blue = color & 0xFF;
        return (alpha << 24) | (blue << 16) | (green << 8) | red;
    }

    private static float hue(int rgb) {
        float r = ((rgb >>> 16) & 0xFF) / 255.0F;
        float g = ((rgb >>> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float delta = max - min;
        if (delta == 0.0F) {
            return 0.0F;
        }
        float hue;
        if (max == r) {
            hue = ((g - b) / delta) % 6.0F;
        } else if (max == g) {
            hue = (b - r) / delta + 2.0F;
        } else {
            hue = (r - g) / delta + 4.0F;
        }
        hue /= 6.0F;
        return hue < 0.0F ? hue + 1.0F : hue;
    }

    private static float saturation(int rgb) {
        float r = ((rgb >>> 16) & 0xFF) / 255.0F;
        float g = ((rgb >>> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        float max = Math.max(r, Math.max(g, b));
        return max == 0.0F ? 0.0F : (max - Math.min(r, Math.min(g, b))) / max;
    }

    private static float brightness(int rgb) {
        return Math.max(((rgb >>> 16) & 0xFF), Math.max((rgb >>> 8) & 0xFF, rgb & 0xFF)) / 255.0F;
    }
}
