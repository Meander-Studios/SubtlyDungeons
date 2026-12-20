package net.meander.subtlyd.mixin.common.world.entity.monster.skeleton;

import net.meander.subtlyd.sounds.SoundEventsSD;
import net.meander.subtlyd.world.entity.EntityTypesSD;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.level.material.FluidIds;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Skeleton.class)
@SuppressWarnings("WrongEntityDataParameterClass")
public abstract class SkeletonMixin extends AbstractSkeleton {
    private static final EntityDataAccessor<Boolean> DATA_SUNKEN_CONVERSION_ID = SynchedEntityData.defineId(Skeleton.class, EntityDataSerializers.BOOLEAN);
    private static final int DROWNING_AFFLICTION_TICKS = 600;
    private static final int DROWNING_CONVERSION_TICKS = 300;
    private int inWaterTime = 0;
    private int sunkenConversionTime = -1;

    @SuppressWarnings("DataFlowIssue")
    protected SkeletonMixin() {
        super(null, null);
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void defineSynchedData(final SynchedEntityData.Builder entityData, final CallbackInfo ci) {
        entityData.define(DATA_SUNKEN_CONVERSION_ID, false);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tickDrowning(final CallbackInfo ci) {
        if (level() instanceof ServerLevel serverLevel && isAlive() && !isNoAi()) {
            if (getType() == EntityTypes.SKELETON && isEyeInFluid(FluidIds.WATER)) {
                if (isConvertingToSunken()) {
                    sunkenConversionTime--;

                    if (sunkenConversionTime < 0) {
                        convertToSunken(serverLevel);
                    }
                } else {
                    inWaterTime++;

                    if (inWaterTime >= DROWNING_AFFLICTION_TICKS) {
                        startSunkenConversion(DROWNING_CONVERSION_TICKS);
                    }
                }
            } else {
                inWaterTime = -1;

                setConvertingToSunken(false);
            }
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void addAdditionalSaveData(final ValueOutput output, final CallbackInfo ci) {
        output.putInt("SunkenConversionTime", isConvertingToSunken() ? sunkenConversionTime : -1);
        output.putInt("SunkenInWaterTime", isEyeInFluid(FluidIds.WATER) ? inWaterTime : -1);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readAdditionalSaveData(final ValueInput input, final CallbackInfo ci) {
        int conversionTime = input.getIntOr("SunkenConversionTime", -1);
        inWaterTime = input.getIntOr("SunkenInWaterTime", 0);

        if (conversionTime != -1) {
            startSunkenConversion(conversionTime);
        } else {
            setConvertingToSunken(false);
        }
    }

    @Inject(method = "isShaking", at = @At("RETURN"), cancellable = true)
    private void isShaking(final CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && isConvertingToSunken()) {
            cir.setReturnValue(true);
        }
    }

    private boolean isConvertingToSunken() {
        return getEntityData().get(DATA_SUNKEN_CONVERSION_ID);
    }

    private void setConvertingToSunken(final boolean isConverting) {
        getEntityData().set(DATA_SUNKEN_CONVERSION_ID, isConverting);
    }

    private void startSunkenConversion(final int time) {
        sunkenConversionTime = time;

        setConvertingToSunken(true);
    }

    private void convertToSunken(final ServerLevel level) {
        Skeleton skeleton = (Skeleton) (Object) this;

        skeleton.convertTo(EntityTypesSD.SUNKEN, ConversionParams.single(skeleton, true, true), sunken -> {
            sunken.finalizeSpawn(level, level.getCurrentDifficultyAt(sunken.blockPosition()), EntitySpawnReason.CONVERSION, null);

            if (!sunken.isSilent()) {
                level.playSound(null, sunken.blockPosition(), SoundEventsSD.SKELETON_CONVERTED_TO_SUNKEN, SoundSource.HOSTILE, 1.0F, 1.0F);
            }
        });
    }
}