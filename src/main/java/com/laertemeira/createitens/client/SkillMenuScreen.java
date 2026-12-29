package com.laertemeira.createitens.client;

import com.laertemeira.createitens.item.BaseType;
import com.laertemeira.createitens.item.Skill;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.List;

public class SkillMenuScreen extends Screen {
    private static final int ROW_HEIGHT = 28;
    private static final int SCREEN_MARGIN = 20;
    private static final int LIST_TOP = 64;
    private static final int BOTTOM_RESERVED = 48;
    private static final int PANEL_GAP = 12;

    private final BaseType type;
    private final int[] pixels;
    private final int rarity;
    private Skill selectedSkill;
    private int scrollOffset;
    private int listX;
    private int listY;
    private int listWidth;
    private int visibleRows;
    private int detailsX;
    private int detailsY;
    private int detailsWidth;
    private int detailsHeight;
    private Button confirmButton;

    public SkillMenuScreen(BaseType type, int[] pixels, int rarity) {
        super(Component.translatable("screen.create_itens.skills"));
        this.type = type;
        this.pixels = pixels;
        this.rarity = rarity;
    }

    @Override
    protected void init() {
        listX = SCREEN_MARGIN;
        listY = LIST_TOP;
        visibleRows = Math.max(1, (height - listY - 150) / ROW_HEIGHT);
        if (width >= 400) {
            detailsWidth = Math.max(180, Math.min(240, width / 3));
            detailsX = width - SCREEN_MARGIN - detailsWidth;
            listWidth = detailsX - listX - PANEL_GAP;
            detailsY = listY;
            detailsHeight = Math.max(60, height - listY - BOTTOM_RESERVED);
        } else {
            listWidth = width - SCREEN_MARGIN * 2;
            detailsHeight = Math.max(60, Math.min(120, height / 3));
            int listHeight = height - listY - BOTTOM_RESERVED - detailsHeight - PANEL_GAP;
            visibleRows = Math.max(1, listHeight / ROW_HEIGHT);
            detailsX = listX;
            detailsY = listY + visibleRows * ROW_HEIGHT + PANEL_GAP;
            detailsWidth = listWidth;
            detailsHeight = Math.max(60, height - detailsY - BOTTOM_RESERVED);
        }
        confirmButton = Button.builder(Component.translatable("button.create_itens.confirm_skill"), button -> confirm())
                .bounds(width / 2 - 150, height - 32, 145, 20)
                .build();
        confirmButton.active = false;
        addRenderableWidget(confirmButton);
        addRenderableWidget(Button.builder(Component.translatable("button.create_itens.cancel"), button -> onClose())
                .bounds(width / 2 + 5, height - 32, 145, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 10, 0xFFFFFF);
        graphics.drawCenteredString(
                font,
                Component.translatable("screen.create_itens.skill_context", type.getDisplayName(), rarity),
                width / 2,
                30,
                0xFFFF00
        );
        Skill hoveredSkill = skillAt(mouseX, mouseY);
        Skill detailsSkill = hoveredSkill != null ? hoveredSkill : selectedSkill;
        Skill[] skills = Skill.values();
        graphics.enableScissor(listX, listY, listX + listWidth, listY + visibleRows * ROW_HEIGHT);
        for (int row = 0; row < visibleRows; row++) {
            int index = scrollOffset + row;
            if (index >= skills.length) {
                break;
            }
            Skill skill = skills[index];
            boolean available = skill.isAvailableFor(type, rarity);
            boolean hovered = skill == hoveredSkill;
            int y = listY + row * ROW_HEIGHT;
            int background = selectedSkill == skill ? 0xFF806000 : hovered ? 0xFF384840 : available ? 0xFF204020 : 0xFF302020;
            graphics.fill(listX, y, listX + listWidth, y + ROW_HEIGHT - 2, background);
            graphics.renderOutline(listX, y, listWidth, ROW_HEIGHT - 2, selectedSkill == skill ? 0xFFFFFFFF : hovered ? 0xFFAAAAAA : 0xFF666666);
            graphics.drawString(
                    font,
                    skill.getDisplayName(),
                    listX + 6,
                    y + 4,
                    available ? 0xFFFFFF : 0x888888,
                    false
            );
            graphics.drawString(
                    font,
                    Component.translatable(
                            "skill.create_itens.requirement_short",
                            skill.getMinRarity(),
                            skill.getLevel()
                    ),
                    listX + 6,
                    y + 15,
                    available ? 0xAAAAAA : 0x666666,
                    false
            );
        }
        graphics.disableScissor();
        renderDetailsPanel(graphics, detailsSkill);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            Skill skill = skillAt(mouseX, mouseY);
            if (skill != null) {
                if (skill.isAvailableFor(type, rarity)) {
                    selectedSkill = skill;
                    confirmButton.active = true;
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (isInList(mouseX, mouseY)) {
            int maxOffset = Math.max(0, Skill.values().length - visibleRows);
            scrollOffset = Mth.clamp(scrollOffset - (int) Math.signum(delta), 0, maxOffset);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        CreatedItemClient.cancelCreation();
    }

    private void confirm() {
        if (selectedSkill != null) {
            CreatedItemClient.confirmSkill(selectedSkill);
        }
    }

    private Skill skillAt(double mouseX, double mouseY) {
        if (!isInList(mouseX, mouseY)) {
            return null;
        }
        int row = (int) ((mouseY - listY) / ROW_HEIGHT);
        int index = scrollOffset + row;
        if (row < 0 || row >= visibleRows || index < 0 || index >= Skill.values().length) {
            return null;
        }
        return Skill.values()[index];
    }

    private boolean isInList(double mouseX, double mouseY) {
        return mouseX >= listX && mouseX < listX + listWidth
                && mouseY >= listY && mouseY < listY + visibleRows * ROW_HEIGHT;
    }

    private void renderDetailsPanel(GuiGraphics graphics, Skill skill) {
        graphics.fill(detailsX, detailsY, detailsX + detailsWidth, detailsY + detailsHeight, 0xFF181818);
        graphics.renderOutline(detailsX, detailsY, detailsWidth, detailsHeight, 0xFF666666);
        graphics.enableScissor(detailsX, detailsY, detailsX + detailsWidth, detailsY + detailsHeight);
        int textX = detailsX + 8;
        int textWidth = Math.max(1, detailsWidth - 16);
        int y = detailsY + 8;
        graphics.drawString(font, Component.translatable("screen.create_itens.details"), textX, y, 0xFFFF00, false);
        y += 14;
        if (skill == null) {
            drawWrapped(graphics, Component.translatable("screen.create_itens.details_empty"), textX, y, textWidth, 0xAAAAAA);
        } else {
            boolean available = skill.isAvailableFor(type, rarity);
            graphics.drawString(font, skill.getDisplayName(), textX, y, available ? 0xFFFFFF : 0x888888, false);
            y += 12;
            graphics.drawString(
                    font,
                    Component.translatable(available
                            ? "screen.create_itens.details_available"
                            : "screen.create_itens.details_unavailable"),
                    textX,
                    y,
                    available ? 0x55FF55 : 0xFF5555,
                    false
            );
            y += 12;
            y = drawWrapped(
                    graphics,
                    Component.translatable(
                            "skill.create_itens.requirement",
                            skill.getMinRarity(),
                            skill.getLevel(),
                            skill.getAllowedTypesLabel()
                    ),
                    textX,
                    y,
                    textWidth,
                    0xAAAAAA
            );
            y += 4;
            graphics.drawString(font, Component.translatable("screen.create_itens.description"), textX, y, 0xFFFF00, false);
            y += 12;
            drawWrapped(graphics, skill.getDescription(), textX, y, textWidth, 0xFFFFFF);
        }
        graphics.disableScissor();
    }

    private int drawWrapped(
            GuiGraphics graphics,
            Component text,
            int x,
            int y,
            int width,
            int color
    ) {
        List<FormattedCharSequence> lines = font.split(text, width);
        for (FormattedCharSequence line : lines) {
            graphics.drawString(font, line, x, y, color, false);
            y += font.lineHeight;
        }
        return y;
    }
}
