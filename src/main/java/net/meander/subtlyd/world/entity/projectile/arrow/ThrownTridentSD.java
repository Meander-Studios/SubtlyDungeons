package net.meander.subtlyd.world.entity.projectile.arrow;

import net.meander.subtlyd.world.item.ItemStackHelperSD;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * @see net.minecraft.world.entity.projectile.arrow.ThrownTrident
 */
public interface ThrownTridentSD {
    default boolean isCharged() {
        return false;
    }

    default void setCharged(boolean isCharged) {

    }

    static boolean shouldBeCharged(Level level, LivingEntity livingEntity, ItemStack item) {
        return livingEntity.getTicksUsingItem() >= ItemStackHelperSD.CHANNELING_CHARGE_TIME && ItemStackHelperSD.canChargeChanneling(level, livingEntity, item);
    }
}