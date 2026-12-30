package net.meander.subtlyd.mixin.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.meander.subtlyd.client.renderer.item.ItemStackRenderStateSD;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.TridentSpecialRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStackRenderState.class)
public class ItemStackRenderStateMixin implements ItemStackRenderStateSD {
    @Shadow private int activeLayerCount;
    @Shadow private ItemStackRenderState.LayerRenderState[] layers;

    @Override
    public void setCharged(boolean isCharged) {
        for (int i = 0; i < this.activeLayerCount; i++) {
            layers[i].setCharged(isCharged);
        }
    }

    @Mixin(ItemStackRenderState.LayerRenderState.class)
    public static class LayerRenderStateMixin implements ItemStackRenderStateSD.LayerRenderStateSD {
        @Shadow private SpecialModelRenderer<Object> specialRenderer;
        private boolean isCharged;

        @Override
        public void setCharged(boolean isCharged) {
            this.isCharged = isCharged;
        }

        @Inject(method = "clear", at = @At("TAIL"))
        private void clearCharged(CallbackInfo ci) {
            isCharged = false;
        }

        @Inject(
                method = "submit",
                at = @At(
                        value = "INVOKE",
                        target = "Lnet/minecraft/client/renderer/special/SpecialModelRenderer;submit(Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V",
                        shift = At.Shift.AFTER
                )
        )
        private void submitTridentAura(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, int outlineColor, CallbackInfo ci) {
            SpecialModelRenderer<?> renderer = specialRenderer;
            Minecraft minecraft = Minecraft.getInstance();

            if (isCharged && renderer instanceof TridentSpecialRenderer tridentRenderer && minecraft.player != null) {
                float ageInTicks = minecraft.player.tickCount + minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);

                tridentRenderer.submitAura(poseStack, submitNodeCollector, ageInTicks, lightCoords);
            }
        }
    }
}