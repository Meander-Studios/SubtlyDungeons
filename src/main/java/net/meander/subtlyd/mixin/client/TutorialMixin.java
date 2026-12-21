package net.meander.subtlyd.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.tutorial.Tutorial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Tutorial.class)
public abstract class TutorialMixin {
    @SuppressWarnings("FieldMayBeFinal")
    private static boolean TUTORIALS_ENABLED = Minecraft.getInstance().options.tutorials().get();

    @Inject(method = {"tick", "start", "onInput", "onMouse", "onLookAt", "onDestroyBlock", "onOpenInventory", "onGetItem", "onInventoryAction"}, at = @At("HEAD"), cancellable = true)
    private void pauseTutorial(CallbackInfo ci) {
        if (!TUTORIALS_ENABLED) {
            ci.cancel();
        }
    }
}