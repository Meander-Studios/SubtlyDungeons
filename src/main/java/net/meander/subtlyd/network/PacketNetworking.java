package net.meander.subtlyd.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.meander.subtlyd.SharedConstantsSD;
import net.meander.subtlyd.client.camera.CameraDirector;
import net.meander.subtlyd.client.camera.shake.CameraShake;
import net.meander.subtlyd.network.protocol.CameraPacketPayload;
import net.meander.subtlyd.network.protocol.CameraShakePacketPayload;
import net.meander.subtlyd.network.protocol.ToggleInvisibleArmorPacketPayload;
import net.meander.subtlyd.world.level.GameRulesSD;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketNetworking {
    public static void registerPayloadTypes() {
        SharedConstantsSD.LOGGER.debug("Registering payload types...");
        PayloadTypeRegistry.clientboundPlay().register(CameraShakePacketPayload.ID, CameraShakePacketPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CameraPacketPayload.ID, CameraPacketPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ToggleInvisibleArmorPacketPayload.ID, ToggleInvisibleArmorPacketPayload.CODEC);
    }

    public static void registerClientPayloadHandlers() {
        SharedConstantsSD.LOGGER.debug("Registering payload handlers...");
        ClientPlayNetworking.registerGlobalReceiver(CameraShakePacketPayload.ID, (payload, _) -> {
            if (payload.durationTicks() <= 0) {
                CameraShake.stop();
            } else {
                CameraShake.setShake(payload.durationTicks(), payload.intensity());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(CameraPacketPayload.ID, (payload, _) -> CameraDirector.handle(payload));
    }

    public static void registerServerPayloadHandlers() {
        ServerPlayNetworking.registerGlobalReceiver(ToggleInvisibleArmorPacketPayload.ID, (payload, context) -> {
            ServerPlayer player = context.player();

            if (player.level().getGameRules().get(GameRulesSD.INVISIBLE_ARMOR)) {
                player.setArmorHidden(payload.hideArmor());
            }
        });
    }

    private static void sendPackets(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendCameraShakePackets(ServerPlayer player, int durationTicks, float intensity) {
        sendPackets(player, new CameraShakePacketPayload(durationTicks, intensity));
    }

    public static void sendCameraPackets(ServerPlayer player, CameraPacketPayload payload) {
        sendPackets(player, payload);
    }

    public static void sendInvisibleArmorPackets(boolean hideArmor) {
        ClientPlayNetworking.send(new ToggleInvisibleArmorPacketPayload(hideArmor));
    }
}