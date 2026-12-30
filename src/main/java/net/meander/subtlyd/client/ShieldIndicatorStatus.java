package net.meander.subtlyd.client;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ByIdMap;

import java.util.function.IntFunction;

/**
 * @see net.minecraft.client.AttackIndicatorStatus
 */
public enum ShieldIndicatorStatus {
	OFF(0, "options.off"),
	CROSSHAIR(1, "options.block.crosshair"),
	HOTBAR(2, "options.block.hotbar");

	private static final IntFunction<ShieldIndicatorStatus> BY_ID = ByIdMap.continuous(s -> s.id, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
	public static final Codec<ShieldIndicatorStatus> LEGACY_CODEC = Codec.INT.xmap(BY_ID::apply, s -> s.id);
	private final int id;
	private final Component caption;

	ShieldIndicatorStatus(final int id, final String key) {
		this.id = id;
		caption = Component.translatable(key);
	}

	public Component caption() {
		return caption;
	}
}