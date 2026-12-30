package net.meander.subtlyd.mixin.common.world.entity.projectile;

import net.meander.subtlyd.network.syncher.EntityDataAccessors;
import net.meander.subtlyd.world.entity.projectile.arrow.ThrownTridentSD;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin implements ThrownTridentSD {
    private void handleStrike(BlockPos hitPos) {
        ThrownTrident trident = (ThrownTrident) (Object) this;

        if (isCharged() && trident.level() instanceof ServerLevel level) {
            LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);

            if (bolt != null && level.canHaveWeather()) {
                bolt.moveOrInterpolateTo(PositionPath.of(Vec3.atBottomCenterOf(hitPos)));
                bolt.setCause(trident.getOwner() instanceof ServerPlayer player ? player : null);
                level.addFreshEntity(bolt);
                level.playSound(null, hitPos, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS);
            }

            setCharged(false);
        }
    }

    @Override
    public boolean isCharged() {
        ThrownTrident trident = (ThrownTrident) (Object) this;

        return trident.getEntityData().get(EntityDataAccessors.DATA_ID_CHARGED_TRIDENT);
    }

    @Override
    public void setCharged(boolean isCharged) {
        ThrownTrident trident = (ThrownTrident) (Object) this;

        trident.getEntityData().set(EntityDataAccessors.DATA_ID_CHARGED_TRIDENT, isCharged);
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void defineId(CallbackInfo ci) {
        EntityDataAccessors.DATA_ID_CHARGED_TRIDENT = SynchedEntityData.defineId(ThrownTrident.class, EntityDataSerializers.BOOLEAN);
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void defineSynchedData(SynchedEntityData.Builder entityData, CallbackInfo ci) {
        entityData.define(EntityDataAccessors.DATA_ID_CHARGED_TRIDENT, false);
    }

    @Inject(method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
    private void chargeOnThrow(Level level, LivingEntity owner, ItemStack tridentItem, CallbackInfo ci) {
        setCharged(ThrownTridentSD.shouldBeCharged(level, owner, tridentItem));
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void addAdditionalSaveData(ValueOutput output, CallbackInfo ci) {
        output.putBoolean("IsCharged", isCharged());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readAdditionalSaveData(ValueInput input, CallbackInfo ci) {
        setCharged(input.getBooleanOr("IsCharged", false));
    }

    @Inject(method = "onHitEntity", at = @At("TAIL"))
    private void chargedStrikeOnEntity(EntityHitResult hitResult, CallbackInfo ci) {
        handleStrike(hitResult.getEntity().blockPosition());
    }

    @Inject(method = "hitBlockEnchantmentEffects", at = @At("TAIL"))
    private void chargedStrike(ServerLevel level, BlockHitResult hitResult, ItemStack weapon, CallbackInfo ci) {
        handleStrike(hitResult.getBlockPos());
    }
}