package net.meander.subtlyd.mixin.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.meander.subtlyd.tags.ItemTagsSD;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin<S extends HumanoidRenderState> {
    private static final int INVISIBILITY_ENCHANTABILITY_THRESHOLD = 15;

    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    private void hideArmor(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, ItemStack itemStack, EquipmentSlot slot, int lightCoords, S state, CallbackInfo ci) {
        if (itemStack.is(ItemTagsSD.INVISIBILITY_REACTIVE_EQUIPMENT)) {

            if (state.isArmorHidden() || (state.isInvisible && reactsToPotion(itemStack))) {
                ci.cancel();
            }
        }
    }

    private static boolean reactsToPotion(ItemStack itemStack) {
        Enchantable enchantable = itemStack.get(DataComponents.ENCHANTABLE);

        return enchantable != null && enchantable.value() >= INVISIBILITY_ENCHANTABILITY_THRESHOLD;
    }
}
