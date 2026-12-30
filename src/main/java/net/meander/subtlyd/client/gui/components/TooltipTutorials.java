package net.meander.subtlyd.client.gui.components;

import net.meander.subtlyd.resources.IdentifierSD;
import net.meander.subtlyd.tags.BlockItemTagsSD;
import net.minecraft.references.BlockItemIds;
import net.minecraft.references.ItemIds;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;

import java.util.*;

public final class TooltipTutorials {
    private static final String TAG_PREFIX = "tooltip_tutorial/";
    private static final Map<Identifier, Definition> DEFINITIONS = new LinkedHashMap<>();

    public static final Definition ANVILS = tag(ItemTags.ANVIL);
    public static final Definition BARREL = item(BlockItemIds.BARREL.item());
    public static final Definition CHEST = item(BlockItemIds.CHEST.item());
    public static final Definition SHULKER_BOXES = tag(ItemTags.SHULKER_BOXES);
    public static final Definition COPPER_CHESTS = tag(BlockItemTags.COPPER_CHESTS.item());
    public static final Definition BLAST_FURNACE = item(BlockItemIds.BLAST_FURNACE.item());
    public static final Definition BREWING_STAND = item(BlockItemIds.BREWING_STAND.item());
    public static final Definition CARTOGRAPHY_TABLE = item(BlockItemIds.CARTOGRAPHY_TABLE.item());
    public static final Definition CAULDRON = item(BlockItemIds.CAULDRON.item());
    public static final Definition COMPARATOR = item(BlockItemIds.COMPARATOR.item());
    public static final Definition COMPOSTER = item(BlockItemIds.COMPOSTER.item());
    public static final Definition CRAFTER = item(BlockItemIds.CRAFTER.item());
    public static final Definition CRAFTING_TABLE = item(BlockItemIds.CRAFTING_TABLE.item());
    public static final Definition DISPENSER = item(BlockItemIds.DISPENSER.item());
    public static final Definition DROPPER = item(BlockItemIds.DROPPER.item());
    public static final Definition ENCHANTING_TABLE = item(BlockItemIds.ENCHANTING_TABLE.item());
    public static final Definition ENDER_CHEST = item(BlockItemIds.ENDER_CHEST.item());
    public static final Definition FURNACE = item(BlockItemIds.FURNACE.item());
    public static final Definition GRINDSTONE = item(BlockItemIds.GRINDSTONE.item());
    public static final Definition HONEY_BLOCK = item(BlockItemIds.HONEY_BLOCK.item());
    public static final Definition HOPPER = item(BlockItemIds.HOPPER.item());
    public static final Definition LECTERN = item(BlockItemIds.LECTERN.item());
    public static final Definition LODESTONE = item(BlockItemIds.LODESTONE.item());
    public static final Definition LOOM = item(BlockItemIds.LOOM.item());
    public static final Definition OBSERVER = item(BlockItemIds.OBSERVER.item());
    public static final Definition PISTON = item(BlockItemIds.PISTON.item());
    public static final Definition REPEATER = item(BlockItemIds.REPEATER.item());
    public static final Definition SLIME_BLOCK = item(BlockItemIds.SLIME_BLOCK.item());
    public static final Definition SMITHING_TABLE = item(BlockItemIds.SMITHING_TABLE.item());
    public static final Definition SMOKER = item(BlockItemIds.SMOKER.item());
    public static final Definition SPONGE = item(BlockItemIds.SPONGE.item());
    public static final Definition STICKY_PISTON = item(BlockItemIds.STICKY_PISTON.item());
    public static final Definition STONECUTTER = item(BlockItemIds.STONECUTTER.item());

    public static final Definition BONE_MEAL = item(ItemIds.BONE_MEAL);
    public static final Definition BRUSH = item(ItemIds.BRUSH);
    public static final Definition COMPASS = item(ItemIds.COMPASS);
    public static final Definition FLINT_AND_STEEL = item(ItemIds.FLINT_AND_STEEL);
    public static final Definition OMINOUS_BOTTLE = item(ItemIds.OMINOUS_BOTTLE);
    public static final Definition RECOVERY_COMPASS = item(ItemIds.RECOVERY_COMPASS);
    public static final Definition SHEARS = item(ItemIds.SHEARS);
    public static final Definition TOTEM_OF_UNDYING = item(ItemIds.TOTEM_OF_UNDYING);
    public static final Definition WOOLS = tag(ItemTags.WOOL);

    public static final Definition REDSTONE_POWERED = tag(BlockItemTagsSD.REDSTONE_POWERED.item());
    public static final Definition REDSTONE_POWER_SOURCES = tag(BlockItemTagsSD.REDSTONE_POWER_SOURCES.item());
    public static final Definition REDSTONE_CONDUCTORS = tag(BlockItemTagsSD.REDSTONE_CONDUCTORS.item());

    private TooltipTutorials() {

    }

    public static Collection<Definition> all() {
        return Collections.unmodifiableCollection(DEFINITIONS.values());
    }

    private static ExtraCodecs.TagOrElementLocation target(ResourceKey<Item> item) {
        return new ExtraCodecs.TagOrElementLocation(item.identifier(), false);
    }

    private static ExtraCodecs.TagOrElementLocation target(TagKey<Item> tag) {
        return new ExtraCodecs.TagOrElementLocation(tag.location(), true);
    }

    private static Definition item(ResourceKey<Item> item) {
        return add(item.identifier().getPath(), target(item));
    }

    private static Definition tag(TagKey<Item> tag) {
        String path = tag.location().getPath();

        if (path.startsWith(TAG_PREFIX)) {
            path = path.substring(TAG_PREFIX.length());
        }

        return add(path, target(tag));
    }

    private static Definition add(String path, ExtraCodecs.TagOrElementLocation... targets) {
        Identifier id = IdentifierSD.identifier(path);
        Definition definition = new Definition(id, List.of(targets));

        if (DEFINITIONS.putIfAbsent(id, definition) != null) {
            throw new IllegalStateException("Duplicate tooltip tutorial: " + id);
        }

        return definition;
    }

    public record Definition(Identifier id, List<ExtraCodecs.TagOrElementLocation> targets) {
        public String translationKey() {
            return "tooltip_tutorial." + id.getNamespace() + "." + id.getPath().replace('/', '.');
        }
    }
}