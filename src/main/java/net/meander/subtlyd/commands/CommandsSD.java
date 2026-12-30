package net.meander.subtlyd.commands;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.meander.subtlyd.SharedConstantsSD;
import net.minecraft.commands.Commands;

/**
 * @see Commands
 */
public class CommandsSD {
    public static void registration() {
        SharedConstantsSD.LOGGER.debug("Registering commands...");
        CommandRegistrationCallback.EVENT.register(((dispatcher, _, _) -> {
            CameraShakeCommand.register(dispatcher);
            CameraCommand.register(dispatcher);
        }));
    }

    public static void load() {
        SharedConstantsSD.LOGGER.debug("Loading client command data...");
        CommandMacroManager.load();
    }
}
