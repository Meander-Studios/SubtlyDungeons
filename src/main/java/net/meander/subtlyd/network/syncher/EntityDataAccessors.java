package net.meander.subtlyd.network.syncher;

import net.meander.subtlyd.util.UtilSD;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.monster.zombie.Zombie;

public class EntityDataAccessors {
    public static final EntityDataAccessor<Boolean> DATA_ID_ZOMBIE_LEADER = SynchedEntityData.defineId(Zombie.class, EntityDataSerializers.BOOLEAN);
    public static EntityDataAccessor<Boolean> DATA_ID_CHARGED_TRIDENT;

    public static void definitions() {
        UtilSD.LOGGER.debug("Defining synched entity data...");}
}
