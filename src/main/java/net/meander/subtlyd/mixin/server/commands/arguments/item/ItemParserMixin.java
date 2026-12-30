package net.meander.subtlyd.mixin.server.commands.arguments.item;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemParser.class)
public class ItemParserMixin {
    @Mixin(targets = "net.minecraft.commands.arguments.item.ItemParser$State")
    public abstract static class ItemParserStateMixin {
        @ModifyExpressionValue(
                method = "readItem",
                at = @At(
                        value = "INVOKE",
                        target = "Lnet/minecraft/resources/Identifier;read(Lcom/mojang/brigadier/StringReader;)Lnet/minecraft/resources/Identifier;"
                )
        )
        private Identifier resolveItem(Identifier original) {
            return IdentifierSD.commandFallback(original, BuiltInRegistries.ITEM::containsKey);
        }
    }
}