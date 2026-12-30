package net.meander.subtlyd.world.timeline;

import net.meander.subtlyd.resources.IdentifierSD;
import net.meander.subtlyd.world.clock.ClockTimeMarkersSD;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.timeline.Timeline;

/**
 * @see net.minecraft.world.timeline.Timelines
 */
public interface TimelinesSD {
    ResourceKey<Timeline> TIME_MARKERS = ResourceKey.create(Registries.TIMELINE, IdentifierSD.identifier("time_markers"));

    static void bootstrap(final BootstrapContext<Timeline> context) {
        HolderGetter<WorldClock> clocks = context.lookup(Registries.WORLD_CLOCK);
        Holder.Reference<WorldClock> overworldClock = clocks.getOrThrow(WorldClocks.OVERWORLD);

        context.register(
                TIME_MARKERS,
                Timeline.builder(overworldClock)
                        .setPeriodTicks(SharedConstants.TICKS_PER_GAME_DAY)
                        .addTimeMarker(ClockTimeMarkersSD.SUNRISE, 23000, true)
                        .addTimeMarker(ClockTimeMarkersSD.SUNSET, 12000, true)
                        .build()
        );
    }
}