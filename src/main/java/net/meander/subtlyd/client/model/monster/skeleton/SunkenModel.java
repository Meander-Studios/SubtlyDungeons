package net.meander.subtlyd.client.model.monster.skeleton;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;

public class SunkenModel extends SkeletonModel<SkeletonRenderState> {
	public SunkenModel(ModelPart root) {
		super(root);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
		PartDefinition root = mesh.getRoot();

		SkeletonModel.createDefaultSkeletonMesh(root);

		PartDefinition head = root.getChild("head");

		head.addOrReplaceChild(
				"coral_1",
				CubeListBuilder.create()
						.texOffs(48, 16).mirror().addBox(0.0F, -15.0F, -4.01F, 8.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
						.texOffs(62, 25).mirror().addBox(-1.0F, -12.0F, -4.0F, 1.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.ZERO
		);
		head.addOrReplaceChild(
				"coral_2",
				CubeListBuilder.create().texOffs(49, 27).mirror().addBox(2.0F, -8.0F, -1.0F, 6.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-3.0F, -2.0F, -2.0F, -1.5708F, 0.0F, 0.0F)
		);

		PartDefinition body = root.getChild("body");

		body.addOrReplaceChild(
				"coral_3",
				CubeListBuilder.create().texOffs(12, 30).mirror().addBox(2.0F, 12.0F, -2.0F, 2.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.ZERO
		);

		PartDefinition rightLeg = root.getChild("right_leg");

		rightLeg.addOrReplaceChild(
				"legGrowth_r1",
				CubeListBuilder.create().texOffs(28, 4).addBox(2.0F, -8.0F, -1.0F, 6.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.0F, 5.0F, -6.0F, -1.5708F, 0.0F, 0.0F)
		);

		return LayerDefinition.create(mesh, 64, 32);
	}
}