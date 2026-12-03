package net.meander.subtlyd.mixin.common.world.entity.projectile.arrow;

import net.meander.subtlyd.sounds.SoundEventsSD;
import net.meander.subtlyd.tags.BlockTagsSD;
import net.meander.subtlyd.world.item.enchantment.EnchantmentEffectComponentsSD;
import net.meander.subtlyd.world.level.GameRulesSD;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Shadow protected abstract boolean isInGround();
    @Shadow public abstract @Nullable ItemStack getWeaponItem();

    private static final EntityDataAccessor<Float> WATER_INERTIA = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.FLOAT);
    private boolean hasResolvedWaterInertiaOnServer = false;

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void subtlyd$defineWaterInertiaData(final SynchedEntityData.Builder entityData, final CallbackInfo ci) {
        entityData.define(WATER_INERTIA, 0.6F);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void startOfTick(CallbackInfo ci) {
        final AbstractArrow arrow = (AbstractArrow) (Object) (this);

        if (arrow.level() instanceof ServerLevel) {
            if (!hasResolvedWaterInertiaOnServer) {
                final ItemStack weapon = getWeaponItem();

                if (weapon != null && !weapon.isEmpty()) {
                    final float resolvedInertia = resolveWaterInertia(arrow, weapon);
                    hasResolvedWaterInertiaOnServer = true;

                    arrow.getEntityData().set(WATER_INERTIA, resolvedInertia);
                }
            }
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void endOfTick(CallbackInfo ci) {
        final AbstractArrow arrow = (AbstractArrow) (Object) (this);

        if (arrow.level() instanceof ServerLevel) {
            if (arrow.isOnFire() && arrow.tickCount == 1) {
                playFlameShootSound(arrow);
            }
        }
    }

    @Inject(method = "onHitBlock", at = @At("RETURN"))
    private void onHitBlock(final BlockHitResult hitResult, CallbackInfo ci) {
        final AbstractArrow arrow = (AbstractArrow) (Object) (this);

        if (arrow.level() instanceof ServerLevel && arrow.isOnFire()) {
            playFlameHitSound(arrow);
        }

        trySetFire(hitResult);
    }

    @Inject(method = "onHitEntity", at = @At("RETURN"))
    private void onHitEntity(EntityHitResult hitResult, CallbackInfo ci) {
        final AbstractArrow arrow = (AbstractArrow) (Object) (this);

        if (arrow.level() instanceof ServerLevel && arrow.isOnFire()) {
            playFlameHitSound(arrow);
        }
    }

    @Inject(method = "getWaterInertia", at = @At("RETURN"), cancellable = true)
    private void getWaterInertia(final CallbackInfoReturnable<Float> cir) {
        final AbstractArrow arrow = (AbstractArrow) (Object) this;

        if (arrow.isInWater()) {
            final float inertia = arrow.getEntityData().get(WATER_INERTIA);

            if (inertia != 0.6 && inertia != cir.getReturnValueF()) {
                cir.setReturnValue(inertia);
            }
        }
    }

    private float resolveWaterInertia(final AbstractArrow arrow, final ItemStack weapon) {
        final MutableFloat inertia = new MutableFloat(AbstractArrow.WATER_INERTIA);

        EnchantmentHelper.runIterationOnItem(weapon, (enchantment, level) -> {
            final List<ConditionalEffect<EnchantmentValueEffect>> effects = enchantment.value().effects().get(EnchantmentEffectComponentsSD.WATER_INERTIA);

            if (effects != null && !effects.isEmpty()) {
                for (ConditionalEffect<EnchantmentValueEffect> conditionalEffect : effects) {
                    inertia.setValue(conditionalEffect.effect().process(level, arrow.getRandom(), inertia.floatValue()));
                }
            }
        });

        return Math.clamp(inertia.floatValue(), 0.0F, AbstractArrow.INERTIA);
    }

    private void playFlameShootSound(AbstractArrow arrow) {
        final Level level = arrow.level();

        level.playSound(null, arrow.getX(), arrow.getY(), arrow.getZ(), SoundEventsSD.FLAME_ARROW_SHOOT, SoundSource.PLAYERS, 0.7F, (float) level.getRandom().nextIntBetweenInclusive(10, 13) / 10);
    }

    private void playFlameHitSound (AbstractArrow arrow) {
        arrow.level().playSound(null, arrow.getX(), arrow.getY(), arrow.getZ(), SoundEventsSD.FLAME_ARROW_HIT, SoundSource.PLAYERS, 0.3F, 1.0F);
    }

    private void trySetFire(final BlockHitResult hitResult) {
        final AbstractArrow arrow = (AbstractArrow) (Object) (this);
        final MinecraftServer server = arrow.level().getServer();
        boolean hasPhysics = !arrow.isNoPhysics();

        if (server != null) {
            GameRules gameRules = server.getGameRules();

            if (gameRules.get(GameRulesSD.ARROW_ARSON)) {
                Entity owner = arrow.getOwner();

                if (server.getGameRules().get(GameRules.MOB_GRIEFING) || owner instanceof Player || owner == null) {
                    if (arrow.isOnFire() && isInGround() && hasPhysics) {
                        setFire(hitResult);
                    }
                }
            }
        }
    }

    /**
     * Determines where a fire block should be placed based on the arrow's direction.
     * @param hitResult The BlockHitResult storing arrow data
     */
    private void setFire(final BlockHitResult hitResult) {
        final AbstractArrow arrow = (AbstractArrow) (Object) (this);
        final Level level = arrow.level();
        final BlockPos arrowPos = hitResult.getBlockPos();
        final BlockPos arrowFwd = arrowPos.relative(hitResult.getDirection());

        BlockPos firePos = switch (findFlammableBlock(hitResult)) {
            case 1 -> arrowPos;
            case 2 -> arrowPos.above();
            case 3 -> arrowFwd.above();
            default -> null;
        };

        if (firePos != null) {
            level.setBlock(firePos, BaseFireBlock.getState(level, firePos), 0);
        }
    }

    /**
     * Finds a flammable block that can be lit on fire by a flaming arrow.
     * @param hitResult The BlockHitResult storing arrow data.
     * @return An integer value corresponding to the block above, in front of, or equal to the arrow's target block.
     */
    private int findFlammableBlock(final BlockHitResult hitResult) {
        final AbstractArrow arrow = (AbstractArrow) (Object) (this);
        final Level level = arrow.level();
        final BlockPos onPos = hitResult.getBlockPos();
        final Direction targetFace = hitResult.getDirection();

        BlockState onState = level.getBlockState(onPos);
        BlockState aboveState = level.getBlockState(onPos.above());
        BlockState belowState = level.getBlockState(onPos.below());
        BlockState forwardState = level.getBlockState(onPos.relative(targetFace));
        BlockState adjacentState = level.getBlockState(onPos.relative(targetFace).above());

        if (onState.canBeReplaced() &&
                (
                        onState.is(BlockTagsSD.ARROW_FLAMMABLE) ||
                        belowState.is(BlockTagsSD.ARROW_FLAMMABLE) ||
                        forwardState.is(BlockTagsSD.ARROW_FLAMMABLE) ||
                        aboveState.is(BlockTagsSD.ARROW_FLAMMABLE)
                )
        ) {
            return 1;
        }

        if (aboveState.canBeReplaced() && onState.is(BlockTagsSD.ARROW_FLAMMABLE)) {
            return 2;
        }

        if (adjacentState.canBeReplaced() && forwardState.is(BlockTagsSD.ARROW_FLAMMABLE)) {
            return 3;
        }

        return 0;
    }
}
