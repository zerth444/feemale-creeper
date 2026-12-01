package dev.zerth.feemalecreeper;

import com.mojang.serialization.Codec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(FeemaleCreeper.MOD_ID)
public final class FeemaleCreeper {
    public static final String MOD_ID = "feemale_creeper";

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    private static final DeferredRegister<Codec<? extends BiomeModifier>> BIOME_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MOD_ID);

    public static final RegistryObject<EntityType<FemaleCreeperEntity>> FEMALE_CREEPER =
            ENTITIES.register("female_creeper", () -> EntityType.Builder
                    .of(FemaleCreeperEntity::new, MobCategory.MONSTER)
                    .sized(EntityType.CREEPER.getWidth() * CreeperConfig.DEFAULT_SCALE,
                            EntityType.CREEPER.getHeight() * CreeperConfig.DEFAULT_SCALE)
                    .clientTrackingRange(EntityType.CREEPER.clientTrackingRange())
                    .updateInterval(EntityType.CREEPER.updateInterval())
                    .build(MOD_ID + ":female_creeper"));

    private static final RegistryObject<Item> SPAWN_EGG = ITEMS.register("female_creeper_spawn_egg",
            () -> new ForgeSpawnEggItem(FEMALE_CREEPER, 0xDA6092, 0x68274B, new Item.Properties()));

    static {
        BIOME_MODIFIERS.register("female_creeper_spawns", () -> CreeperSpawns.CODEC);
    }

    public FeemaleCreeper() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CreeperConfig.SPEC);
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        BIOME_MODIFIERS.register(modBus);
        modBus.addListener(this::registerAttributes);
        modBus.addListener(this::registerSpawnPlacement);
        modBus.addListener(this::addSpawnEgg);
        MinecraftForge.EVENT_BUS.addListener(this::adjustExplosion);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::protectPetAndOwner);
        MinecraftForge.EVENT_BUS.addListener(CreeperSpawns::boostFullMoonSpawns);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(FEMALE_CREEPER.get(), Creeper.createAttributes().build());
    }

    private void registerSpawnPlacement(SpawnPlacementRegisterEvent event) {
        event.register(FEMALE_CREEPER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getLevel().dimension().equals(Level.OVERWORLD)
                        && Creeper.checkMonsterSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private void addSpawnEgg(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.SPAWN_EGGS)) {
            event.getEntries().putAfter(new ItemStack(Items.CREEPER_SPAWN_EGG),
                    new ItemStack(SPAWN_EGG.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }

    private void adjustExplosion(ExplosionEvent.Start event) {
        if (event.getExplosion().getDirectSourceEntity() instanceof FemaleCreeperEntity creeper
                && !creeper.isMiniBlastInProgress()) {
            event.getExplosion().radius = CreeperConfig.EXPLOSION_POWER.get().floatValue()
                    * (creeper.isPowered() ? CreeperConfig.CHARGED_EXPLOSION_MULTIPLIER.get().floatValue() : 1.0F);
        }
    }

    private void protectPetAndOwner(ExplosionEvent.Detonate event) {
        if (event.getExplosion().getDirectSourceEntity() instanceof FemaleCreeperEntity creeper && creeper.isTame()) {
            var ownerId = creeper.getOwnerUUID();
            event.getAffectedEntities().removeIf(entity -> entity == creeper || ownerId.equals(entity.getUUID()));
        }
    }
}
