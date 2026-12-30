package net.meander.subtlyd.mixin.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.meander.subtlyd.client.renderer.entity.state.ThrownTridentRenderStateSD;
import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.TridentSpecialRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TridentSpecialRenderer.class)
public class TridentSpecialRendererMixin {
    @Shadow @Final private TridentModel model;

    @Inject(method = "submit", at = @At("TAIL"))
    private void renderElectricity(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player != null && ThrownTridentRenderStateSD.CHANNELING_CHARGE.get()) {
            float scrollTime = (float) minecraft.player.tickCount + minecraft.getDeltaTracker().getGameTimeDeltaTicks();
            float uVOffset = scrollTime * 0.01F;
            RenderType auraRenderType = RenderTypes.energySwirl(IdentifierSD.identifier("textures/item/electric_charge.png"), uVOffset, uVOffset);

            poseStack.pushPose();
            submitNodeCollector.submitCustomGeometry(poseStack, auraRenderType, (pose, vertexConsumer) -> {
                PoseStack newStack = new PoseStack();

                newStack.last().pose().set(pose.pose());
                newStack.last().normal().set(pose.normal());
                newStack.scale(1.0F, 1.0F, 1.0F);
                model.renderToBuffer(newStack, vertexConsumer, lightCoords, overlayCoords, 0xFFFFFFFF);
            });

            poseStack.popPose();
        }
    }
}
