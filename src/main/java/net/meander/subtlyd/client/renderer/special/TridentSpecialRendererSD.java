package net.meander.subtlyd.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

/**
 * @see net.minecraft.client.renderer.special.TridentSpecialRenderer
 */
public interface TridentSpecialRendererSD {
    Identifier CHARGE_TEXTURE = IdentifierSD.identifier("textures/item/electric_charge.png");

    default void submitAura(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, float ageInTicks, int lightCoords) {

    }

    static void submitAura(TridentModel model, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, float ageInTicks, int lightCoords) {
        float uvOffset = ageInTicks * 0.01F % 1.0F;

        submitNodeCollector.order(1).submitModel(
                model,
                Unit.INSTANCE,
                poseStack,
                RenderTypes.energySwirl(CHARGE_TEXTURE, uvOffset, uvOffset),
                lightCoords,
                OverlayTexture.NO_OVERLAY,
                0
        );
    }
}