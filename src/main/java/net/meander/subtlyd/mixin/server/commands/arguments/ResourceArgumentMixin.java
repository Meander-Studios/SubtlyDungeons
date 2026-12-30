package net.meander.subtlyd.mixin.server.commands.arguments;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ResourceArgument.class)
public abstract class ResourceArgumentMixin {
    @Shadow @Final private ResourceKey<? extends Registry<?>> registryKey;

    @ModifyExpressionValue(method = "parse*", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/Identifier;read(Lcom/mojang/brigadier/StringReader;)Lnet/minecraft/resources/Identifier;"))
    private Identifier resolveResource(Identifier original, @Local(argsOnly = true, name = "context") ParseContext context) {
        return IdentifierSD.commandFallback(original, candidate -> context.holderGetters()
                .get(ResourceKey.create(registryKey, candidate))
                .isPresent()
        );
    }
}