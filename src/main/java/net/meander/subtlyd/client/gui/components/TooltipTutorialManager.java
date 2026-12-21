package net.meander.subtlyd.client.gui.components;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.*;

public final class TooltipTutorialManager extends SimpleJsonResourceReloadListener<TooltipTutorial> {
    public static final TooltipTutorialManager INSTANCE = new TooltipTutorialManager();
    public static final int DEFAULT_COLOR = 0xC6C6C6;
    public static final int REDSTONE_COLOR = 0xFF5555;
    private static final String REDSTONE_TAG_PREFIX = "tooltip_tutorial/redstone";

    private Map<Identifier, List<TooltipTutorial>> byItem = Map.of();
    private List<TagEntry> byTag = List.of();

    private TooltipTutorialManager() {
        super(TooltipTutorial.CODEC, FileToIdConverter.json("tooltip_tutorials"));
    }

    private static boolean isRedstoneTag(TagKey<Item> tag) {
        String path = tag.location().getPath();

        return path.equals(REDSTONE_TAG_PREFIX) || path.startsWith(REDSTONE_TAG_PREFIX + "/");
    }

    @Override
    protected void apply(Map<Identifier, TooltipTutorial> prepared, ResourceManager manager, ProfilerFiller profiler) {
        Map<Identifier, List<TooltipTutorial>> items = new HashMap<>();
        List<TagEntry> tags = new ArrayList<>();

        prepared.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
            TooltipTutorial tooltip = entry.getValue();

            for (ExtraCodecs.TagOrElementLocation target : tooltip.items()) {
                if (target.tag()) {
                    TagKey<Item> tag = TagKey.create(Registries.ITEM, target.id());
                    int color = isRedstoneTag(tag) ? REDSTONE_COLOR : DEFAULT_COLOR;

                    tags.add(new TagEntry(tag, color, tooltip));
                } else {
                    items.computeIfAbsent(target.id(), _ -> new ArrayList<>()).add(tooltip);
                }
            }
        });

        Map<Identifier, List<TooltipTutorial>> frozenItems = new HashMap<>(items.size());

        items.forEach((id, list) -> frozenItems.put(id, List.copyOf(list)));

        byItem = Map.copyOf(frozenItems);
        byTag = List.copyOf(tags);
    }

    public List<Entry> entriesFor(ItemStack stack) {
        Map<Component, Integer> ordered = new LinkedHashMap<>();
        List<TooltipTutorial> direct = byItem.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));

        if (direct != null) {
            for (TooltipTutorial tutorial : direct) {
                for (Component line : tutorial.description()) {
                    ordered.putIfAbsent(line, DEFAULT_COLOR);
                }
            }
        }

        for (TagEntry entry : byTag) {
            if (stack.is(entry.tag())) {
                for (Component line : entry.tutorial().description()) {
                    ordered.merge(line, entry.color(), (existing, incoming) -> incoming == REDSTONE_COLOR ? REDSTONE_COLOR : existing);
                }
            }
        }

        List<Entry> result = new ArrayList<>(ordered.size());

        ordered.forEach((line, color) -> result.add(new Entry(line, color)));

        return List.copyOf(result);
    }

    public record Entry(Component description, int color) {

    }

    private record TagEntry(TagKey<Item> tag, int color, TooltipTutorial tutorial) {

    }
}