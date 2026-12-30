package net.meander.subtlyd.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * @see LivingEntity
 */
@SuppressWarnings("unused")
public interface LivingEntitySD {
    default boolean canSeePoint(
            final Level level,
            final BlockPos blockPos,
            final double maxDistance,
            final double halfFovDegrees,
            final ClipContext.Block blockCollidingContext,
            final ClipContext.Fluid fluidCollidingContext
    ) {
        LivingEntity living = (LivingEntity) this;
        boolean canSeePoint = false;

        if (level == living.level()) {
            Vec3 eyePos = living.getEyePosition();
            Vec3 targetPoint = new Vec3(blockPos);
            Vec3 delta = targetPoint.subtract(eyePos);
            double distSqr = delta.lengthSqr();

            if (distSqr > 0.0 && distSqr <= Mth.square(maxDistance)) {
                Vec3 lookDir = living.getLookAngle().normalize();
                Vec3 toTarget = delta.scale(1.0 / Math.sqrt(distSqr));
                double minDot = Math.cos(Math.toRadians(halfFovDegrees));

                if (lookDir.dot(toTarget) >= minDot) {
                    HitResult hit = living.level().clip(new ClipContext(eyePos, targetPoint, blockCollidingContext, fluidCollidingContext, living));
                    canSeePoint = hit.getType() != HitResult.Type.BLOCK;
                }
            }
        }

        return canSeePoint;
    }
}