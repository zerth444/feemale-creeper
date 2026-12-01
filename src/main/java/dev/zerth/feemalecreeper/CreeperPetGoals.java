package dev.zerth.feemalecreeper;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

import java.util.EnumSet;
import java.util.function.Predicate;

final class CreeperPetGoals {
    private CreeperPetGoals() {}

    static void register(FemaleCreeperEntity pet, GoalSelector movement, GoalSelector targets) {
        movement.addGoal(0, new StayGoal(pet));
        movement.addGoal(2, new MeleeAttackGoal(pet, 1.15, true) {
            @Override
            public void tick() {
                if (!pet.hasDefensiveFuse()) {
                    super.tick();
                }
            }
        });
        movement.addGoal(4, new FollowGoal(pet));
        targets.addGoal(1, new DefendOwnerGoal(pet));
    }

    static void stopAndRemove(GoalSelector selector, Predicate<Goal> matches) {
        // Removing a running goal individually releases its controls on the next AI tick.
        var goals = selector.getAvailableGoals().stream().map(WrappedGoal::getGoal).filter(matches).toList();
        goals.forEach(selector::removeGoal);
    }

    private static final class StayGoal extends Goal {
        private final FemaleCreeperEntity pet;

        private StayGoal(FemaleCreeperEntity pet) {
            this.pet = pet;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return pet.isStaying();
        }

        @Override
        public void start() {
            pet.getNavigation().stop();
        }
    }

    private static final class DefendOwnerGoal extends TargetGoal {
        private final FemaleCreeperEntity pet;
        private LivingEntity attacker;
        private int lastDefendedAt = Integer.MIN_VALUE;

        private DefendOwnerGoal(FemaleCreeperEntity pet) {
            super(pet, false);
            this.pet = pet;
            setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            var owner = pet.getOwner();
            if (owner == null || !owner.isAlive() || owner.isSpectator() || pet.isStaying()) {
                return false;
            }

            var recentAttacker = owner.getLastHurtByMob();
            int hitTime = owner.getLastHurtByMobTimestamp();
            double range = getFollowDistance();
            if (recentAttacker == null || hitTime == lastDefendedAt || owner.tickCount - hitTime > 100
                    || pet.distanceToSqr(recentAttacker) > range * range
                    || !pet.canDefendAgainst(recentAttacker, owner)
                    || !canAttack(recentAttacker, TargetingConditions.DEFAULT)) {
                return false;
            }

            attacker = recentAttacker;
            lastDefendedAt = hitTime;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            var owner = pet.getOwner();
            return !pet.isStaying() && owner != null && owner.isAlive() && !owner.isSpectator()
                    && attacker != null && pet.canDefendAgainst(attacker, owner) && super.canContinueToUse();
        }

        @Override
        public void start() {
            pet.setTarget(attacker);
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
            attacker = null;
        }
    }

    private static final class FollowGoal extends Goal {
        private static final double START_DISTANCE_SQUARED = 100.0;
        private static final double STOP_DISTANCE_SQUARED = 4.0;
        private static final double TELEPORT_DISTANCE_SQUARED = 144.0;

        private final FemaleCreeperEntity pet;
        private LivingEntity owner;
        private float waterMalus;
        private int recalculateIn;

        private FollowGoal(FemaleCreeperEntity pet) {
            this.pet = pet;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            var currentOwner = pet.getOwner();
            if (currentOwner == null || !canFollow(currentOwner)
                    || pet.distanceToSqr(currentOwner) < START_DISTANCE_SQUARED) {
                return false;
            }
            owner = currentOwner;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return owner != null && canFollow(owner) && pet.distanceToSqr(owner) > STOP_DISTANCE_SQUARED;
        }

        @Override
        public void start() {
            recalculateIn = 0;
            waterMalus = pet.getPathfindingMalus(BlockPathTypes.WATER);
            pet.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
        }

        @Override
        public void stop() {
            owner = null;
            pet.getNavigation().stop();
            pet.setPathfindingMalus(BlockPathTypes.WATER, waterMalus);
        }

        @Override
        public void tick() {
            pet.getLookControl().setLookAt(owner, 10.0F, pet.getMaxHeadXRot());
            if (--recalculateIn > 0) {
                return;
            }

            recalculateIn = adjustedTickDelay(10);
            if (pet.distanceToSqr(owner) < TELEPORT_DISTANCE_SQUARED || !teleportNearOwner()) {
                pet.getNavigation().moveTo(owner, 1.05);
            }
        }

        private boolean canFollow(LivingEntity currentOwner) {
            return !pet.isStaying() && pet.getTarget() == null && !pet.isLeashed() && !pet.isPassenger()
                    && currentOwner.isAlive() && !currentOwner.isSpectator() && currentOwner.level() == pet.level();
        }

        private boolean teleportNearOwner() {
            BlockPos center = owner.blockPosition();
            var random = pet.getRandom();
            for (int attempt = 0; attempt < 10; attempt++) {
                int dx = random.nextInt(7) - 3;
                int dz = random.nextInt(7) - 3;
                if (Math.abs(dx) < 2 && Math.abs(dz) < 2) {
                    continue;
                }

                BlockPos pos = center.offset(dx, random.nextInt(3) - 1, dz);
                double x = pos.getX() + 0.5;
                double y = pos.getY();
                double z = pos.getZ() + 0.5;
                if (WalkNodeEvaluator.getBlockPathTypeStatic(pet.level(), pos.mutable()) == BlockPathTypes.WALKABLE
                        && !(pet.level().getBlockState(pos.below()).getBlock() instanceof LeavesBlock)
                        && pet.level().noCollision(pet, pet.getBoundingBox().move(x - pet.getX(), y - pet.getY(), z - pet.getZ()))) {
                    pet.moveTo(x, y, z, pet.getYRot(), pet.getXRot());
                    pet.getNavigation().stop();
                    return true;
                }
            }
            return false;
        }
    }
}
