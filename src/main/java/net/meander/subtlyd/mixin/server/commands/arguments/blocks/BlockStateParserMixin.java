package net.meander.subtlyd.mixin.server.commands.arguments.blocks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockStateParser.class)
public abstract class BlockStateParserMixin {
    @ModifyExpressionValue(
            method = "readBlock",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/resources/Identifier;read(Lcom/mojang/brigadier/StringReader;)Lnet/minecraft/resources/Identifier;"
            )
    )
    private Identifier resolveBlock(Identifier original) {
        return IdentifierSD.commandFallback(original, BuiltInRegistries.BLOCK::containsKey);
    }
}