package net.meander.subtlyd.mixin.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.meander.subtlyd.client.renderer.special.TridentSpecialRendererSD;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.TridentSpecialRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(TridentSpecialRenderer.class)
public class TridentSpecialRendererMixin implements TridentSpecialRendererSD {
    @Shadow @Final private TridentModel model;

    @Override
    public void submitAura(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, float ageInTicks, int lightCoords) {
        TridentSpecialRendererSD.submitAura(model, poseStack, submitNodeCollector, ageInTicks, lightCoords);
    }
}