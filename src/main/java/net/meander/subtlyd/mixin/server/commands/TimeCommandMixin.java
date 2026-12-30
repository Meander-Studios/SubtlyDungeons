package net.meander.subtlyd.mixin.server.commands;

import com.llamalad7.mixinextras.sugar.Local;
import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.commands.TimeCommand;
import net.minecraft.world.clock.ClockTimeMarker;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.clock.WorldClock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(TimeCommand.class)
public abstract class TimeCommandMixin {
    @ModifyVariable(method = "setTimeToTimeMarker", at = @At("HEAD"), argsOnly = true, name = "timeMarkerId")
    private static ResourceKey<ClockTimeMarker> resolveTimeMarker(
            ResourceKey<ClockTimeMarker> timeMarkerId,
            @Local(argsOnly = true, name = "source") CommandSourceStack source,
            @Local(argsOnly = true, name = "clock") Holder<WorldClock> clock
    ) {
        Identifier id = IdentifierSD.commandFallback(timeMarkerId.identifier(), candidate -> source
                .getServer()
                .clockManager()
                .commandTimeMarkersForClock(clock)
                .anyMatch(key -> key.identifier().equals(candidate))
        );

        return ResourceKey.create(ClockTimeMarkers.ROOT_ID, id);
    }
}