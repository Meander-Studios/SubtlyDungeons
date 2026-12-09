package net.meander.subtlyd.world.entity.ai.attributes;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.meander.subtlyd.world.entity.EntityTypesSD;
import net.meander.subtlyd.world.entity.monster.skeleton.Sunken;

/**
 * @see net.minecraft.world.entity.ai.attributes.DefaultAttributes
 */
public class DefaultAttributesSD {
    @SuppressWarnings("DataFlowIssue")
    public static void registration() {
        FabricDefaultAttributeRegistry.register(EntityTypesSD.SUNKEN, Sunken.createAttributes());
    }
}
