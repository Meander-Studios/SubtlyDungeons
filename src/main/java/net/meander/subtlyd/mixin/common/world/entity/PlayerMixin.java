package net.meander.subtlyd.mixin.common.world.entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.meander.subtlyd.core.component.DataComponentsSD;
import net.meander.subtlyd.tags.ItemTagsSD;
import net.meander.subtlyd.world.entity.decoration.Tent;
import net.meander.subtlyd.world.entity.player.PlayerSD;
import net.meander.subtlyd.world.item.QuiverItem;
import net.meander.subtlyd.world.item.enchantment.EnchantmentHelperSD;
import net.meander.subtlyd.world.level.GameRulesSD;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@SuppressWarnings("WrongEntityDataParameterClass")
@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements PlayerSD {
    private static final EntityDataAccessor<Boolean> DATA_ARMOR_HIDDEN = SynchedEntityData.defineId(Player.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_CAN_HIDE_ARMOR = SynchedEntityData.defineId(Player.class, EntityDataSerializers.BOOLEAN);

    private boolean wasCrouching = false;
    private boolean shouldShowArmorAgain = false;

    protected PlayerMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean isArmorHidden() {
        return entityData.get(DATA_ARMOR_HIDDEN) && entityData.get(DATA_CAN_HIDE_ARMOR);
    }

    @Override
    public void setArmorHidden(boolean hidden) {
        entityData.set(DATA_ARMOR_HIDDEN, hidden);
    }

    @Override
    public boolean canHideArmor() {
        return entityData.get(DATA_CAN_HIDE_ARMOR);
    }

    private void updateArmorVisibilityStatus() {
        if (level() instanceof ServerLevel serverLevel) {
            entityData.set(DATA_CAN_HIDE_ARMOR, serverLevel.getGameRules().get(GameRulesSD.INVISIBLE_ARMOR));
        }
    }

    private void tickTentSleep() {
        final Player player = (Player) (Object) this;

        if (player.isSleeping()) {
            if (player.level() instanceof ServerLevel level && level.isBrightOutside()) {
                if (Tent.getTent(player, true) != null) {
                    player.stopSleepInBed(false, true);
                }
            }
        }
    }

    private void activateShieldFromCrouch() {
        if (Minecraft.getInstance().options.shieldCrouch().get()) {
            Player player = (Player) (Object) this;
            boolean isCrouching = player.isCrouching();

            if (isCrouching != wasCrouching) {
                if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof ShieldItem) {
                    if (isCrouching && !player.isUsingItem()) {
                        player.startUsingItem(InteractionHand.OFF_HAND);
                    } else if (player.isUsingItem() && player.getUseItem().getItem() instanceof ShieldItem) {
                        player.stopUsingItem();
                    }
                }

                wasCrouching = isCrouching;
            }
        }
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void defineSynchedData(SynchedEntityData.Builder entityData, CallbackInfo ci) {
        entityData.define(DATA_ARMOR_HIDDEN, false);
        entityData.define(DATA_CAN_HIDE_ARMOR, false);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void addAdditionalSaveData(ValueOutput output, CallbackInfo ci) {
        output.putBoolean("ArmorHidden", entityData.get(DATA_ARMOR_HIDDEN));
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readAdditionalSaveData(ValueInput input, CallbackInfo ci) {
        entityData.set(DATA_ARMOR_HIDDEN, input.getBooleanOr("ArmorHidden", false));
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tick(CallbackInfo ci) {
        tickTentSleep();
        activateShieldFromCrouch();
        updateArmorVisibilityStatus();

        if (canHideArmor() && shouldShowArmorAgain) {
            if (level().getGameTime() - lastDamageStamp > 100) {
                shouldShowArmorAgain = false;

                setArmorHidden(true);
            }
        }
    }

    /**
     * @param itemStack The item being enchanted.
     * @param enchantmentCost The experience cost.
     */
    @Inject(method = "onEnchantmentPerformed", at = @At("TAIL"))
    private void setMagicLevel(ItemStack itemStack, int enchantmentCost, CallbackInfo ci) {
        int magicLevel = itemStack.getOrDefault(DataComponentsSD.MAGIC_LEVEL, 0) + Mth.ceil(enchantmentCost * 1.5);

        itemStack.set(DataComponentsSD.MAGIC_LEVEL, magicLevel);
    }

    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void interruptMeal(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;

        if (player.isUsingItem()) {
            if (source.getEntity() instanceof LivingEntity) {
                ItemStack activeItem = player.getUseItem();

                if (activeItem.has(DataComponents.FOOD) || activeItem.has(DataComponents.CONSUMABLE)) {
                    player.stopUsingItem();
                }
            }
        }
    }

    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void showArmor(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;

        if (player.isArmorHidden()) {
            shouldShowArmorAgain = true;

            player.setArmorHidden(false);
        }
    }

    @ModifyReturnValue(method = "getDestroySpeed", at = @At("RETURN"))
    private float slowPowderSnowMining(float destroySpeed, BlockState state) {
        Player player = (Player) (Object) this;

        if (player.isInPowderSnow && player.level().getDifficulty().getId() >= Difficulty.HARD.getId()) {
            return destroySpeed / 5.0F;
        }
        return destroySpeed;
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;resetAttackStrengthTicker()V"))
    private void disableItemCooldown(Player instance) {}

    @Redirect(method = "canCriticalAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isSprinting()Z"))
    private boolean modifyCrits(Player player) {
        return false;
    }

    @Redirect(method = "isSweepAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean isSweepAttack(ItemStack instance, TagKey<Item> tagKey) {
        return instance.is(ItemTagsSD.SWEEPING_WEAPON) && EnchantmentHelperSD.hasThisEnchantment(instance, Enchantments.SWEEPING_EDGE);
    }

    @Inject(method = "getProjectile", at = @At("HEAD"), cancellable = true)
    private void checkQuiverAmmo(ItemStack heldWeapon, CallbackInfoReturnable<ItemStack> cir) {
        Player player = (Player) (Object) this;
        ItemStack legItem = player.getItemBySlot(EquipmentSlot.LEGS);

        if (legItem.getItem() instanceof QuiverItem) {
            BundleContents contents = legItem.get(DataComponents.BUNDLE_CONTENTS);

            if (contents != null && !contents.isEmpty()) {
                ItemStack activeArrow = contents.items().getFirst().create();

                if (heldWeapon.getItem() instanceof ProjectileWeaponItem projectileWeapon) {
                    Predicate<ItemStack> isSupportedProjectile = projectileWeapon.getSupportedHeldProjectiles();

                    if (isSupportedProjectile.test(activeArrow)) {
                        cir.setReturnValue(activeArrow);
                    }
                }
            }
        }
    }
}
