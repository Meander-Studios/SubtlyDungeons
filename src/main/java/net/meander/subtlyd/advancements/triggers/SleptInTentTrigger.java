package net.meander.subtlyd.advancements.triggers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

public class SleptInTentTrigger extends SimpleCriterionTrigger<SleptInTentTrigger.TriggerInstance> {
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player) {
        trigger(player, instance -> instance.matches(player));
    }

    public record TriggerInstance(Optional<Holder<LootItemCondition>> player, Optional<Integer> minDistanceFromBed) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                        LootItemCondition.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                        Codec.INT.optionalFieldOf("min_distance").forGetter(TriggerInstance::minDistanceFromBed)
                ).apply(instance, TriggerInstance::new)
        );

        public boolean matches(ServerPlayer player) {
            if (minDistanceFromBed.isPresent()) {
                ServerPlayer.RespawnConfig respawnConfig = player.getRespawnConfig();

                if (respawnConfig != null) {
                    LevelData.RespawnData respawn = respawnConfig.respawnData();
                    BlockPos pos = respawn.pos();

                    if (player.level().dimension() != respawn.dimension()) {
                        return true;
                    }

                    return !player.blockPosition().closerThan(pos, minDistanceFromBed.get());
                }
            }
            return false;
        }

        public static Criterion<TriggerInstance> campedFarAway(int minDistance) {
            return CriteriaTriggersSD.SLEPT_IN_TENT.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(minDistance)));
        }
    }
}
