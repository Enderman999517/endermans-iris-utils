package net.enderman999517.endermansirisutils;

import net.enderman999517.endermansirisutils.command.ModCommands;
import net.enderman999517.endermansirisutils.networking.ModNetworking;
import net.enderman999517.endermansirisutils.networking.ModSync;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EndermansIrisUtils implements ModInitializer {
	public static final String MOD_ID = "endermans-iris-utils";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModCommands.registerCommands();
		ModSync.init();
	}
}
