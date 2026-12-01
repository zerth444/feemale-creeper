package dev.zerth.feemalecreeper;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

final class CreeperSpawns implements BiomeModifier {
    static final Codec<CreeperSpawns> CODEC = Codec.unit(new CreeperSpawns());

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
            spawns.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(
                    FeemaleCreeper.FEMALE_CREEPER.get(), CreeperConfig.SPAWN_WEIGHT.get(), minimum, maximum));
        }
    }

    @Override
    public Codec<CreeperSpawns> codec() {
        return CODEC;
    }
}
