package com.laertemeira.createitens.item;

import com.google.common.collect.Multimap;
import com.laertemeira.createitens.client.CreatedItemClient;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.List;
import java.util.function.Consumer;

public class CreatedPickaxeItem extends PickaxeItem {
    public CreatedPickaxeItem(Properties properties) {
        super(Tiers.IRON, 1, -2.8F, properties);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        return CreatedItemData.attributes(stack, slot, 3.0, -2.8);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return CreatedItemData.destroySpeed(super.getDestroySpeed(stack, state), stack);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return CreatedItemData.maxDamage(super.getMaxDamage(), stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        CreatedItemData.appendHoverText(stack, tooltip, flag);
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        return CreatedItemData.getRarity(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return CreatedItemData.getRarityValue(stack) >= 8;
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        return CreatedItemData.onBlockStartBreak(stack, pos, player);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        CreatedItemData.hurtEnemy(stack, target, attacker);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        CreatedItemClient.register(consumer);
    }
}
