package com.laertemeira.createitens.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class CreatedItemData {
    public static final int PIXEL_COUNT = 256;
    private static final String ROOT_TAG = "CreateItens";
    private static final UUID DAMAGE_MODIFIER_ID = UUID.fromString("9b2f3b7a-3f5a-4b7a-9a2f-1a2b3c4d5e6f");
    private static final UUID SPEED_MODIFIER_ID = UUID.fromString("1c2d3e4f-5a6b-4c7d-8e9f-0a1b2c3d4e5f");
    private static final UUID LUCK_MODIFIER_ID = UUID.fromString("6a5b4c3d-2e1f-4a5b-8c7d-9e0f1a2b3c4d");

    private CreatedItemData() {
    }

    public static ItemStack create(BaseType type, int[] pixels, int rarity, UUID id, Skill skill) {
        if (pixels.length != PIXEL_COUNT) {
            throw new IllegalArgumentException("A texture must contain exactly 256 pixels");
        }
        ItemStack stack = new ItemStack(type.getItem());
        CompoundTag tag = new CompoundTag();
        tag.putString("Type", type.getId());
        tag.putInt("Rarity", Mth.clamp(rarity, 1, 10));
        tag.putIntArray("Pixels", pixels.clone());
        tag.putUUID("Id", id);
        tag.putString("Skill", skill.getId());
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

    public static Optional<Skill> getSkill(ItemStack stack) {
        CompoundTag tag = getDataTag(stack);
        return tag == null ? Optional.empty() : Skill.byId(tag.getString("Skill"));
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
        if (slot != EquipmentSlot.MAINHAND) {
            return modifiers;
        }
        int rarity = getRarityValue(stack);
        double damage = baseDamage + (rarity - 1) * 0.5;
        double speed = baseSpeed;
        double luck = 0.0;
        Optional<Skill> selected = getSkill(stack);
        if (selected.isPresent()) {
            Skill skill = selected.get();
            switch (skill.getEffect()) {
                case DAMAGE -> damage += skill.getLevel() * 0.75;
                case ATTACK_SPEED -> speed += skill.getLevel() * 0.15;
                case LUCK -> luck = skill.getLevel() * 0.5 + (rarity - 1) * 0.1;
                default -> {
                }
            }
        }
        modifiers.put(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(DAMAGE_MODIFIER_ID, "Created item damage", damage, AttributeModifier.Operation.ADDITION)
        );
        modifiers.put(
                Attributes.ATTACK_SPEED,
                new AttributeModifier(SPEED_MODIFIER_ID, "Created item speed", speed, AttributeModifier.Operation.ADDITION)
        );
        if (luck > 0.0) {
            modifiers.put(
                    Attributes.LUCK,
                    new AttributeModifier(LUCK_MODIFIER_ID, "Created item luck", luck, AttributeModifier.Operation.ADDITION)
            );
        }
        return modifiers;
    }

    public static float destroySpeed(float baseSpeed, ItemStack stack) {
        if (baseSpeed <= 1.0F) {
            return baseSpeed;
        }
        double skillBonus = getSkill(stack)
                .filter(skill -> skill.getEffect() == Skill.Effect.MINING_SPEED)
                .map(skill -> skill.getLevel() * 0.08)
                .orElse(0.0);
        return baseSpeed * (1.0F + (getRarityValue(stack) - 1) * 0.12F + (float) skillBonus);
    }

    public static int maxDamage(int baseDamage, ItemStack stack) {
        return baseDamage + (getRarityValue(stack) - 1) * 25;
    }

    public static void appendHoverText(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        int rarity = getRarityValue(stack);
        tooltip.add(Component.translatable("tooltip.create_itens.rarity", rarity).withStyle(rarityColor(rarity)));
        getSkill(stack).ifPresent(skill -> {
            tooltip.add(Component.translatable("tooltip.create_itens.selected_skill", skill.getDisplayName()).withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.translatable("tooltip.create_itens.skill_level", skill.getLevel()).withStyle(ChatFormatting.GRAY));
            if (skill.getEffect() == Skill.Effect.ORE_DROPS) {
                tooltip.add(Component.translatable("tooltip.create_itens.ore_bonus").withStyle(ChatFormatting.AQUA));
            }
        });
    }

    public static boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        Level level = player.level();
        if (level.isClientSide) {
            return false;
        }
        Optional<Skill> selected = getSkill(stack);
        if (selected.isEmpty()) {
            return false;
        }
        Skill skill = selected.get();
        int power = power(skill, getRarityValue(stack));
        BlockState originalState = level.getBlockState(pos);
        switch (skill.getEffect()) {
            case HASTE -> player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200, amplifier(power)));
            case SPEED -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, amplifier(power)));
            case RESISTANCE -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, amplifier(power)));
            case AREA_MINING -> breakArea(level, pos, player, originalState, skill.getLevel() >= 2 ? 5 : 4, null);
            case LOGS_AREA -> breakArea(level, pos, player, originalState, skill.getLevel() >= 2 ? 5 : 3, BlockTags.LOGS);
            case CROP_AREA -> breakArea(level, pos, player, originalState, 3, BlockTags.CROPS);
            default -> {
            }
        }
        return false;
    }

    public static void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        Optional<Skill> selected = getSkill(stack);
        if (selected.isEmpty()) {
            return;
        }
        Skill skill = selected.get();
        int power = power(skill, getRarityValue(stack));
        switch (skill.getEffect()) {
            case RESISTANCE -> {
                if (attacker instanceof Player player) {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, amplifier(power)));
                }
            }
            case WEAKNESS -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, amplifier(power)));
            case KNOCKBACK -> target.knockback(
                    0.4 * power,
                    attacker.getX() - target.getX(),
                    attacker.getZ() - target.getZ()
            );
            case FIRE -> target.setSecondsOnFire(2 * power);
            case LIFESTEAL -> {
                if (attacker instanceof Player player) {
                    player.heal(power);
                }
            }
            case LIGHTNING -> strikeLightning(target, power);
            case POISON -> target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, amplifier(power)));
            default -> {
            }
        }
    }

    private static int power(Skill skill, int rarity) {
        return skill.getLevel() + (rarity - 1) / 3;
    }

    private static int amplifier(int power) {
        return Mth.clamp(power - 1, 0, 2);
    }

    private static void strikeLightning(LivingEntity target, int power) {
        if (target.getRandom().nextFloat() > Math.min(0.5F, 0.1F * power) || target.level().isClientSide) {
            return;
        }
        Level level = target.level();
        var lightning = EntityType.LIGHTNING_BOLT.create(level);
        if (lightning != null) {
            lightning.moveTo(target.getX(), target.getY(), target.getZ());
            level.addFreshEntity(lightning);
        }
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

    private static void breakArea(
            Level level,
            BlockPos origin,
            Player player,
            BlockState originalState,
            int size,
            TagKey<Block> tag
    ) {
        if (tag != null && !originalState.is(tag)) {
            return;
        }
        Direction.Axis axis = player.getDirection().getAxis();
        int start = -(size - 1) / 2;
        int end = start + size - 1;
        for (int first = start; first <= end; first++) {
            for (int second = start; second <= end; second++) {
                BlockPos target = switch (axis) {
                    case X -> origin.offset(0, first, second);
                    case Y -> origin.offset(first, 0, second);
                    case Z -> origin.offset(first, second, 0);
                };
                if (target.equals(origin)) {
                    continue;
                }
                BlockState targetState = level.getBlockState(target);
                boolean matches = tag == null ? targetState.is(originalState.getBlock()) : targetState.is(tag);
                if (!matches || targetState.getDestroySpeed(level, target) < 0.0F) {
                    continue;
                }
                level.destroyBlock(target, true, player);
            }
        }
    }
}
