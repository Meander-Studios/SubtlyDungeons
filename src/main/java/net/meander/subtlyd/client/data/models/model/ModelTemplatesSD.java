package net.meander.subtlyd.client.data.models.model;

import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureSlot;

import java.util.Optional;

/**
 * @see net.minecraft.client.data.models.model.ModelTemplates
 */
public class ModelTemplatesSD {
    public static final ModelTemplate OVERHANG_BLOCK = new ModelTemplate(
            Optional.of(IdentifierSD.identifier("block/overhang_block")),
            Optional.empty(),
            TextureSlot.NORTH,
            TextureSlot.EAST,
            TextureSlot.SOUTH,
            TextureSlot.WEST,
            TextureSlot.PARTICLE
    );
}
