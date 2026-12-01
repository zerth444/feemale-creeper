package dev.zerth.feemalecreeper;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.event.level.LevelEvent;

import java.util.Map;
import java.util.WeakHashMap;

final class CreeperSpawns implements BiomeModifier {
    static final Codec<CreeperSpawns> CODEC = Codec.unit(new CreeperSpawns());
    private static final TagKey<Biome> FLOWER_BIOMES = TagKey.create(Registries.BIOME,
            new ResourceLocation(FeemaleCreeper.MOD_ID + ":flower_biomes"));
    private static final Map<MobSpawnSettings.SpawnerData, MobSpawnSettings.SpawnerData> FULL_MOON_ENTRIES =
            new WeakHashMap<>();

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD || !biome.is(BiomeTags.IS_OVERWORLD) || !CreeperConfig.NATURAL_SPAWNING.get()) {
            return;
        }

        var spawns = builder.getMobSpawnSettings();
        boolean hasCreepers = spawns.getSpawner(MobCategory.MONSTER).stream()
                .anyMatch(entry -> entry.type == EntityType.CREEPER);
        if (hasCreepers) {
            int minimum = CreeperConfig.MIN_GROUP_SIZE.get();
            int maximum = Math.max(minimum, CreeperConfig.MAX_GROUP_SIZE.get());
            int weight = CreeperConfig.SPAWN_WEIGHT.get();
            if (biome.is(FLOWER_BIOMES)) {
                weight = scaledWeight(weight, CreeperConfig.FLOWER_BIOME_MULTIPLIER.get());
            }
            spawns.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(
                    FeemaleCreeper.FEMALE_CREEPER.get(), weight, minimum, maximum));
        }
    }

    static void boostFullMoonSpawns(LevelEvent.PotentialSpawns event) {
        if (event.getMobCategory() != MobCategory.MONSTER
                || !(event.getLevel() instanceof ServerLevel level)
                || !level.dimension().equals(Level.OVERWORLD)
                || level.getMoonPhase() != 0
                || !CreeperConfig.NATURAL_SPAWNING.get()) {
            return;
        }

        long timeOfDay = Math.floorMod(level.getDayTime(), 24_000L);
        double multiplier = CreeperConfig.FULL_MOON_MULTIPLIER.get();
        if (timeOfDay < 13_000 || timeOfDay >= 23_000 || multiplier == 1.0) {
            return;
        }

        var femaleCreeper = FeemaleCreeper.FEMALE_CREEPER.get();
        var entries = event.getSpawnerDataList().stream().filter(entry -> entry.type == femaleCreeper).toList();
        for (var entry : entries) {
            int weight = scaledWeight(entry.getWeight().asInt(), multiplier);
            if (weight != entry.getWeight().asInt()) {
                event.removeSpawnerData(entry);
                event.addSpawnerData(fullMoonEntry(entry, weight));
            }
        }
    }

    private static synchronized MobSpawnSettings.SpawnerData fullMoonEntry(MobSpawnSettings.SpawnerData entry, int weight) {
        // NaturalSpawner checks that the chosen entry is still in the list before placing the mob.
        return FULL_MOON_ENTRIES.compute(entry, (original, existing) ->
                existing != null && existing.getWeight().asInt() == weight
                        ? existing : new MobSpawnSettings.SpawnerData(original.type, weight, original.minCount, original.maxCount));
    }

    private static int scaledWeight(int weight, double multiplier) {
        return (int) Math.round(weight * multiplier);
    }

    @Override
    public Codec<CreeperSpawns> codec() {
        return CODEC;
    }
}
