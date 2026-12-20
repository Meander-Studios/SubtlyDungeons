package net.meander.subtlyd.mixin.common.world.level.block.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.meander.subtlyd.advancements.triggers.CriteriaTriggersSD;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(ConduitBlockEntity.class)
public class ConduitBlockEntityMixin {
    private static final int BLOCKS_PER_LEVEL = 7;

    @WrapOperation(
            method = "serverTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/ConduitBlockEntity;updateShape(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Ljava/util/List;)Z"
            )
    )
    private static boolean grantAdvancement(final Level level, final BlockPos worldPosition, final List<BlockPos> effectBlocks, final Operation<Boolean> original) {
        int previousLevel = effectBlocks.size() / BLOCKS_PER_LEVEL;
        boolean active = original.call(level, worldPosition, effectBlocks);
        int newLevel = effectBlocks.size() / BLOCKS_PER_LEVEL;

        if (active && newLevel > previousLevel) {
            int x = worldPosition.getX();
            int y = worldPosition.getY();
            int z = worldPosition.getZ();

            for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(x, y, z, x, y - 4, z).inflate(10.0, 5.0, 10.0))) {
                CriteriaTriggersSD.CONSTRUCT_CONDUIT.trigger(player, newLevel);
            }
        }

        return active;
    }
}