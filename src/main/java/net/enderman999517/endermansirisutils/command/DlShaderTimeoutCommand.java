package net.enderman999517.endermansirisutils.command;

import net.enderman999517.endermansirisutils.EndermansIrisUtilsClient;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.text.Text;

public class DlShaderTimeoutCommand {
    public static int execute(FabricClientCommandSource source, int time) {
        EndermansIrisUtilsClient.setTIMEOUT(time);
        source.sendFeedback(Text.translatable("commands.endermansirisutils.dlshadertimeout.set", EndermansIrisUtilsClient.getTIMEOUT(), (((float) EndermansIrisUtilsClient.getTIMEOUT()) / 1000)));
        return 0;
    }

    public static int queryTimeout(FabricClientCommandSource source) {
        source.sendFeedback(Text.translatable("commands.endermansirisutils.dlshadertimeout.set", EndermansIrisUtilsClient.getTIMEOUT(), (((float) EndermansIrisUtilsClient.getTIMEOUT()) / 1000)));
        return 0;
    }
}
