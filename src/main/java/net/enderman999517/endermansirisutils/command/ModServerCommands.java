package net.enderman999517.endermansirisutils.command;

import net.enderman999517.endermansirisutils.EndermansIrisUtils;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class ModServerCommands {
    public static void register() {
        EndermansIrisUtils.LOGGER.info("Registering server commands for " + EndermansIrisUtils.MOD_ID);

        CommandRegistrationCallback.EVENT.register(SetShaderCommand::register);
    }
}
