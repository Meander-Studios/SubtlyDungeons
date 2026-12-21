package net.meander.subtlyd.mixin.client;

import net.meander.subtlyd.client.OptionsSD;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public class OptionsMixin implements OptionsSD {
    @Inject(method = "processOptions", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;processDumpedOptions(Lnet/minecraft/client/Options$OptionAccess;)V"))
    private void processOptions(Options.FieldAccess access, CallbackInfo ci) {
        if (((Options) (Object) this) instanceof Options options) {
            access.process("camera_shake", options.cameraShake());
            access.process("experimental_gui", options.experimentalGui());
            access.process("shield_crouch", options.shieldCrouch());
            access.process("shield_animation", options.shieldAnimation());
            access.process("shield_indicator", options.shieldIndicator());
            access.process("tutorials", options.tutorials());
        }
    }

    @Inject(method = "processDumpedOptions(Lnet/minecraft/client/Options$OptionAccess;)V", at = @At("HEAD"))
    private void processDumpedOptions(Options.OptionAccess access, CallbackInfo ci) {
        if (((Options) (Object) this) instanceof Options options) {
            access.process("entity_culling", options.entityCulling());
            access.process("fancy_entities", options.fancyEntities());
            access.process("server_safe_mode", options.serverSafeMode());
        }
    }
}
