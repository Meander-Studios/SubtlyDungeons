package net.meander.subtlyd.data.worldgen.features;

import net.meander.subtlyd.resources.IdentifierSD;
import net.meander.subtlyd.world.level.levelgen.feature.FeatureTypesSD;
import net.meander.subtlyd.world.level.levelgen.feature.trunkplacers.TrunkPlacerTypeSD;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * @see net.minecraft.data.worldgen.features.FeatureUtils
 */
public class FeatureUtilsSD {
    public static void registration() {
        FeatureTypesSD.registration(BuiltInRegistries.FEATURE_TYPE);
        TrunkPlacerTypeSD.registration();
    }

    public static ResourceKey<Feature> createKey(final String name) {
        return ResourceKey.create(Registries.FEATURE, IdentifierSD.identifier(name));
    }
}
