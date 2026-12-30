package net.meander.subtlyd.sounds;

import net.meander.subtlyd.SharedConstantsSD;
import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * @see net.minecraft.sounds.SoundEvents
 */
public class SoundEventsSD {
    public static final SoundEvent WIND = register("block.air.ambient");
    public static final SoundEvent BUSH_IDLE = register("block.bush.ambient");
    public static final SoundEvent STEW_SERVED = register("block.cauldron.serve");
    public static final SoundEvent STEW_STEWS = register("block.cauldron.stewing");
    public static final SoundEvent ICE_FREEZE = register("block.frosted_ice.freeze");
    public static final SoundEvent FLAME_ARROW_HIT = register("entity.arrow.hit_flame");
    public static final SoundEvent FLAME_ARROW_SHOOT = register("entity.arrow.shoot_flame");
    public static final SoundEvent AREA_EFFECT_CLOUD_GAS = register("entity.area_effect_cloud.gas");
    public static final SoundEvent ENDER_DRAGON_BREATH = register("entity.ender_dragon.breath");
    public static final SoundEvent EVOKER_FANGS_APPEAR = register("entity.evoker_fangs.appear");
    public static final SoundEvent WITHER_SKELETONS_SUMMONED = register("entity.wither_skeleton.summon");
    public static final SoundEvent GUARDIAN_BEAM = register("entity.guardian.beam");
    public static final SoundEvent GUARDIAN_SPIKES = register("entity.guardian.spikes");
    public static final SoundEvent ELDER_GUARDIAN_ATTACK = register("entity.elder_guardian.attack");
    public static final SoundEvent ELDER_GUARDIAN_BEAM = register("entity.elder_guardian.beam");
    public static final SoundEvent ELDER_GUARDIAN_SPIKES = register("entity.elder_guardian.spikes");
    public static final SoundEvent BLAST_FUNGUS_THROW = register("item.blast_fungus.throw");
    public static final SoundEvent BLADE_CLASH = register("random.blade.clash");
    public static final SoundEvent BLADE_WOOD_CLASH = register("random.blade_wood.clash");
    public static final SoundEvent STICK_LIGHT = register("item.stick.light");
    public static final SoundEvent TRIDENT_CHARGING = register("item.trident.charging");
    public static final SoundEvent TRIDENT_CHARGED = register("item.trident.charged");
    public static final SoundEvent GRASS_AMBIENT = register("block.short_grass.ambient");
    public static final SoundEvent SUNKEN_AMBIENT = register("entity.sunken.ambient");
    public static final SoundEvent SUNKEN_DEATH = register("entity.sunken.death");
    public static final SoundEvent SUNKEN_HURT = register("entity.sunken.hurt");
    public static final SoundEvent SUNKEN_STEP = register("entity.sunken.step");
    public static final SoundEvent SUNKEN_SWIM = register("entity.sunken.swim");
    public static final SoundEvent SKELETON_CONVERTED_TO_SUNKEN = register("entity.skeleton.converted_to_sunken");
    public static final Holder<SoundEvent> HEAVY_SHIELD_BLOCK = registerForHolder("item.heavy_shield.block");
    public static final Holder<SoundEvent> BLAST_FUNGUS_EXPLODE = registerForHolder("entity.blast_fungus.explode");
    public static final Holder<SoundEvent> LEAVES_AMBIENT = registerForHolder("block.oak_leaves.ambient");

    public static void registration() {
        SharedConstantsSD.LOGGER.debug("Registering sound events...");}

    private static SoundEvent register(String string) {
        return SoundEvents.register(IdentifierSD.identifier(string));
    }

    private static Holder<SoundEvent> registerForHolder(final String id) {
        return SoundEvents.registerForHolder(IdentifierSD.identifier(id));
    }
}
