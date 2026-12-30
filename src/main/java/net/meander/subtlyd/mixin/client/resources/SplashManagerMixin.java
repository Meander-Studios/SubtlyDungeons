package net.meander.subtlyd.mixin.client.resources;

import net.meander.subtlyd.SharedConstantsSD;
import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mixin(SplashManager.class)
public class SplashManagerMixin {
    @Inject(method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Ljava/util/List;", at = @At("RETURN"), cancellable = true)
    private void appendCustomSplash(ResourceManager manager, ProfilerFiller profiler, CallbackInfoReturnable<List<Component>> cir) {
        List<Component> originalSplashes = cir.getReturnValue();
        List<Component> newSplashes = new ArrayList<>(originalSplashes);
        Identifier splashLocation = IdentifierSD.identifier("texts/splashes.txt");

        try {
            Optional<Resource> resource = manager.getResource(splashLocation);

            if (resource.isPresent()) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.get().open(), StandardCharsets.UTF_8))) {
                    String line;

                    while ((line = reader.readLine()) != null) {
                        line = line.trim();

                        if (!line.isEmpty()) {
                            newSplashes.add(Component.literal(line).withStyle(ChatFormatting.YELLOW));
                        }
                    }
                }
            }
        } catch (Exception e) {
            SharedConstantsSD.LOGGER.error("Failed to load custom splash text: {}", e.getMessage());
        }
        cir.setReturnValue(newSplashes);
    }
}