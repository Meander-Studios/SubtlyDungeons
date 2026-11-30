package net.meander.subtlyd.data.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.meander.subtlyd.tags.MobEffectTagsSD;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

import java.util.concurrent.CompletableFuture;

public class MobEffectTagsProviderSD extends FabricTagsProvider<MobEffect> {
    public MobEffectTagsProviderSD(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, Registries.MOB_EFFECT, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(MobEffectTagsSD.SUPPORTS_DEEP_WATER_VISION)
                .add(MobEffects.WATER_BREATHING.unwrapKey().orElseThrow())
                .add(MobEffects.CONDUIT_POWER.unwrapKey().orElseThrow());
    }
}
