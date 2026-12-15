package net.enderman999517.endermansirisutils;

import net.enderman999517.endermansirisutils.networking.IrisUtilsSync;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.dimension.DimensionTypes;

import java.util.*;


public class ShaderDimensionChangeExample {

    public static void init() {
        final Map<UUID, Integer> syncShadersTicksToDimension = new HashMap<>();
        final Map<UUID, Integer> syncShadersTicksFromDimension = new HashMap<>();
        final int SYNC_SHADERS_TICK_LIMIT = 10;

        ServerTickEvents.END_SERVER_TICK.register(minecraftServer -> {
            Iterator<Map.Entry<UUID, Integer>> syncShaderStuffTicksIterator = syncShadersTicksToDimension.entrySet().iterator();
            while (syncShaderStuffTicksIterator.hasNext()) {
                Map.Entry<UUID, Integer> entry = syncShaderStuffTicksIterator.next();
                UUID uuid = entry.getKey();
                int ticks = entry.getValue();
                ServerPlayerEntity player = minecraftServer.getPlayerManager().getPlayer(uuid);

                if (player instanceof IrisUtilsEntityData irisUtilsEntityData && irisUtilsEntityData.getShouldUpdateShader()) {
                    EndermansIrisUtils.LOGGER.error("hi1to");
                    IrisUtilsSync.S2CSyncShouldUpdateShaderFlag(player, false);
                    entry.setValue(1);
                }

                if (ticks >= 1 && ticks < SYNC_SHADERS_TICK_LIMIT) {
                    entry.setValue(ticks + 1);
                } else if (ticks == SYNC_SHADERS_TICK_LIMIT && player instanceof IrisUtilsEntityData irisUtilsEntityData) {
                    EndermansIrisUtils.LOGGER.error("shouldUpdateShaderto: {}", irisUtilsEntityData.getShouldUpdateShader());
                    //sets previous shader to currentAppliedShader
                    irisUtilsEntityData.setPreviousShader(irisUtilsEntityData.getCurrentAppliedShader());
                    // set currentAppliedShader to testShader
                    IrisUtilsSync.S2CSyncCurrentAppliedShaderFlag(player, EndermansIrisUtils.testShader, false);
                    syncShaderStuffTicksIterator.remove();
                } else if (ticks > SYNC_SHADERS_TICK_LIMIT) syncShaderStuffTicksIterator.remove();
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(minecraftServer -> {
            Iterator<Map.Entry<UUID, Integer>> syncShaderStuffTicksIterator = syncShadersTicksFromDimension.entrySet().iterator();
            while (syncShaderStuffTicksIterator.hasNext()) {
                Map.Entry<UUID, Integer> entry = syncShaderStuffTicksIterator.next();
                UUID uuid = entry.getKey();
                int ticks = entry.getValue();
                ServerPlayerEntity player = minecraftServer.getPlayerManager().getPlayer(uuid);

                if (player instanceof IrisUtilsEntityData irisUtilsEntityData && irisUtilsEntityData.getShouldUpdateShader()) {
                    EndermansIrisUtils.LOGGER.error("hi1from");
                    IrisUtilsSync.S2CSyncShouldUpdateShaderFlag(player, false);
                    entry.setValue(1);
                }

                if (ticks >= 1 && ticks < SYNC_SHADERS_TICK_LIMIT) {
                    entry.setValue(ticks + 1);
                } else if (ticks == SYNC_SHADERS_TICK_LIMIT && player instanceof IrisUtilsEntityData irisUtilsEntityData) {
                    // set currentAppliedShader to previous shader
                    IrisUtilsSync.S2CSyncCurrentAppliedShaderFlag(player, irisUtilsEntityData.getPreviousShader(), false);
                    syncShaderStuffTicksIterator.remove();
                } else if (ticks > SYNC_SHADERS_TICK_LIMIT) syncShaderStuffTicksIterator.remove();
            }
        });


        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            if (player != null) {
                if (player instanceof IrisUtilsEntityData irisUtilsEntityData) {

                    // on to nether
                    if (destination.getDimensionKey().equals(DimensionTypes.THE_NETHER)) {
                        // updates server info with client info after a tick
                        IrisUtilsSync.S2CSyncCurrentAppliedShaderFlag(player, EndermansIrisUtils.fallbackShader, true);
                        // puts player into a waitlist for test shader to be applied
                        EndermansIrisUtils.LOGGER.error("hi2");
                        syncShadersTicksToDimension.put(player.getUuid(), 0);

                    } else if (origin.getDimensionKey().equals(DimensionTypes.THE_NETHER)) {
                        // on from nether
                        syncShadersTicksFromDimension.put(player.getUuid(), 0);
                    }
                }
            }
        });

    }
}
