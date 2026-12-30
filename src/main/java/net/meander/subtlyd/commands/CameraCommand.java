package net.meander.subtlyd.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.meander.subtlyd.network.PacketNetworking;
import net.meander.subtlyd.network.protocol.CameraPacketPayload;
import net.meander.subtlyd.network.protocol.CameraPacketPayload.*;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.Optional;

public class CameraCommand {
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_EASING = new DynamicCommandExceptionType(name -> Component.translatableEscape("commands.subtlyd.camera.unknown_easing", name));
    private static final float MAX_FADE_SECONDS = 10.0F;
    private static final float MIN_FOV = 30.0F;
    private static final float MAX_FOV = 110.0F;
    private static final Fade DEFAULT_FADE = new Fade(1.0F, 0.5F, 1.0F, 0);

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        RequiredArgumentBuilder<CommandSourceStack, EntitySelector> targets = Commands.argument("players", EntityArgument.players());

        targets.then(Commands.literal("clear").executes(context ->
                send(context, true, null, null, null, null, null, false))
        );
        targets.then(Commands.literal("remove_target").executes(context ->
                send(context, false, null, null, null, null, null, true))
        );
        targets.then(Commands.literal("detach_from_entity")
                .executes(context -> send(context, false, null, null, null, CameraPacketPayload.NO_ENTITY, null, false))
        );
        targets.then(Commands.literal("attach_to_entity").then(Commands.argument("entity", EntityArgument.entity())
                        .executes(context ->
                                send(context, false, null, null, null, EntityArgument.getEntity(context, "entity").getId(), null, false))
                )
        );
        targets.then(Commands.literal("target_entity").then(Commands.argument("entity", EntityArgument.entity())
                        .executes(context -> target(context, Vec3.ZERO))
                        .then(Commands.literal("target_center_offset").then(Commands.argument("offset", Vec3Argument.vec3(false))
                                .executes(c -> target(c, Vec3Argument.getVec3(c, "offset")))))
                )
        );

        LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set");

        for (Preset preset : Preset.values()) {
            if (preset != Preset.FREE) {
                set.then(Commands.literal(preset.name().toLowerCase(Locale.ROOT)).executes(context ->
                        set(context, preset, Timing.INSTANT, null, null, null, false))
                );
            }
        }

        LiteralArgumentBuilder<CommandSourceStack> free = Commands.literal("free").executes(context ->
                set(context, Preset.FREE, Timing.INSTANT, null, null, null, false)
        );
        addPoseNodes(free, _ -> Timing.INSTANT);
        ArgumentBuilder<CommandSourceStack, ?> easeType = easingArgument().executes(context ->
                set(context, Preset.FREE, timing(context), null, null, null, false)
        );
        addPoseNodes(easeType, CameraCommand::timing);
        free.then(
                Commands.literal("ease").then(
                        Commands.argument("time", FloatArgument.floatArg(0.0F)).then(easeType)
                )
        );
        targets.then(set.then(free));

        LiteralArgumentBuilder<CommandSourceStack> color = Commands.literal("color").then(colorArguments(false));
        LiteralArgumentBuilder<CommandSourceStack> time = Commands.literal("time")
                .then(Commands.argument("fadeIn", FloatArgument.floatArg(0.0F, MAX_FADE_SECONDS))
                        .then(Commands.argument("hold", FloatArgument.floatArg(0.0F, MAX_FADE_SECONDS))
                                .then(Commands.argument("fadeOut", FloatArgument.floatArg(0.0F, MAX_FADE_SECONDS))
                                        .executes(context -> fade(context, true, false))
                                        .then(Commands.literal("color").then(colorArguments(true)))
                                )
                        )
                );
        targets.then(Commands.literal("fade").executes(c -> fade(c, false, false)).then(color).then(time));

        RequiredArgumentBuilder<CommandSourceStack, Float> fovValue = Commands.argument("fov", FloatArgument.floatArg(MIN_FOV, MAX_FOV));
        addFovNodes(fovValue, true);
        LiteralArgumentBuilder<CommandSourceStack> fovClear = Commands.literal("fov_clear");
        addFovNodes(fovClear, false);
        targets.then(Commands.literal("fov_set").then(fovValue)).then(fovClear);

        dispatcher.register(Commands.literal("camera")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(targets));
    }

    private interface TimingGetter {
        Timing get(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }

    private static void addPoseNodes(ArgumentBuilder<CommandSourceStack, ?> node, TimingGetter timing) {
        node.then(Commands.literal("default").executes(context ->
                set(context, Preset.FREE, timing.get(context), null, null, null, true))
        );
        node.then(Commands.literal("rot").then(
                        Commands.argument("rot", RotationArgument.rotation())
                                .executes(context ->
                                        set(context, Preset.FREE, timing.get(context), null, rotation(context), null, false)
                                )
                )
        );
        addFacingNodes(node, timing, false);

        RequiredArgumentBuilder<CommandSourceStack, Coordinates> position = Commands.argument("pos", Vec3Argument.vec3())
                .executes(context ->
                        set(context, Preset.FREE, timing.get(context), position(context), null, null, false)
                );
        position.then(Commands.literal("rot")
                .then(Commands.argument("rot", RotationArgument.rotation())
                        .executes(context -> set(context, Preset.FREE, timing.get(context), position(context), rotation(context), null, false))
                )
        );
        addFacingNodes(position, timing, true);
        node.then(Commands.literal("pos").then(position));
    }

    private static void addFacingNodes(ArgumentBuilder<CommandSourceStack, ?> node, TimingGetter timing, boolean hasPosition) {
        node.then(Commands.literal("facing")
                .then(Commands.argument("lookAtPosition", Vec3Argument.vec3())
                        .executes(context -> set(context, Preset.FREE, timing.get(context), hasPosition ? position(context) : null, null,
                                new LookAt(CameraPacketPayload.NO_ENTITY, Vec3Argument.getVec3(context, "lookAtPosition")), false)
                        )
                )
                .then(Commands.argument("lookAtEntity", EntityArgument.entity())
                        .executes(context -> set(context, Preset.FREE, timing.get(context), hasPosition ? position(context) : null, null,
                                new LookAt(EntityArgument.getEntity(context, "lookAtEntity").getId(), Vec3.ZERO), false)
                        )
                )
        );
    }

    private static ArgumentBuilder<CommandSourceStack, ?> easingArgument() {
        return Commands.argument("easeType", StringArgument.word()).suggests(
                SuggestionProviders.serverOnly((_, _, builder) ->
                        SuggestionContext.suggest(Arrays.stream(Easing.values()).map(Easing::getSerializedName), builder)
                )
        );
    }

    private static ArgumentBuilder<CommandSourceStack, ?> colorArguments(boolean hasTime) {
        return Commands.argument("red", IntegerArgument.integer(0, 255))
                .then(Commands.argument("green", IntegerArgument.integer(0, 255))
                        .then(Commands.argument("blue", IntegerArgument.integer(0, 255))
                                .executes(c -> fade(c, hasTime, true))
                        )
                );
    }

    private static void addFovNodes(ArgumentBuilder<CommandSourceStack, ?> node, boolean hasValue) {
        node.executes(context -> fov(context, hasValue, Timing.INSTANT));
        node.then(Commands.argument("time", FloatArgument.floatArg(0.0F))
                .executes(context -> fov(context, hasValue, new Timing(FloatArgument.getFloat(context, "time"), Easing.LINEAR)))
                .then(easingArgument().executes(context -> fov(context, hasValue, timing(context))))
        );
    }

    private static Timing timing(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String easeType = StringArgument.getString(context, "easeType");
        Easing easing = Easing.CODEC.byName(easeType);

        if (easing == null) {
            throw ERROR_UNKNOWN_EASING.create(easeType);
        }

        return new Timing(FloatArgument.getFloat(context, "time"), easing);
    }

    private static Vec3 position(CommandContext<CommandSourceStack> context) {
        return Vec3Argument.getVec3(context, "pos");
    }

    private static Rotation rotation(CommandContext<CommandSourceStack> context) {
        Vec2 rotation = RotationArgument.getRotation(context, "rot").getRotation(context.getSource());

        return new Rotation(rotation.y, rotation.x);
    }

    private static int set(CommandContext<CommandSourceStack> context, Preset preset, Timing timing, Vec3 position, Rotation rotation, LookAt facing, boolean useDefault) throws CommandSyntaxException {
        Set set = new Set(preset, timing, Optional.ofNullable(position), Optional.ofNullable(rotation), Optional.ofNullable(facing), useDefault);

        return send(context, false, set, null, null, null, null, false);
    }

    private static int target(CommandContext<CommandSourceStack> context, Vec3 offset) throws CommandSyntaxException {
        LookAt target = new LookAt(EntityArgument.getEntity(context, "entity").getId(), offset);

        return send(context, false, null, null, null, null, target, false);
    }

    private static int fade(CommandContext<CommandSourceStack> context, boolean hasTime, boolean hasColor) throws CommandSyntaxException {
        int color = hasColor
                ? ARGB.color(IntegerArgument.getInteger(context, "red"), IntegerArgument.getInteger(context, "green"), IntegerArgument.getInteger(context, "blue"))
                : DEFAULT_FADE.color();
        Fade fade = hasTime
                ? new Fade(FloatArgument.getFloat(context, "fadeIn"), FloatArgument.getFloat(context, "hold"), FloatArgument.getFloat(context, "fadeOut"), color)
                : new Fade(DEFAULT_FADE.fadeIn(), DEFAULT_FADE.hold(), DEFAULT_FADE.fadeOut(), color);

        return send(context, false, null, fade, null, null, null, false);
    }

    private static int fov(CommandContext<CommandSourceStack> context, boolean hasValue, Timing timing) throws CommandSyntaxException {
        Optional<Float> value = hasValue ? Optional.of(FloatArgument.getFloat(context, "fov")) : Optional.empty();

        return send(context, false, null, null, new Fov(value, timing), null, null, false);
    }

    private static int send(CommandContext<CommandSourceStack> context, boolean clear, Set set, Fade fade, Fov fov, Integer attach, LookAt target, boolean removeTarget) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "players");
        CameraPacketPayload payload = new CameraPacketPayload(
                clear,
                Optional.ofNullable(set),
                Optional.ofNullable(fade),
                Optional.ofNullable(fov),
                Optional.ofNullable(attach),
                Optional.ofNullable(target), removeTarget
        );

        for (ServerPlayer player : players) {
            PacketNetworking.sendCameraPackets(player, payload);
        }

        context.getSource().sendSuccess(() -> Component.translatable("commands.subtlyd.camera.success", players.size()), true);

        return players.size();
    }
}