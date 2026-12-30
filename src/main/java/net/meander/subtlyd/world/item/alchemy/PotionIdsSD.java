package net.meander.subtlyd.world.item.alchemy;

import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.alchemy.Potion;

/**
 * @see net.minecraft.world.item.alchemy.PotionIds
 */
public class PotionIdsSD {
    public static final ResourceKey<Potion> DECAY = register("decay");

    private static ResourceKey<Potion> register(final String name) {
        return ResourceKey.create(Registries.POTION, IdentifierSD.identifier(name));
    }
}
