package net.meander.subtlyd.mixin.common.world.level.material;

import net.meander.subtlyd.tags.BiomeTagsSD;
import net.meander.subtlyd.world.level.GameRulesSD;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.WaterFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WaterFluid.class)
public class WaterFluidMixin {
    @Inject(method = "entityInside", at = @At("TAIL"))
    private void entityInside(Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, CallbackInfo ci) {
        MinecraftServer server = level.getServer();

        if (server != null && entity instanceof Player) {
            GameRules gameRules = server.getGameRules();

            if (gameRules.get(GameRulesSD.ADVANCED_HOMEOSTASIS)) {
                Holder<Biome> biome = level.getBiome(pos);

                if (biome.is(BiomeTagsSD.HAS_FRIGID_WATER) && level.getBrightness(LightLayer.BLOCK, pos) < 13) {
                    effectApplier.apply(InsideBlockEffectType.FREEZE);
                }
            }
        }
    }
}
