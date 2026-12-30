package net.meander.subtlyd.world.clock;

import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.clock.ClockTimeMarker;
import net.minecraft.world.clock.ClockTimeMarkers;

/**
 * @see ClockTimeMarkers
 */
public interface ClockTimeMarkersSD {
	ResourceKey<ClockTimeMarker> SUNRISE = createKey("sunrise");
	ResourceKey<ClockTimeMarker> SUNSET = createKey("sunset");

	static ResourceKey<ClockTimeMarker> createKey(final String name) {
		return ResourceKey.create(ClockTimeMarkers.ROOT_ID, IdentifierSD.identifier(name));
	}
}
