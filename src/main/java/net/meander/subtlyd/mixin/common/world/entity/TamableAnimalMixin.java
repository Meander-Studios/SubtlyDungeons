package net.meander.subtlyd.mixin.common.world.entity;

import net.meander.subtlyd.world.level.GameRulesSD;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TamableAnimal.class)
public class TamableAnimalMixin {
    private static final double MAX_FOLLOW_DISTANCE_SQR = 400.0;
    private static final double STRICT_HALF_FOV_DEGREES = 75.0;
    private static final double MAX_SIGHT_DISTANCE = 128.0;

    @ModifyConstant(method = "shouldTryTeleportToOwner", constant = @Constant(doubleValue = 144.0))
    private double increaseFollowRange(double originalDistance) {
        return MAX_FOLLOW_DISTANCE_SQR;
    }

    @Inject(method = "canTeleportTo", at = @At("RETURN"), cancellable = true)
    private void setDiscreetTeleportation(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            TamableAnimal tamable = (TamableAnimal) (Object) this;
            LivingEntity owner = tamable.getOwner();

            if (owner != null) {
                Level level = owner.level();
                MinecraftServer server = level.getServer();

                if (server != null && server.getGameRules().get(GameRulesSD.ADVANCED_MOBS)) {
                    boolean canSeeTamable = owner.canSeePoint(level, tamable.blockPosition(), MAX_SIGHT_DISTANCE, STRICT_HALF_FOV_DEGREES, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE);
                    boolean canSeeTeleportTarget = owner.canSeePoint(level, pos, MAX_SIGHT_DISTANCE, STRICT_HALF_FOV_DEGREES, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE);

                    if (canSeeTamable || canSeeTeleportTarget) {
                        cir.setReturnValue(false);
                    }
                }
            }
        }
    }
}