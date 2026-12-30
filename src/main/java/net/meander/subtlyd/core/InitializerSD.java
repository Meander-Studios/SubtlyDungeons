package net.meander.subtlyd.core;

import net.fabricmc.api.ModInitializer;
import net.meander.subtlyd.SharedConstantsSD;
import net.meander.subtlyd.advancements.triggers.CriteriaTriggersSD;
import net.meander.subtlyd.client.EarlyReader;
import net.meander.subtlyd.commands.CommandsSD;
import net.meander.subtlyd.core.component.DataComponentsSD;
import net.meander.subtlyd.core.particles.ParticleTypesSD;
import net.meander.subtlyd.data.BlockFamiliesSD;
import net.meander.subtlyd.data.worldgen.WorldGeneratorSD;
import net.meander.subtlyd.network.PacketNetworking;
import net.meander.subtlyd.network.syncher.EntityDataAccessors;
import net.meander.subtlyd.stats.StatsSD;
import net.meander.subtlyd.world.effect.MobEffectsSD;
import net.meander.subtlyd.world.item.ItemsSD;
import net.meander.subtlyd.world.item.enchantment.EnchantmentEffectComponentsSD;
import net.meander.subtlyd.world.level.GameRulesSD;
import net.meander.subtlyd.world.level.LevelSD;
import net.meander.subtlyd.world.level.block.BlocksSD;
import net.meander.subtlyd.world.level.block.entity.BlockEntityTypesSD;

@SuppressWarnings("unused")
public class InitializerSD implements ModInitializer {
    private void server() {
        PacketNetworking.registerPayloadTypes();
        PacketNetworking.registerServerPayloadHandlers();
        ParticleTypesSD.registerServer();
        EntityDataAccessors.definitions();
    }

    private void gameplay() {
        EnchantmentEffectComponentsSD.init();
        CriteriaTriggersSD.registration();
        StatsSD.registration();
        CommandsSD.registration();
        GameRulesSD.registration();
        LevelSD.registerEvents();
    }

    private void level() {
        WorldGeneratorSD.BiomeModifier.run();
        DataComponentsSD.registration();
        MobEffectsSD.init();
        BlocksSD.registration();
        BlockEntityTypesSD.registration();
        ItemsSD.registration();
        BlockFamiliesSD.init();
    }

    @Override
    public void onInitialize() {
        SharedConstantsSD.LOGGER.info("Initializing Subtly Dungeons");

        if (!EarlyReader.serverSafeMode()) {
            server();
            gameplay();
            level();
        } else {
            SharedConstantsSD.LOGGER.info("Enabled Server-Safe mode");
        }
    }
}