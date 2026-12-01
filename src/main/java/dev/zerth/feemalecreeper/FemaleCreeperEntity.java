package dev.zerth.feemalecreeper;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.Optional;
import java.util.UUID;

public final class FemaleCreeperEntity extends Creeper implements OwnableEntity {
    private static final int MAX_DEFENSIVE_BLASTS = 5;
    private static final int DEFENSIVE_FUSE_TICKS = 30;
    private static final byte TAMING_SMOKE = 6;
    private static final byte TAMING_HEARTS = 7;

    private static final EntityDataAccessor<Float> BODY_SCALE =
            SynchedEntityData.defineId(FemaleCreeperEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(FemaleCreeperEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> STAYING =
            SynchedEntityData.defineId(FemaleCreeperEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DEFENSIVE_FUSE =
            SynchedEntityData.defineId(FemaleCreeperEntity.class, EntityDataSerializers.BOOLEAN);

    private int defensiveBlastsUsed;
    private int defensiveBlastCooldown;
    private LivingEntity defensiveFuseTarget;
    private int defensiveFuseAge;
    private int previousDefensiveFuseAge;
    private boolean miniBlastInProgress;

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
        getEntityData().define(OWNER, Optional.empty());
        getEntityData().define(STAYING, false);
        getEntityData().define(DEFENSIVE_FUSE, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (BODY_SCALE.equals(key)) {
            refreshDimensions();
        }
        if (DEFENSIVE_FUSE.equals(key) && !hasDefensiveFuse()) {
            defensiveFuseAge = 0;
            previousDefensiveFuseAge = 0;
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
    public UUID getOwnerUUID() {
        return getEntityData().get(OWNER).orElse(null);
    }

    public boolean isTame() {
        return getOwnerUUID() != null;
    }

    boolean isStaying() {
        return getEntityData().get(STAYING);
    }

    boolean isMiniBlastInProgress() {
        return miniBlastInProgress;
    }

    boolean hasDefensiveFuse() {
        return getEntityData().get(DEFENSIVE_FUSE);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID owner = getOwnerUUID();
        if (owner != null) {
            tag.putUUID("Owner", owner);
            tag.putBoolean("Staying", isStaying());
            tag.putInt("DefensiveBlastsUsed", defensiveBlastsUsed);
            tag.putInt("DefensiveBlastCooldown", defensiveBlastCooldown);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        clearDefensiveFuse();
        setOwner(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        if (isTame()) {
            getEntityData().set(STAYING, tag.getBoolean("Staying"));
            defensiveBlastsUsed = Mth.clamp(tag.getInt("DefensiveBlastsUsed"), 0, MAX_DEFENSIVE_BLASTS - 1);
            defensiveBlastCooldown = Mth.clamp(tag.getInt("DefensiveBlastCooldown"), 0, CreeperConfig.MAX_PET_COOLDOWN_TICKS);
        } else {
            getEntityData().set(STAYING, false);
            defensiveBlastsUsed = 0;
            defensiveBlastCooldown = 0;
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (isTame()) {
            if (!player.getUUID().equals(getOwnerUUID())) {
                return InteractionResult.PASS;
            }

            if (!level().isClientSide) {
                getEntityData().set(STAYING, !isStaying());
                clearDefensiveFuse();
                setTarget(null);
                getNavigation().stop();
                playSound(SoundEvents.CREEPER_HURT, 0.24F, 1.15F);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        var stack = player.getItemInHand(hand);
        if (!stack.is(Items.POPPY)) {
            return super.mobInteract(player, hand);
        }
        if (!level().isClientSide) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }

            boolean accepted = getRandom().nextDouble() < CreeperConfig.TAMING_CHANCE.get();
            if (accepted) {
                setOwner(player.getUUID());
            }
            level().broadcastEntityEvent(this, accepted ? TAMING_HEARTS : TAMING_SMOKE);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event != TAMING_HEARTS && event != TAMING_SMOKE) {
            super.handleEntityEvent(event);
            return;
        }
        var particle = event == TAMING_HEARTS ? ParticleTypes.HEART : ParticleTypes.SMOKE;
        for (int i = 0; i < 7; i++) {
            level().addParticle(particle, getRandomX(1.0), getRandomY() + 0.5, getRandomZ(1.0),
                    getRandom().nextGaussian() * 0.02, getRandom().nextGaussian() * 0.02,
                    getRandom().nextGaussian() * 0.02);
        }
    }

    @Override
    public boolean isIgnited() {
        return !isTame() && super.isIgnited();
    }

    @Override
    public int getSwellDir() {
        return isTame() ? -1 : super.getSwellDir();
    }

    @Override
    public float getSwelling(float partialTick) {
        return isTame() ? Mth.lerp(partialTick, previousDefensiveFuseAge, defensiveFuseAge) / DEFENSIVE_FUSE_TICKS
                : super.getSwelling(partialTick);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            advanceFuseVisual();
            return;
        }
        if (defensiveBlastCooldown > 0) {
            defensiveBlastCooldown--;
        }
        if (!hasDefensiveFuse()) {
            return;
        }
        if (!canKeepFuse()) {
            clearDefensiveFuse();
            return;
        }

        advanceFuseVisual();
        if (defensiveFuseAge >= DEFENSIVE_FUSE_TICKS) {
            clearDefensiveFuse();
            releaseDefensiveBlast();
        }
    }

    private void advanceFuseVisual() {
        if (hasDefensiveFuse()) {
            previousDefensiveFuseAge = defensiveFuseAge;
            defensiveFuseAge = Math.min(defensiveFuseAge + 1, DEFENSIVE_FUSE_TICKS);
        }
    }

    private boolean canKeepFuse() {
        var target = defensiveFuseTarget;
        var owner = getOwner();
        double range = defensiveBlastsUsed == MAX_DEFENSIVE_BLASTS - 1
                ? 3.0 : 2.0 * CreeperConfig.PET_MINI_EXPLOSION_POWER.get();
        return isTame() && isAlive() && !isStaying() && owner != null && owner.isAlive() && !owner.isSpectator()
                && target != null && target == getTarget() && canDefendAgainst(target, owner)
                && distanceToSqr(target) <= range * range && getSensing().hasLineOfSight(target);
    }

    private void clearDefensiveFuse() {
        getEntityData().set(DEFENSIVE_FUSE, false);
        defensiveFuseTarget = null;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return !isTame() && super.shouldDespawnInPeaceful();
    }

    @Override
    public boolean isPreventingPlayerRest(Player player) {
        return !isTame() && super.isPreventingPlayerRest(player);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        UUID ownerId = getOwnerUUID();
        if (ownerId != null) {
            if (ownerId.equals(entity.getUUID())
                    || entity instanceof OwnableEntity pet && ownerId.equals(pet.getOwnerUUID())) {
                return true;
            }
            var owner = getOwner();
            if (owner != null && owner.isAlliedTo(entity)) {
                return true;
            }
        }
        return super.isAlliedTo(entity);
    }

    boolean canDefendAgainst(LivingEntity attacker, LivingEntity owner) {
        if (attacker == this || !attacker.isAlive() || isAlliedTo(attacker) || !canAttack(attacker)) {
            return false;
        }
        return !(owner instanceof Player player && attacker instanceof Player other) || player.canHarmPlayer(other);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!isTame()) {
            return super.doHurtTarget(target);
        }
        var owner = getOwner();
        if (level().isClientSide || !isAlive() || isStaying() || miniBlastInProgress || hasDefensiveFuse()
                || defensiveBlastCooldown > 0 || defensiveBlastsUsed >= MAX_DEFENSIVE_BLASTS
                || owner == null || !owner.isAlive() || owner.isSpectator()
                || !(target instanceof LivingEntity attacker) || attacker != getTarget() || !canDefendAgainst(attacker, owner)
                || !getSensing().hasLineOfSight(attacker)) {
            return false;
        }

        defensiveFuseTarget = attacker;
        getNavigation().stop();
        getEntityData().set(DEFENSIVE_FUSE, true);
        playSound(SoundEvents.CREEPER_PRIMED, 1.0F, 0.5F);
        gameEvent(GameEvent.PRIME_FUSE);
        return true;
    }

    private void releaseDefensiveBlast() {
        if (++defensiveBlastsUsed == MAX_DEFENSIVE_BLASTS) {
            explodeCreeper();
        } else {
            defensiveBlastCooldown = CreeperConfig.PET_BLAST_COOLDOWN_TICKS.get();
            miniBlastInProgress = true;
            try {
                level().explode(this, getX(), getY(), getZ(), CreeperConfig.PET_MINI_EXPLOSION_POWER.get().floatValue(),
                        Level.ExplosionInteraction.NONE);
            } finally {
                miniBlastInProgress = false;
            }
        }
    }

    private void setOwner(UUID owner) {
        boolean wasTame = isTame();
        getEntityData().set(OWNER, Optional.ofNullable(owner));
        if (wasTame == isTame()) {
            return;
        }

        clearDefensiveFuse();
        setTarget(null);
        getNavigation().stop();
        setSwellDir(-1);
        CreeperPetGoals.stopAndRemove(targetSelector, goal -> true);
        if (isTame()) {
            setPersistenceRequired();
            CreeperPetGoals.stopAndRemove(goalSelector, goal -> !(goal instanceof FloatGoal
                    || goal instanceof LookAtPlayerGoal || goal instanceof RandomLookAroundGoal));
            CreeperPetGoals.register(this, goalSelector, targetSelector);
        } else {
            CreeperPetGoals.stopAndRemove(goalSelector, goal -> true);
            registerGoals();
        }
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
