package net.meander.subtlyd.world.entity.monster.skeleton;

import net.meander.subtlyd.sounds.SoundEventsSD;
import net.meander.subtlyd.world.item.enchantment.EnchantmentsSD;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.Optional;

/**
 * @see net.minecraft.world.entity.monster.skeleton.Parched
 * @see net.minecraft.world.entity.monster.zombie.Drowned
 */
public class Sunken extends AbstractSkeleton {
    private boolean isSearchingForLand;

    public Sunken(final EntityType<? extends Sunken> type, final Level level) {
        super(type, level);
        setPathfindingMalus(PathType.WATER, 0.0F);

        moveControl = new Sunken.SunkenMoveControl<>(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractSkeleton.createAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new RestrictSunGoal(this));
        goalSelector.addGoal(3, new FleeSunGoal(this, 1.0));
        goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Wolf.class, 6.0F, 1.0, 1.2));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        addBehaviourGoals();
    }

    protected void addBehaviourGoals() {
        goalSelector.addGoal(1, new Sunken.SunkenGoToWaterGoal(this, 1.0));
        goalSelector.addGoal(5, new Sunken.SunkenGoToBeachGoal(this, 1.0));
        goalSelector.addGoal(6, new Sunken.SunkenSwimUpGoal(this, 1.0, level().getSeaLevel()));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (target, _) -> okTarget(target)));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Axolotl.class, true, false));
    }

    @SuppressWarnings("unused")
    public static boolean checkSunkenSpawnRules(final EntityType<Sunken> type, final ServerLevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        if (!level.getFluidState(pos.below()).is(Fluids.WATER) && !EntitySpawnReason.isSpawner(spawnReason)) {
            return false;
        } else {
            boolean canMonsterSpawn = level.getDifficulty() != Difficulty.PEACEFUL
                    && (EntitySpawnReason.ignoresLightRequirements(spawnReason) || isDarkEnoughToSpawn(level, pos, random))
                    && (EntitySpawnReason.isSpawner(spawnReason) || level.getFluidState(pos).is(Fluids.WATER));

            if (!canMonsterSpawn || !EntitySpawnReason.isSpawner(spawnReason)) {
                return random.nextInt(40) == 0 && isDeepEnoughToSpawn(level, pos) && canMonsterSpawn;
            } else {
                return true;
            }
        }
    }

    private static boolean isDeepEnoughToSpawn(final LevelAccessor level, final BlockPos pos) {
        return pos.getY() < level.getSeaLevel() - 5;
    }

    public void setSearchingForLand(final boolean isSearchingForLand) {
        this.isSearchingForLand = isSearchingForLand;
    }

    public boolean isSearchingForLand() {
        return isSearchingForLand;
    }

    @Override
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }

    public boolean okTarget(final @Nullable LivingEntity target) {
        return target != null && (!level().isBrightOutside() || target.isInWater());
    }

    @Override
    public boolean isPushedByFluid() {
        return !isSwimming();
    }

    public boolean wantsToSwim() {
        if (isSearchingForLand) {
            return true;
        }

        LivingEntity target = getTarget();

        return target != null && target.isInWater();
    }

    @Override
    protected void travelInWater(final Vec3 input, final double baseGravity, final boolean isFalling, final double oldY) {
        if (isUnderWater() && wantsToSwim()) {
            moveRelative(0.01F, input);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
        } else {
            super.travelInWater(input, baseGravity, isFalling, oldY);
        }
    }

    @Override
    public void updateSwimming() {
        if (!level().isClientSide()) {
            setSwimming(isEffectiveAi() && isUnderWater() && wantsToSwim());
        }
    }

    @Override
    public boolean isVisuallySwimming() {
        return isSwimming() && !isPassenger();
    }

    protected boolean closeToNextPos() {
        Path path = getNavigation().getPath();

        if (path != null) {
            BlockPos pos = path.getTarget();
            double sqrDistToNextPos = distanceToSqr(pos.getX(), pos.getY(), pos.getZ());

            return sqrDistToNextPos < 4.0;
        }

        return false;
    }

    @Override
    public void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        Optional<Enchantment> nauticalEnchantment = level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOptional(EnchantmentsSD.NAUTICAL);

        if (nauticalEnchantment.isPresent()) {
            ItemStack bow = new ItemStack(Items.BOW);
            bow.enchant(level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).wrapAsHolder(nauticalEnchantment.get()), 1);

            setItemSlot(EquipmentSlot.MAINHAND, bow);
        } else {
            super.populateDefaultEquipmentSlots(random, difficulty);
        }
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEventsSD.SUNKEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEventsSD.SUNKEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEventsSD.SUNKEN_DEATH;
    }

    protected SoundEvent getStepSound() {
        return SoundEventsSD.SUNKEN_STEP;
    }

    private static class SunkenGoToBeachGoal extends MoveToBlockGoal {
        private final Sunken sunken;

        public SunkenGoToBeachGoal(final Sunken sunken, final double speedModifier) {
            super(sunken, speedModifier, 8, 2);
            this.sunken = sunken;
        }

        @Override
        public boolean canUse() {
            return super.canUse()
                    && !sunken.level().isBrightOutside()
                    && sunken.isInWater()
                    && sunken.getY() >= sunken.level().getSeaLevel() - 3;
        }

        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse();
        }

        @Override
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            BlockPos above = pos.above();

            return level.isEmptyBlock(above) && level.isEmptyBlock(above.above()) && level.getBlockState(pos).entityCanStandOn(level, pos, sunken);
        }

        @Override
        public void start() {
            sunken.setSearchingForLand(false);
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    private static class SunkenGoToWaterGoal extends Goal {
        private final PathfinderMob mob;
        private double wantedX;
        private double wantedY;
        private double wantedZ;
        private final double speedModifier;
        private final Level level;

        public SunkenGoToWaterGoal(final PathfinderMob mob, final double speedModifier) {
            this.mob = mob;
            this.speedModifier = speedModifier;
            this.level = mob.level();

            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!level.isBrightOutside()) {
                return false;
            }

            if (mob.isInWater()) {
                return false;
            }

            Vec3 pos = getWaterPos();

            if (pos == null) {
                return false;
            }

            wantedX = pos.x();
            wantedY = pos.y();
            wantedZ = pos.z();

            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return !mob.getNavigation().isDone();
        }

        @Override
        public void start() {
            mob.getNavigation().moveTo(wantedX, wantedY, wantedZ, speedModifier);
        }

        private @Nullable Vec3 getWaterPos() {
            RandomSource random = mob.getRandom();
            BlockPos pos = mob.blockPosition();

            for (int i = 0; i < 10; i++) {
                BlockPos randomPos = pos.offset(random.nextInt(20) - 10, 2 - random.nextInt(8), random.nextInt(20) - 10);

                if (level.getBlockState(randomPos).is(Blocks.WATER)) {
                    return Vec3.atBottomCenterOf(randomPos);
                }
            }

            return null;
        }
    }

    private static class SunkenMoveControl<T extends Sunken> extends MoveControl<T> {
        public SunkenMoveControl(final T sunken) {
            super(sunken);
        }

        @Override
        public void tick() {
            LivingEntity target = mob.getTarget();

            if (mob.wantsToSwim() && mob.isInWater()) {
                if (target != null && target.getY() > mob.getY() || mob.isSearchingForLand()) {
                    mob.addDeltaMovement(0.0, 0.002, 0.0);
                }

                if (operation != Operation.MOVE_TO || mob.getNavigation().isDone()) {
                    mob.setSpeed(0.0F);
                    return;
                }

                double xd = wantedX - mob.getX();
                double yd = wantedY - mob.getY();
                double zd = wantedZ - mob.getZ();
                double dd = Math.sqrt(xd * xd + yd * yd + zd * zd);
                float yRotD = (float) (Mth.atan2(zd, xd) * 180.0F / (float) Math.PI) - 90.0F;
                yd /= dd;

                mob.setYRot(rotlerp(mob.getYRot(), yRotD, 90.0F));

                mob.yBodyRot = mob.getYRot();
                float targetSpeed = (float) (speedModifier * mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
                float newSpeed = Mth.lerp(0.125F, mob.getSpeed(), targetSpeed);

                mob.setSpeed(newSpeed);
                mob.addDeltaMovement(newSpeed * xd * 0.005, newSpeed * yd * 0.1, newSpeed * zd * 0.005);
            } else {
                if (!mob.onGround()) {
                    mob.addDeltaMovement(0.0, -0.008, 0.0);
                }

                super.tick();
            }
        }
    }

    private static class SunkenSwimUpGoal extends Goal {
        private final Sunken sunken;
        private final double speedModifier;
        private final int seaLevel;
        private boolean stuck;

        public SunkenSwimUpGoal(final Sunken sunken, final double speedModifier, final int seaLevel) {
            this.sunken = sunken;
            this.speedModifier = speedModifier;
            this.seaLevel = seaLevel;
        }

        @Override
        public boolean canUse() {
            return !sunken.level().isBrightOutside() && sunken.isInWater() && sunken.getY() < seaLevel - 2;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse() && !stuck;
        }

        @Override
        public void tick() {
            if (sunken.getY() < seaLevel - 1 && (sunken.getNavigation().isDone() || sunken.closeToNextPos())) {
                Vec3 nextPos = DefaultRandomPos.getPosTowards(sunken, 4, 8, new Vec3(sunken.getX(), seaLevel - 1, sunken.getZ()), (float) (Math.PI / 2));

                if (nextPos == null) {
                    stuck = true;

                    return;
                }

                sunken.getNavigation().moveTo(nextPos.x(), nextPos.y(), nextPos.z(), speedModifier);
            }
        }

        @Override
        public void start() {
            sunken.setSearchingForLand(true);

            stuck = false;
        }

        @Override
        public void stop() {
            sunken.setSearchingForLand(false);
        }
    }
}
