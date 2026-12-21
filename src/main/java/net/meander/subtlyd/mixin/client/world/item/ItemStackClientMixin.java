package net.meander.subtlyd.mixin.client.world.item;

import net.meander.subtlyd.client.gui.components.TooltipTutorialManager;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ItemStack.class)
public class ItemStackClientMixin {
    @Inject(method = "getTooltipLines", at = @At("RETURN"))
    private void addTutorialTooltip(final Item.TooltipContext context, final Player player, final TooltipFlag tooltipFlag, CallbackInfoReturnable<List<Component>> cir) {
        List<Component> lines = cir.getReturnValue();
        ItemStack itemStack = (ItemStack) (Object) this;

        if (Minecraft.getInstance().options.tutorials().get() && !lines.isEmpty()) {
            int index = 1;

            for (TooltipTutorialManager.Entry entry : TooltipTutorialManager.INSTANCE.entriesFor(itemStack)) {
                Component styled = Component.empty().withStyle(Style.EMPTY.withColor(entry.color())).append(entry.description());

                lines.add(index++, styled);
            }
        }
    }
}