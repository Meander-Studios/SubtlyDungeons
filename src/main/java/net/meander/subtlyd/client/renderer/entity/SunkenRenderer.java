package net.meander.subtlyd.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.meander.subtlyd.client.model.geom.ModelLayersSD;
import net.meander.subtlyd.resources.IdentifierSD;
import net.meander.subtlyd.world.entity.monster.skeleton.Sunken;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * @see net.minecraft.client.renderer.entity.ParchedRenderer
 */
public class SunkenRenderer extends AbstractSkeletonRenderer<Sunken, SkeletonRenderState> {
	private static final Identifier SUNKEN_LOCATION = IdentifierSD.identifier("textures/entity/skeleton/sunken.png");

	public SunkenRenderer(final EntityRendererProvider.Context context) {
		super(context, ModelLayersSD.SUNKEN, ModelLayersSD.SUNKEN_ARMOR);
	}

	protected void setupRotations(final SkeletonRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
		super.setupRotations(state, poseStack, bodyRot, entityScale);

		float swimAmount = state.swimAmount;

		if (swimAmount > 0.0F) {
			float targetRotationX = -10.0F - state.xRot;
			float rotationX = Mth.lerp(swimAmount, 0.0F, targetRotationX);

			poseStack.rotateAround(Axis.XP.rotationDegrees(rotationX), 0.0F, state.boundingBoxHeight / 2.0F / entityScale, 0.0F);
		}
	}

	public Identifier getTextureLocation(final SkeletonRenderState state) {
		return SUNKEN_LOCATION;
	}

	public SkeletonRenderState createRenderState() {
		return new SkeletonRenderState();
	}
}
