package com.laertemeira.createitens.client;

import com.laertemeira.createitens.item.BaseType;
import com.laertemeira.createitens.item.Skill;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class SkillMenuScreen extends Screen {
    private static final int ROW_HEIGHT = 28;

    private final BaseType type;
    private final int[] pixels;
    private final int rarity;
    private Skill selectedSkill;
    private int scrollOffset;
    private int listX;
    private int listY;
    private int listWidth;
    private int visibleRows;
    private Button confirmButton;

    public SkillMenuScreen(BaseType type, int[] pixels, int rarity) {
        super(Component.translatable("screen.create_itens.skills"));
        this.type = type;
        this.pixels = pixels;
        this.rarity = rarity;
    }

    @Override
    protected void init() {
        listX = 20;
        listY = 64;
        listWidth = width - 40;
        visibleRows = Math.max(3, (height - 150) / ROW_HEIGHT);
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
        Skill[] skills = Skill.values();
        for (int row = 0; row < visibleRows; row++) {
            int index = scrollOffset + row;
            if (index >= skills.length) {
                break;
            }
            Skill skill = skills[index];
            boolean available = skill.isAvailableFor(type, rarity);
            int y = listY + row * ROW_HEIGHT;
            int background = selectedSkill == skill ? 0xFF806000 : available ? 0xFF204020 : 0xFF302020;
            graphics.fill(listX, y, listX + listWidth, y + ROW_HEIGHT - 2, background);
            graphics.renderOutline(listX, y, listWidth, ROW_HEIGHT - 2, selectedSkill == skill ? 0xFFFFFFFF : 0xFF666666);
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
                            "skill.create_itens.requirement",
                            skill.getMinRarity(),
                            skill.getLevel(),
                            skill.getAllowedTypesLabel()
                    ),
                    listX + 6,
                    y + 15,
                    available ? 0xAAAAAA : 0x666666,
                    false
            );
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= listX && mouseX < listX + listWidth) {
            int row = (int) ((mouseY - listY) / ROW_HEIGHT);
            int index = scrollOffset + row;
            if (row >= 0 && row < visibleRows && index >= 0 && index < Skill.values().length) {
                Skill skill = Skill.values()[index];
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
        int maxOffset = Math.max(0, Skill.values().length - visibleRows);
        scrollOffset = Mth.clamp(scrollOffset - (int) Math.signum(delta), 0, maxOffset);
        return true;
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
}
