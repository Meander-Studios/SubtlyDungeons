package net.meander.subtlyd.data;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
import net.meander.subtlyd.client.gui.components.TooltipTutorial;
import net.meander.subtlyd.client.gui.components.TooltipTutorials;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class TooltipTutorialProvider extends FabricCodecDataProvider<TooltipTutorial> {
    public TooltipTutorialProvider(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(packOutput, registriesFuture, PackOutput.Target.RESOURCE_PACK, "tooltip_tutorials", TooltipTutorial.CODEC);
    }

    @Override
    protected void configure(BiConsumer<Identifier, TooltipTutorial> provider, HolderLookup.Provider lookup) {
        for (TooltipTutorials.Definition definition : TooltipTutorials.all()) {
            TooltipTutorial tutorial = new TooltipTutorial(definition.targets(), List.of(Component.translatable(definition.translationKey())));

            provider.accept(definition.id(), tutorial);
        }
    }

    @Override
    public String getName() {
        return "Tooltip Tutorials";
    }
}