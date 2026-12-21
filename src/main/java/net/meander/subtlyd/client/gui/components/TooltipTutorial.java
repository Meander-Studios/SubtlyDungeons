package net.meander.subtlyd.client.gui.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.ExtraCodecs;

import java.util.List;

public record TooltipTutorial(List<ExtraCodecs.TagOrElementLocation> items, List<Component> description) {
    public static final Codec<TooltipTutorial> CODEC = RecordCodecBuilder.create(i -> i.group(
            ExtraCodecs.compactListCodec(ExtraCodecs.TAG_OR_ELEMENT_ID)
                    .fieldOf("items")
                    .forGetter(TooltipTutorial::items),
            ExtraCodecs.compactListCodec(ComponentSerialization.CODEC)
                    .fieldOf("description")
                    .forGetter(TooltipTutorial::description)
            ).apply(i, TooltipTutorial::new)
    );
}