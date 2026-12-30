package net.meander.subtlyd.network.protocol;

import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.NonNull;

public record ToggleInvisibleArmorPacketPayload(boolean hideArmor) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ToggleInvisibleArmorPacketPayload> ID = new CustomPacketPayload.Type<>(IdentifierSD.identifier("toggle_invisible_armor"));
    public static final StreamCodec<FriendlyByteBuf, ToggleInvisibleArmorPacketPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ToggleInvisibleArmorPacketPayload::hideArmor,
            ToggleInvisibleArmorPacketPayload::new
    );

    @Override @NonNull
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}