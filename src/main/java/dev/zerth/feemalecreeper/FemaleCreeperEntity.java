package dev.zerth.feemalecreeper;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class FemaleCreeperEntity extends Creeper {
    private static final EntityDataAccessor<Float> BODY_SCALE =
            SynchedEntityData.defineId(FemaleCreeperEntity.class, EntityDataSerializers.FLOAT);

    public FemaleCreeperEntity(EntityType<? extends Creeper> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            getEntityData().set(BODY_SCALE, CreeperConfig.BODY_SCALE.get().floatValue());
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(CreeperConfig.MAX_HEALTH.get());
            setHealth(getMaxHealth());
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        getEntityData().define(BODY_SCALE, CreeperConfig.DEFAULT_SCALE);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (BODY_SCALE.equals(key)) {
            refreshDimensions();
        }
    }

    public float getBodyScale() {
        return getEntityData() == null ? CreeperConfig.DEFAULT_SCALE : getEntityData().get(BODY_SCALE);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(getBodyScale() / CreeperConfig.DEFAULT_SCALE);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return EntityType.CREEPER.getDefaultLootTable();
    }

    @Override
    protected void dropFromLootTable(DamageSource source, boolean recentlyHitByPlayer) {
        super.dropFromLootTable(source, recentlyHitByPlayer);
        if (getRandom().nextFloat() < CreeperConfig.POPPY_CHANCE.get()) {
            spawnAtLocation(Items.POPPY);
        }
    }
}
