package com.laertemeira.createitens.item;

import net.minecraft.util.RandomSource;

import java.util.Optional;

public final class RarityWheel {
    public enum Color {
        RED("red", 6, 1),
        ORANGE("orange", 7, 2),
        AMBER("amber", 0, 3),
        YELLOW("yellow", 1, 4),
        LIME("lime", 2, 5),
        GREEN("green", 3, 6),
        BLUE("blue", 4, 7),
        PURPLE("purple", 5, 8);

        private final String id;
        private final int sectorIndex;
        private final int baseRarity;

        Color(String id, int sectorIndex, int baseRarity) {
            this.id = id;
            this.sectorIndex = sectorIndex;
            this.baseRarity = baseRarity;
        }

        public String getId() {
            return id;
        }

        public int getSectorIndex() {
            return sectorIndex;
        }

        public int getBaseRarity() {
            return baseRarity;
        }

        public static Optional<Color> byId(String id) {
            for (Color color : values()) {
                if (color.id.equals(id)) {
                    return Optional.of(color);
                }
            }
            return Optional.empty();
        }
    }

    public record Roll(Color color, int rarity) {
    }

    private RarityWheel() {
    }

    public static Roll roll(RandomSource random) {
        Color color = Color.values()[random.nextInt(Color.values().length)];
        if (color != Color.PURPLE) {
            return new Roll(color, color.getBaseRarity());
        }
        int roll = random.nextInt(100);
        int rarity = roll < 60 ? 8 : roll < 85 ? 9 : 10;
        return new Roll(color, rarity);
    }

    public static float sectorCenter(Color color) {
        return color.getSectorIndex() * 45.0F + 22.5F;
    }
}
