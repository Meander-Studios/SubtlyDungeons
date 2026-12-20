package net.meander.subtlyd.mixin.client.gui.screens.options;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.options.OnlineOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OnlineOptionsScreen.class)
public class OnlineOptionsScreenMixin {
    @Inject(method = "addOptions", at = @At("TAIL"))
    private void options(CallbackInfo ci) {
        OnlineOptionsScreen screen = (OnlineOptionsScreen) (Object) this;
        Options options = Minecraft.getInstance().options;
        OptionsList list = screen.list;

        if (list != null) {
            list.addBig(options.serverSafeMode());
        }
    }
}