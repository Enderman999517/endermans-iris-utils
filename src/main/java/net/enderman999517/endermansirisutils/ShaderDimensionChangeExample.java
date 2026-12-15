package net.enderman999517.endermansirisutils;//package net.enderman999517.exampleshadertest;

import net.enderman999517.endermansirisutils.IrisUtilsEntityData;
import net.enderman999517.endermansirisutils.networking.IrisUtilsSync;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.dimension.DimensionTypes;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;


public class ShaderDimensionChangeExample {

    public static void init() {
        final Map<UUID, Integer> syncShadersTicks = new HashMap<>();
        final int SYNC_SHADERS_TICK_LIMIT = 1;

        ServerTickEvents.END_SERVER_TICK.register(minecraftServer -> {

            Iterator<Map.Entry<UUID, Integer>> syncShaderStuffTicksIterator = syncShadersTicks.entrySet().iterator();
            while (syncShaderStuffTicksIterator.hasNext()) {
                Map.Entry<UUID, Integer> entry = syncShaderStuffTicksIterator.next();
                UUID uuid = entry.getKey();
                int ticks = entry.getValue();
                ServerPlayerEntity player = minecraftServer.getPlayerManager().getPlayer(uuid);

                //removes the player from the list after the SYNC_SHADERS_TICK_LIMIT ticks
                if (ticks > SYNC_SHADERS_TICK_LIMIT) {
                    syncShaderStuffTicksIterator.remove();

                // waits SYNC_SHADERS_TICK_LIMIT ticks, then directly sets previous shader to currentAppliedShader and syncs current applied shader to testShader
                } else if (ticks == SYNC_SHADERS_TICK_LIMIT) {
                    if (player instanceof IrisUtilsEntityData irisUtilsEntityData) {

                        //sets previous shader to currentAppliedShader
                        irisUtilsEntityData.setPreviousShader(irisUtilsEntityData.getCurrentAppliedShader());
                        // set currentAppliedShader to testShader
                        IrisUtilsSync.S2CSyncCurrentAppliedShaderFlag(player, EndermansIrisUtils.testShader, false);
                    }
                    syncShaderStuffTicksIterator.remove();
                } else {
                    entry.setValue(ticks + 1);
                }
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
                        syncShadersTicks.put(player.getUuid(), 0);

                    } else if (origin.getDimensionKey().equals(DimensionTypes.THE_NETHER)) {
                        // on from nether
                        // set currentAppliedShader to previous shader
                        IrisUtilsSync.S2CSyncCurrentAppliedShaderFlag(player, irisUtilsEntityData.getPreviousShader(), false);
                    }
                }
            }
        });

    }
}
