package net.meander.subtlyd.world.item.enchantment;

import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.function.UnaryOperator;

/**
 * @see net.minecraft.world.item.enchantment.EnchantmentEffectComponents
 */
public final class EnchantmentEffectComponentsSD {
    public static final DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> WATER_INERTIA = register(
            "water_inertia",
            builder -> builder.persistent(
                    EnchantmentEffectComponents.validatedListCodec(
                            ConditionalEffect.codec(EnchantmentValueEffect.CODEC),
                            LootContextParamSets.ENCHANTED_ITEM
                    )
            )
    );

    public static void init() {

    }

    private static <T> DataComponentType<T> register(final String id, final UnaryOperator<DataComponentType.Builder<T>> builder) {
        return Registry.register(
                BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE,
                IdentifierSD.identifier(id),
                builder.apply(DataComponentType.builder()).build()
        );
    }
}