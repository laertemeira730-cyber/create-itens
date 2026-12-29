package com.laertemeira.createitens.item;

import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public enum Skill {
    HASTE("haste", 1, 1, Effect.HASTE, BaseType.values()),
    RESISTANCE("resistance", 1, 1, Effect.RESISTANCE, BaseType.values()),
    SWIFTNESS("swiftness", 1, 1, Effect.SPEED, BaseType.values()),
    FORTUNE("fortune", 2, 1, Effect.LUCK, BaseType.PICKAXE, BaseType.SHOVEL),
    EFFICIENCY("efficiency", 2, 1, Effect.MINING_SPEED, BaseType.PICKAXE, BaseType.AXE, BaseType.SHOVEL),
    AREA_MINING("area_mining", 3, 1, Effect.AREA_MINING, BaseType.PICKAXE, BaseType.SHOVEL),
    DEEP_MINING("deep_mining", 5, 2, Effect.AREA_MINING, BaseType.PICKAXE),
    GEM_CUTTER("gem_cutter", 4, 2, Effect.ORE_DROPS, BaseType.PICKAXE),
    WOODCUTTER("woodcutter", 2, 1, Effect.LOGS_AREA, BaseType.AXE),
    TREE_FELLER("tree_feller", 5, 2, Effect.LOGS_AREA, BaseType.AXE),
    SHIELD_BREAK("shield_break", 3, 1, Effect.WEAKNESS, BaseType.AXE, BaseType.SWORD),
    KNOCKBACK("knockback", 2, 1, Effect.KNOCKBACK, BaseType.AXE, BaseType.SWORD),
    FLAME_ASPECT("flame_aspect", 4, 1, Effect.FIRE, BaseType.SWORD),
    LIFESTEAL("lifesteal", 5, 1, Effect.LIFESTEAL, BaseType.SWORD),
    SHARPNESS("sharpness", 2, 1, Effect.DAMAGE, BaseType.SWORD),
    ATTACK_SPEED("attack_speed", 3, 1, Effect.ATTACK_SPEED, BaseType.SWORD),
    CHANNELING("channeling", 6, 2, Effect.LIGHTNING, BaseType.SWORD),
    POISON_BLADE("poison_blade", 3, 1, Effect.POISON, BaseType.SWORD),
    EXPERTISE("expertise", 2, 1, Effect.MINING_SPEED, BaseType.HOE),
    HARVEST("harvest", 3, 1, Effect.CROP_AREA, BaseType.HOE);

    private final String id;
    private final int minRarity;
    private final int level;
    private final Effect effect;
    private final Set<BaseType> allowedTypes;

    Skill(String id, int minRarity, int level, Effect effect, BaseType... allowedTypes) {
        this.id = id;
        this.minRarity = minRarity;
        this.level = level;
        this.effect = effect;
        this.allowedTypes = EnumSet.copyOf(Arrays.asList(allowedTypes));
    }

    public String getId() {
        return id;
    }

    public int getMinRarity() {
        return minRarity;
    }

    public int getLevel() {
        return level;
    }

    public Effect getEffect() {
        return effect;
    }

    public Set<BaseType> getAllowedTypes() {
        return allowedTypes;
    }

    public Component getDisplayName() {
        return Component.translatable("skill.create_itens." + id);
    }

    public Component getDescription() {
        return Component.translatable("skill.create_itens." + id + ".description");
    }

    public String getAllowedTypesLabel() {
        return allowedTypes.stream().map(BaseType::getId).collect(Collectors.joining(", "));
    }

    public boolean isAvailableFor(BaseType type, int rarity) {
        return allowedTypes.contains(type) && minRarity <= rarity;
    }

    public static Optional<Skill> byId(String id) {
        for (Skill skill : values()) {
            if (skill.id.equals(id)) {
                return Optional.of(skill);
            }
        }
        return Optional.empty();
    }

    public enum Effect {
        HASTE,
        SPEED,
        RESISTANCE,
        LUCK,
        ORE_DROPS,
        MINING_SPEED,
        AREA_MINING,
        LOGS_AREA,
        WEAKNESS,
        KNOCKBACK,
        FIRE,
        LIFESTEAL,
        DAMAGE,
        ATTACK_SPEED,
        LIGHTNING,
        POISON,
        CROP_AREA
    }
}
