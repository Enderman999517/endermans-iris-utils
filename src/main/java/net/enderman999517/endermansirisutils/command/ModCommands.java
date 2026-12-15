package net.enderman999517.endermansirisutils.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.enderman999517.endermansirisutils.EndermansIrisUtils;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.text.Text;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

public class ModCommands {
    public static void registerCommands() {
        EndermansIrisUtils.LOGGER.info("Registering commands for " + EndermansIrisUtils.MOD_ID);

        CommandRegistrationCallback.EVENT.register(SetShaderCommand::register);


        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("dlshader")
                        .then(ClientCommandManager.argument("url", StringArgumentType.greedyString())
                                .executes(context ->
                                        {
                                            try {
                                                return DownloadShaderCommand.downloadShader(context.getSource(), StringArgumentType.getString(context, "url"));
                                            } catch (IOException | InterruptedException | TimeoutException e) {
                                                context.getSource().sendError(Text.translatable("commands.endermansirisutils.dlshader.error"));
                                            }
                                            return 0;
                                        }
                                )
                        )
                )
        );

        ClientCommandRegistrationCallback.EVENT.register((commandDispatcher, commandRegistryAccess) ->
                commandDispatcher.register(ClientCommandManager.literal("dlshadertimeout")
                                .executes(context -> DlShaderTimeoutCommand.queryTimeout(context.getSource()))
                        .then(ClientCommandManager.argument("time (ms)", IntegerArgumentType.integer())
                                .executes(context ->
                                        DlShaderTimeoutCommand.execute(context.getSource(), IntegerArgumentType.getInteger(context, "time (ms)"))
                                )
                        )
                )
        );
    }
}
