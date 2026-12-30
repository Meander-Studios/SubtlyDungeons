package net.meander.subtlyd.tags;

import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;

public class MobEffectTagsSD {
    public static final TagKey<MobEffect> SUPPORTS_DEEP_WATER_VISION = create("supports_deep_water_vision");

    private static TagKey<MobEffect> create(String name) {
        return TagKey.create(Registries.MOB_EFFECT, IdentifierSD.identifier(name));
    }
}
