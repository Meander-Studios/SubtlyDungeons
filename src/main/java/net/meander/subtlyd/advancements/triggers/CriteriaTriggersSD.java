package net.meander.subtlyd.advancements.triggers;

import net.meander.subtlyd.util.UtilSD;
import net.minecraft.advancements.triggers.CriteriaTriggers;

/**
 * @see net.minecraft.advancements.triggers.CriteriaTriggers
 */
public class CriteriaTriggersSD {
    public static final SleptInTentTrigger SLEPT_IN_TENT = CriteriaTriggers.register("slept_in_tent", new SleptInTentTrigger());
    public static final StealthAttackTrigger STEALTH_ATTACK = CriteriaTriggers.register("stealth_attack", new StealthAttackTrigger());
    public static final ConstructConduitTrigger CONSTRUCT_CONDUIT = CriteriaTriggers.register("construct_conduit", new ConstructConduitTrigger());

    public static void registration() {
        UtilSD.LOGGER.debug("Registering criteria triggers...");
    }
}
