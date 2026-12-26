package com.laertemeira.createitens.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.UUID;

public final class CreatedItemData {
    public static final int PIXEL_COUNT = 256;
    private static final String ROOT_TAG = "CreateItens";
    private static final UUID DAMAGE_MODIFIER_ID = UUID.fromString("9b2f3b7a-3f5a-4b7a-9a2f-1a2b3c4d5e6f");
    private static final UUID SPEED_MODIFIER_ID = UUID.fromString("1c2d3e4f-5a6b-4c7d-8e9f-0a1b2c3d4e5f");

    private CreatedItemData() {
    }

    public static ItemStack create(BaseType type, int[] pixels, int rarity, UUID id) {
        if (pixels.length != PIXEL_COUNT) {
            throw new IllegalArgumentException("A texture must contain exactly 256 pixels");
        }
        ItemStack stack = new ItemStack(type.getItem());
        CompoundTag tag = new CompoundTag();
        tag.putString("Type", type.getId());
        tag.putInt("Rarity", Mth.clamp(rarity, 1, 10));
        tag.putIntArray("Pixels", pixels.clone());
        tag.putUUID("Id", id);
        stack.getOrCreateTag().put(ROOT_TAG, tag);
        return stack;
    }

    public static int getRarityValue(ItemStack stack) {
        CompoundTag tag = getDataTag(stack);
        return tag == null ? 1 : Mth.clamp(tag.getInt("Rarity"), 1, 10);
    }

    public static BaseType getBaseType(ItemStack stack) {
        CompoundTag tag = getDataTag(stack);
        if (tag == null) {
            return BaseType.PICKAXE;
        }
        return BaseType.byId(tag.getString("Type")).orElse(BaseType.PICKAXE);
    }

    public static int[] getPixels(ItemStack stack) {
        CompoundTag tag = getDataTag(stack);
        return tag == null ? new int[0] : tag.getIntArray("Pixels");
    }

    public static UUID getId(ItemStack stack) {
        CompoundTag tag = getDataTag(stack);
        return tag != null && tag.hasUUID("Id") ? tag.getUUID("Id") : null;
    }

    public static Rarity getRarity(ItemStack stack) {
        int rarity = getRarityValue(stack);
        if (rarity >= 8) {
            return Rarity.EPIC;
        }
        if (rarity >= 5) {
            return Rarity.RARE;
        }
        if (rarity >= 3) {
            return Rarity.UNCOMMON;
        }
        return Rarity.COMMON;
    }

    public static Multimap<Attribute, AttributeModifier> attributes(
            ItemStack stack,
            EquipmentSlot slot,
            double baseDamage,
            double baseSpeed
    ) {
        Multimap<Attribute, AttributeModifier> modifiers = HashMultimap.create();
        if (slot == EquipmentSlot.MAINHAND) {
            int rarity = getRarityValue(stack);
            modifiers.put(
                    Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(
                            DAMAGE_MODIFIER_ID,
                            "Created item damage",
                            baseDamage + (rarity - 1) * 0.5,
                            AttributeModifier.Operation.ADDITION
                    )
            );
            modifiers.put(
                    Attributes.ATTACK_SPEED,
                    new AttributeModifier(
                            SPEED_MODIFIER_ID,
                            "Created item speed",
                            baseSpeed,
                            AttributeModifier.Operation.ADDITION
                    )
            );
        }
        return modifiers;
    }

    public static float destroySpeed(float baseSpeed, ItemStack stack) {
        if (baseSpeed <= 1.0F) {
            return baseSpeed;
        }
        return baseSpeed * (1.0F + (getRarityValue(stack) - 1) * 0.12F);
    }

    public static int maxDamage(int baseDamage, ItemStack stack) {
        return baseDamage + (getRarityValue(stack) - 1) * 25;
    }

    public static void appendHoverText(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        int rarity = getRarityValue(stack);
        tooltip.add(Component.translatable("tooltip.create_itens.rarity", rarity).withStyle(rarityColor(rarity)));
        tooltip.add(abilityLine("haste", 3, rarity));
        tooltip.add(abilityLine("area", 5, rarity));
        tooltip.add(abilityLine("fire", 7, rarity));
    }

    public static boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        Level level = player.level();
        int rarity = getRarityValue(stack);
        if (level.isClientSide || rarity < 3) {
            return false;
        }
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200, 2));
        if (rarity >= 5 && !player.isShiftKeyDown() && getBaseType(stack) != BaseType.SWORD) {
            breakArea(level, pos, player, level.getBlockState(pos));
        }
        return false;
    }

    public static void hurtEnemy(ItemStack stack, LivingEntity target) {
        if (getRarityValue(stack) >= 7) {
            target.setSecondsOnFire(4);
        }
    }

    private static Component abilityLine(String ability, int requiredRarity, int currentRarity) {
        ChatFormatting formatting = currentRarity >= requiredRarity ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY;
        return Component.translatable("tooltip.create_itens.ability." + ability, requiredRarity).withStyle(formatting);
    }

    private static ChatFormatting rarityColor(int rarity) {
        if (rarity >= 8) {
            return ChatFormatting.LIGHT_PURPLE;
        }
        if (rarity >= 5) {
            return ChatFormatting.AQUA;
        }
        if (rarity >= 3) {
            return ChatFormatting.YELLOW;
        }
        return ChatFormatting.GRAY;
    }

    private static CompoundTag getDataTag(ItemStack stack) {
        return stack.hasTag() ? stack.getTagElement(ROOT_TAG) : null;
    }

    private static void breakArea(Level level, BlockPos origin, Player player, BlockState originalState) {
        Direction.Axis axis = player.getDirection().getAxis();
        for (int first = -1; first <= 2; first++) {
            for (int second = -1; second <= 2; second++) {
                BlockPos target = switch (axis) {
                    case X -> origin.offset(0, first, second);
                    case Y -> origin.offset(first, 0, second);
                    case Z -> origin.offset(first, second, 0);
                };
                if (target.equals(origin)) {
                    continue;
                }
                BlockState targetState = level.getBlockState(target);
                if (!targetState.is(originalState.getBlock()) || targetState.getDestroySpeed(level, target) < 0.0F) {
                    continue;
                }
                level.destroyBlock(target, true, player);
            }
        }
    }
}
