package net.meander.subtlyd.world.entity.monster;

import net.meander.subtlyd.tags.BiomeTagsSD;
import net.meander.subtlyd.world.entity.EntityTypesSD;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * @see Monster
 */
public class MonsterSD {
    public static void spawnTemperatureVariant(
            Monster monster,
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason spawnReason,
            SpawnGroupData groupData,
            CallbackInfoReturnable<SpawnGroupData> cir
    ) {
        if (spawnReason == EntitySpawnReason.NATURAL || spawnReason == EntitySpawnReason.REINFORCEMENT || spawnReason == EntitySpawnReason.CHUNK_GENERATION) {
            RandomSource random = level.getRandom();
            BlockPos pos = monster.blockPosition();

            if (difficulty.isHarderThan(random.nextFloat() * 3.0F)) {
                Holder<Biome> biome = level.getBiome(pos);
                UndeadVariant variantType = UndeadVariant.NORMAL;
                Monster undead = null;
                ServerLevel serverLevel = level.getLevel();

                if (level.canSeeSky(pos)) {
                    EntityType<? extends Monster> monsterVariant;

                    if (biome.is(BiomeTagsSD.SPAWNS_COLD_VARIANT_MONSTERS)) {
                        variantType = UndeadVariant.COLD;
                    } else if (biome.is(BiomeTagsSD.SPAWNS_DRY_VARIANT_MONSTERS)) {
                        variantType = UndeadVariant.DRY;
                    } else if (biome.is(BiomeTagsSD.SPAWNS_SWAMPY_VARIANT_MONSTERS)) {
                        variantType = UndeadVariant.SWAMPY;
                    } else if (biome.is(BiomeTagsSD.SPAWNS_AQUATIC_VARIANT_MONSTERS)) {
                        variantType = UndeadVariant.AQUATIC;
                    }

                    monsterVariant = getUndeadVariant(monster, variantType);

                    if (monsterVariant != null && monsterVariant != monster.getType()) {
                        undead = monsterVariant.create(serverLevel, spawnReason);
                    }
                }

                if (undead != null) {
                    undead.moveOrInterpolateTo(monster.position(), monster.getYRot(), monster.getXRot());
                    undead.finalizeSpawn(level, difficulty, spawnReason, groupData);
                    level.addFreshEntity(undead);
                    monster.discard();
                    cir.setReturnValue(groupData);
                }
            }
        }
    }

    public static EntityType<? extends Monster> getUndeadVariant(Monster monster, UndeadVariant variant) {
        if (monster.is(EntityTypes.ZOMBIE)) {
            return switch (variant) {
                case COLD -> EntityTypes.FROSTBITE;
                case DRY -> EntityTypes.HUSK;
                case AQUATIC -> EntityTypes.DROWNED;
                default -> EntityTypes.ZOMBIE;
            };
        } else if (monster.is(EntityTypes.SKELETON)) {
            return switch (variant) {
                case COLD -> EntityTypes.STRAY;
                case DRY -> EntityTypes.PARCHED;
                case AQUATIC -> EntityTypesSD.SUNKEN;
                case SWAMPY -> EntityTypes.BOGGED;
                default -> EntityTypes.SKELETON;
            };
        }

        return null;
    }
}
