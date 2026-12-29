package com.laertemeira.createitens.client;

import com.laertemeira.createitens.item.BaseType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;

public class DesignerScreen extends Screen {
    private static final int SIZE = 16;
    private static final ResourceLocation ERASER_TEXTURE = ResourceLocation.fromNamespaceAndPath("create_itens", "textures/gui/eraser.png");
    private static final int[] PALETTE = {
            0x00000000, 0xFF000000, 0xFFFFFFFF, 0xFFE74C3C, 0xFFE67E22,
            0xFFF1C40F, 0xFF2ECC71, 0xFF3498DB, 0xFF9B59B6, 0xFF7F8C8D
    };

    private final int[] pixels = new int[SIZE * SIZE];
    private BaseType type = BaseType.PICKAXE;
    private int selectedColor = PALETTE[1];
    private boolean painting;
    private boolean erasing;
    private ImageButton eraserButton;
    private int gridX;
    private int gridY;
    private int cellSize;
    private int paletteX;
    private int paletteY;

    public DesignerScreen() {
        super(Component.translatable("screen.create_itens.designer"));
    }

    @Override
    protected void init() {
        int available = Math.max(128, Math.min(256, height - 190));
        cellSize = Math.max(8, Math.min(16, available / SIZE));
        int gridSize = cellSize * SIZE;
        gridX = (width - gridSize) / 2;
        gridY = 96;
        paletteX = (width - PALETTE.length * 18) / 2;
        paletteY = 70;

        addRenderableWidget(Button.builder(typeName(), button -> {
                    type = BaseType.values()[(type.ordinal() + 1) % BaseType.values().length];
                    button.setMessage(typeName());
                })
                .bounds(width / 2 - 100, 26, 200, 20)
                .build());
        addRenderableWidget(Button.builder(Component.translatable("button.create_itens.color_picker"), button -> openColorPicker())
                .bounds(width / 2 - 100, 48, 200, 16)
                .build());
        eraserButton = new ImageButton(
                paletteX - 26,
                paletteY,
                20,
                20,
                0,
                0,
                0,
                ERASER_TEXTURE,
                20,
                20,
                button -> erasing = !erasing,
                Component.translatable("button.create_itens.eraser")
        );
        addRenderableWidget(eraserButton);
        addRenderableWidget(Button.builder(Component.translatable("button.create_itens.create"), button -> create())
                .bounds(width / 2 - 150, gridY + gridSize + 8, 145, 20)
                .build());
        addRenderableWidget(Button.builder(Component.translatable("button.create_itens.clear"), button -> Arrays.fill(pixels, 0))
                .bounds(width / 2 + 5, gridY + gridSize + 8, 145, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 8, 0xFFFFFF);
        drawPalette(graphics);
        drawGrid(graphics, mouseX, mouseY);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (erasing && eraserButton != null) {
            graphics.renderOutline(
                    eraserButton.getX() - 1,
                    eraserButton.getY() - 1,
                    eraserButton.getWidth() + 2,
                    eraserButton.getHeight() + 2,
                    0xFFFF00
            );
        }
        graphics.drawCenteredString(
                font,
                Component.translatable("screen.create_itens.hint"),
                width / 2,
                gridY + cellSize * SIZE + 34,
                0xA0A0A0
        );
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int paletteIndex = paletteIndex(mouseX, mouseY);
            if (paletteIndex >= 0) {
                if (paletteIndex == 0) {
                    erasing = true;
                } else {
                    erasing = false;
                    selectedColor = PALETTE[paletteIndex];
                }
                return true;
            }
            if (isInGrid(mouseX, mouseY)) {
                paint(mouseX, mouseY);
                painting = true;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (painting && button == 0 && isInGrid(mouseX, mouseY)) {
            paint(mouseX, mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        painting = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private Component typeName() {
        return Component.translatable("screen.create_itens.type", type.getDisplayName());
    }

    private void openColorPicker() {
        if (minecraft != null) {
            minecraft.setScreen(new ColorPickerScreen(selectedColor, this, color -> {
                selectedColor = color;
                erasing = false;
            }));
        }
    }

    private void create() {
        CreatedItemClient.startCreation(type, pixels);
        if (minecraft != null) {
            minecraft.setScreen(null);
        }
    }

    private void drawPalette(GuiGraphics graphics) {
        for (int index = 0; index < PALETTE.length; index++) {
            int x = paletteX + index * 18;
            int color = PALETTE[index] == 0 ? 0xFF404040 : PALETTE[index];
            graphics.fill(x, paletteY, x + 16, paletteY + 16, color);
            if (!erasing && PALETTE[index] == selectedColor) {
                graphics.renderOutline(x - 1, paletteY - 1, 18, 18, 0xFFFFFFFF);
            }
        }
    }

    private void drawGrid(GuiGraphics graphics, int mouseX, int mouseY) {
        int gridSize = cellSize * SIZE;
        graphics.fill(gridX, gridY, gridX + gridSize, gridY + gridSize, 0xFF202020);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int color = pixels[y * SIZE + x];
                if (color != 0) {
                    graphics.fill(
                            gridX + x * cellSize,
                            gridY + y * cellSize,
                            gridX + (x + 1) * cellSize,
                            gridY + (y + 1) * cellSize,
                            color
                    );
                }
            }
        }
        for (int index = 0; index <= SIZE; index++) {
            int line = gridX + index * cellSize;
            graphics.vLine(line, gridY, gridY + gridSize, 0x40FFFFFF);
            line = gridY + index * cellSize;
            graphics.hLine(gridX, line, gridX + gridSize, 0x40FFFFFF);
        }
        if (isInGrid(mouseX, mouseY)) {
            int x = (int) ((mouseX - gridX) / cellSize);
            int y = (int) ((mouseY - gridY) / cellSize);
            graphics.renderOutline(
                    gridX + x * cellSize,
                    gridY + y * cellSize,
                    cellSize,
                    cellSize,
                    0xFFFFFFFF
            );
        }
    }

    private int paletteIndex(double mouseX, double mouseY) {
        if (mouseY < paletteY || mouseY >= paletteY + 16) {
            return -1;
        }
        int index = (int) ((mouseX - paletteX) / 18);
        return index >= 0 && index < PALETTE.length ? index : -1;
    }

    private boolean isInGrid(double mouseX, double mouseY) {
        int gridSize = cellSize * SIZE;
        return mouseX >= gridX && mouseX < gridX + gridSize && mouseY >= gridY && mouseY < gridY + gridSize;
    }

    private void paint(double mouseX, double mouseY) {
        int x = (int) ((mouseX - gridX) / cellSize);
        int y = (int) ((mouseY - gridY) / cellSize);
        pixels[y * SIZE + x] = erasing ? 0 : selectedColor;
    }
}
