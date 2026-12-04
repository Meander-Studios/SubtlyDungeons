package net.meander.subtlyd.mixin.client.gui.screens.options.controls;

import net.meander.subtlyd.client.gui.screens.CommandMacrosScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(ControlsScreen.class)
public class ControlsScreenMixin {
    @Inject(method = "options", at = @At("RETURN"), cancellable = true)
    private static void options(Options options, CallbackInfoReturnable<OptionInstance<?>[]> cir) {
        List<OptionInstance<?>> optionInstanceList = new ArrayList<>(List.of(cir.getReturnValue().clone()));

        optionInstanceList.add(3, options.shieldCrouch());
        cir.setReturnValue(optionInstanceList.toArray(new OptionInstance[0]));
    }

    @Redirect(method = "addOptions", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/OptionsList;addSmall([Lnet/minecraft/client/OptionInstance;)V"))
    private void addOptionsWithMacrosButton(OptionsList list, OptionInstance<?>[] options) {
        list.addSmall(options);

        ControlsScreen screen = (ControlsScreen) (Object) this;
        Button commandMacros = Button.builder(Component.translatable("options.command_macros"), _ -> Minecraft.getInstance().setScreenAndShow(new CommandMacrosScreen(screen))).build();

        List<OptionsList.AbstractEntry> entries = list.children();

        if (!entries.isEmpty() && entries.getLast() instanceof OptionsList.Entry lastEntry) {
            if (lastEntry.children.size() == 1) {
                lastEntry.children = List.of(lastEntry.children.getFirst(), new OptionsList.OptionInstanceWidget(commandMacros));

                return;
            }
        }

        list.addSmall(List.of(commandMacros));
    }
}