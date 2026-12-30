package net.meander.subtlyd.mixin.server.commands.suggestions;

import com.google.common.collect.Lists;
import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;
import java.util.function.Function;

@Mixin(SuggestionContext.class)
public interface SuggestionContextMixin {
    @ModifyVariable(method = "filterResources(Ljava/lang/Iterable;Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Consumer;)V", at = @At("HEAD"), argsOnly = true, name = "values")
    private static <T> Iterable<T> setValuesReusable(Iterable<T> values) {
        return Lists.newArrayList(values);
    }

    @Inject(method = "filterResources(Ljava/lang/Iterable;Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Consumer;)V", at = @At("TAIL"))
    private static <T> void suggestSDPaths(Iterable<T> values, String contents, Function<T, Identifier> converter, Consumer<T> consumer, CallbackInfo ci) {
        if (contents.indexOf(Identifier.NAMESPACE_SEPARATOR) == -1) {
            String namespace = IdentifierSD.identifier("").getNamespace();

            for (T value : values) {
                Identifier id = converter.apply(value);

                if (id.getNamespace().equals(namespace) && !SuggestionContext.matchesSubStr(contents, id.getNamespace()) && SuggestionContext.matchesSubStr(contents, id.getPath())) {
                    consumer.accept(value);
                }
            }
        }
    }
}