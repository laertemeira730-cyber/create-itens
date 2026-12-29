package com.laertemeira.createitens.events;

import com.laertemeira.createitens.item.BaseType;
import com.laertemeira.createitens.item.CreatedItemData;
import com.laertemeira.createitens.item.Skill;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;

import java.util.List;
import java.util.Optional;

public final class CreatedItemEvents {
    private static final List<Item> BONUS_GEMS = List.of(
            Items.DIAMOND,
            Items.EMERALD,
            Items.REDSTONE,
            Items.AMETHYST_SHARD
    );
    private static final List<TagKey<Block>> ORE_TAGS = List.of(
            BlockTags.COAL_ORES,
            BlockTags.IRON_ORES,
            BlockTags.GOLD_ORES,
            BlockTags.DIAMOND_ORES,
            BlockTags.REDSTONE_ORES,
            BlockTags.LAPIS_ORES,
            BlockTags.EMERALD_ORES,
            BlockTags.COPPER_ORES
    );

    private CreatedItemEvents() {
    }

    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        Player player = event.getPlayer();
        if (player == null || !isOre(event.getState())) {
            return;
        }
        ItemStack stack = findTool(player);
        if (stack.isEmpty() || CreatedItemData.getBaseType(stack) != BaseType.PICKAXE) {
            return;
        }
        Optional<Skill> selected = CreatedItemData.getSkill(stack);
        if (selected.isEmpty() || selected.get().getEffect() != Skill.Effect.ORE_DROPS) {
            return;
        }
        Skill skill = selected.get();
        int power = skill.getLevel() + (CreatedItemData.getRarityValue(stack) - 1) / 3;
        float chance = Math.min(0.35F, 0.05F * power);
        if (player.getRandom().nextFloat() >= chance) {
            return;
        }
        Item bonus = BONUS_GEMS.get(player.getRandom().nextInt(BONUS_GEMS.size()));
        ItemEntity entity = new ItemEntity(
                level,
                event.getPos().getX() + 0.5,
                event.getPos().getY() + 0.5,
                event.getPos().getZ() + 0.5,
                new ItemStack(bonus)
        );
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }

    private static ItemStack findTool(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        if (isGemCutter(mainHand)) {
            return mainHand;
        }
        ItemStack offHand = player.getOffhandItem();
        return isGemCutter(offHand) ? offHand : ItemStack.EMPTY;
    }

    private static boolean isGemCutter(ItemStack stack) {
        return CreatedItemData.getSkill(stack)
                .map(skill -> skill.getEffect() == Skill.Effect.ORE_DROPS)
                .orElse(false);
    }

    private static boolean isOre(BlockState state) {
        for (TagKey<Block> tag : ORE_TAGS) {
            if (state.is(tag)) {
                return true;
            }
        }
        return state.is(Blocks.NETHER_GOLD_ORE)
                || state.is(Blocks.NETHER_QUARTZ_ORE)
                || state.is(Blocks.ANCIENT_DEBRIS);
    }
}
