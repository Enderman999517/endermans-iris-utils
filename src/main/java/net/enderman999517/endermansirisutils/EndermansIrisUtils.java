package net.enderman999517.endermansirisutils;

import net.enderman999517.endermansirisutils.command.ModServerCommands;
import net.enderman999517.endermansirisutils.networking.ModNetworking;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EndermansIrisUtils implements ModInitializer {
	public static final String MOD_ID = "endermans-iris-utils";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static String fallbackShader = "If this renders, something has gone wrong"; //default shader for shader operations
	public static String testShader = "Lumeon_1.20.1.zip";

	@Override
	public void onInitialize() {
		ModServerCommands.register();
		ShaderDimensionChangeExample.init();
		ModNetworking.registerServer();
	}
}
