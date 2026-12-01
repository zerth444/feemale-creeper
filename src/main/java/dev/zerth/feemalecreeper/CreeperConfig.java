package dev.zerth.feemalecreeper;

import net.minecraftforge.common.ForgeConfigSpec;

final class CreeperConfig {
    static final float DEFAULT_SCALE = 0.90F;
    static final ForgeConfigSpec SPEC;
    static final ForgeConfigSpec.BooleanValue NATURAL_SPAWNING;
    static final ForgeConfigSpec.IntValue SPAWN_WEIGHT;
    static final ForgeConfigSpec.IntValue MIN_GROUP_SIZE;
    static final ForgeConfigSpec.IntValue MAX_GROUP_SIZE;
    static final ForgeConfigSpec.DoubleValue MAX_HEALTH;
    static final ForgeConfigSpec.DoubleValue BODY_SCALE;
    static final ForgeConfigSpec.DoubleValue EXPLOSION_POWER;
    static final ForgeConfigSpec.DoubleValue POPPY_CHANCE;

    static {
        var builder = new ForgeConfigSpec.Builder();

        builder.push("spawning");
        NATURAL_SPAWNING = builder.comment("Allow natural spawning in the Overworld.")
                .define("enabled", true);
        SPAWN_WEIGHT = builder.comment("Spawn selection weight. A typical Overworld enderman has weight 10.")
                .defineInRange("weight", 12, 1, 1000);
        MIN_GROUP_SIZE = builder.comment("Minimum natural spawn group size.")
                .defineInRange("minGroupSize", 1, 1, 4);
        MAX_GROUP_SIZE = builder.comment("Maximum natural spawn group size. Values below the minimum use the minimum.")
                .defineInRange("maxGroupSize", 4, 1, 4);
        builder.pop();

        builder.push("creeper");
        MAX_HEALTH = builder.comment("Maximum health for newly created creepers. Two health points equal one heart.")
                .defineInRange("maxHealth", 16.0, 1.0, 1024.0);
        BODY_SCALE = builder.comment("Model and hitbox size relative to a vanilla creeper.")
                .defineInRange("scale", 0.90, 0.25, 2.0);
        EXPLOSION_POWER = builder.comment("Uncharged explosion power. Vanilla is 3.0. Charged creepers use double this value.")
                .defineInRange("explosionPower", 2.5, 0.1, 16.0);
        POPPY_CHANCE = builder.comment("Chance to drop a poppy on death, from 0.0 to 1.0.")
                .defineInRange("poppyChance", 0.5, 0.0, 1.0);
        builder.pop();

        SPEC = builder.build();
    }

    private CreeperConfig() {}
}
