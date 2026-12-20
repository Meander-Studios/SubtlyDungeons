package net.meander.subtlyd.world.entity;

import net.meander.subtlyd.world.entity.monster.skeleton.Sunken;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * @see net.minecraft.world.entity.SpawnPlacements
 */
public class SpawnPlacementsSD {
    public static void registration() {
        SpawnPlacements.register(EntityTypesSD.SUNKEN, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Sunken::checkSunkenSpawnRules);
    }
}
