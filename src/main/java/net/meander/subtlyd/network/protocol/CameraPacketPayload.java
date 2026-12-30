package net.meander.subtlyd.network.protocol;

import io.netty.buffer.ByteBuf;
import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Ease;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.function.UnaryOperator;

public record CameraPacketPayload(boolean clear,
                                  Optional<Set> set,
                                  Optional<Fade> fade,
                                  Optional<Fov> fov,
                                  Optional<Integer> attach,
                                  Optional<LookAt> target,
                                  boolean removeTarget
) implements CustomPacketPayload {
    public static final int NO_ENTITY = -1;
    public static final Type<CameraPacketPayload> ID = new Type<>(IdentifierSD.identifier("camera"));
    public static final StreamCodec<ByteBuf, CameraPacketPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, CameraPacketPayload::clear,
            Set.STREAM_CODEC.apply(ByteBufCodecs::optional), CameraPacketPayload::set,
            Fade.STREAM_CODEC.apply(ByteBufCodecs::optional), CameraPacketPayload::fade,
            Fov.STREAM_CODEC.apply(ByteBufCodecs::optional), CameraPacketPayload::fov,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs::optional), CameraPacketPayload::attach,
            LookAt.STREAM_CODEC.apply(ByteBufCodecs::optional), CameraPacketPayload::target,
            ByteBufCodecs.BOOL, CameraPacketPayload::removeTarget,
            CameraPacketPayload::new
    );

    @Override
    public Type<CameraPacketPayload> type() {
        return ID;
    }

    private static <E extends Enum<E>> StreamCodec<ByteBuf, E> enumCodec(E[] values) {
        return ByteBufCodecs.idMapper(ByIdMap.continuous(Enum::ordinal, values, ByIdMap.OutOfBoundsStrategy.ZERO), Enum::ordinal);
    }

    public enum Preset {
        FIRST_PERSON, THIRD_PERSON, THIRD_PERSON_FRONT, FREE
    }

    public enum Easing implements StringRepresentable {
        LINEAR("linear", x -> x),
        IN_SINE("in_sine", Ease::inSine), OUT_SINE("out_sine", Ease::outSine), IN_OUT_SINE("in_out_sine", Ease::inOutSine),
        IN_QUAD("in_quad", Ease::inQuad), OUT_QUAD("out_quad", Ease::outQuad), IN_OUT_QUAD("in_out_quad", Ease::inOutQuad),
        IN_CUBIC("in_cubic", Ease::inCubic), OUT_CUBIC("out_cubic", Ease::outCubic), IN_OUT_CUBIC("in_out_cubic", Ease::inOutCubic),
        IN_QUART("in_quart", Ease::inQuart), OUT_QUART("out_quart", Ease::outQuart), IN_OUT_QUART("in_out_quart", Ease::inOutQuart),
        IN_QUINT("in_quint", Ease::inQuint), OUT_QUINT("out_quint", Ease::outQuint), IN_OUT_QUINT("in_out_quint", Ease::inOutQuint),
        IN_EXPO("in_expo", Ease::inExpo), OUT_EXPO("out_expo", Ease::outExpo), IN_OUT_EXPO("in_out_expo", Ease::inOutExpo),
        IN_CIRC("in_circ", Ease::inCirc), OUT_CIRC("out_circ", Ease::outCirc), IN_OUT_CIRC("in_out_circ", Ease::inOutCirc),
        IN_BACK("in_back", Ease::inBack), OUT_BACK("out_back", Ease::outBack), IN_OUT_BACK("in_out_back", Ease::inOutBack),
        IN_ELASTIC("in_elastic", Ease::inElastic), OUT_ELASTIC("out_elastic", Ease::outElastic), IN_OUT_ELASTIC("in_out_elastic", Ease::inOutElastic),
        IN_BOUNCE("in_bounce", Ease::inBounce), OUT_BOUNCE("out_bounce", Ease::outBounce), IN_OUT_BOUNCE("in_out_bounce", Ease::inOutBounce);

        public static final EnumCodec<Easing> CODEC = StringRepresentable.fromEnum(Easing::values);
        private final String name;
        private final UnaryOperator<Float> function;

        Easing(String name, UnaryOperator<Float> function) {
            this.name = name;
            this.function = function;
        }

        public float apply(float x) {
            return this.function.apply(x);
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public record Timing(float seconds, Easing type) {
        public static final Timing INSTANT = new Timing(0.0F, Easing.LINEAR);
        public static final StreamCodec<ByteBuf, Timing> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, Timing::seconds, enumCodec(Easing.values()), Timing::type, Timing::new
        );
    }

    public record Rotation(float yRot, float xRot) {
        public static final StreamCodec<ByteBuf, Rotation> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, Rotation::yRot, ByteBufCodecs.FLOAT, Rotation::xRot, Rotation::new
        );
    }

    public record LookAt(int entityId, Vec3 offset) {
        public static final StreamCodec<ByteBuf, LookAt> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, LookAt::entityId, Vec3.STREAM_CODEC, LookAt::offset, LookAt::new
        );
    }

    public record Set(Preset preset, Timing ease, Optional<Vec3> position, Optional<Rotation> rotation, Optional<LookAt> facing, boolean useDefault) {
        public static final StreamCodec<ByteBuf, Set> STREAM_CODEC = StreamCodec.composite(
                enumCodec(Preset.values()), Set::preset,
                Timing.STREAM_CODEC, Set::ease,
                Vec3.STREAM_CODEC.apply(ByteBufCodecs::optional), Set::position,
                Rotation.STREAM_CODEC.apply(ByteBufCodecs::optional), Set::rotation,
                LookAt.STREAM_CODEC.apply(ByteBufCodecs::optional), Set::facing,
                ByteBufCodecs.BOOL, Set::useDefault,
                Set::new
        );
    }

    public record Fade(float fadeIn, float hold, float fadeOut, int color) {
        public static final StreamCodec<ByteBuf, Fade> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, Fade::fadeIn, ByteBufCodecs.FLOAT, Fade::hold,
                ByteBufCodecs.FLOAT, Fade::fadeOut, ByteBufCodecs.INT, Fade::color, Fade::new
        );
    }

    public record Fov(Optional<Float> value, Timing ease) {
        public static final StreamCodec<ByteBuf, Fov> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT.apply(ByteBufCodecs::optional), Fov::value, Timing.STREAM_CODEC, Fov::ease, Fov::new
        );
    }
}