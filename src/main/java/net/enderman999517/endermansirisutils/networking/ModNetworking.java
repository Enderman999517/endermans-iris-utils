package net.enderman999517.endermansirisutils.networking;

import net.enderman999517.endermansirisutils.EndermansIrisUtils;
import net.enderman999517.endermansirisutils.IrisUtilsEntityData;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class ModNetworking {
    public static final Identifier S2C_CURRENT_APPLIED_SHADER_SYNC = new Identifier(EndermansIrisUtils.MOD_ID, "s2c_current_applied_shader_sync");
    public static final Identifier S2C_PREVIOUS_SHADER_SYNC = new Identifier(EndermansIrisUtils.MOD_ID, "s2c_previous_shader_sync");
    public static final Identifier S2C_SHOULD_UPDATE_SHADER_SYNC = new Identifier(EndermansIrisUtils.MOD_ID, "s2c_should_update_shader_sync");

    public static final Identifier C2S_CURRENT_APPLIED_SHADER_SYNC = new Identifier(EndermansIrisUtils.MOD_ID, "c2s_current_applied_shader_sync");
    public static final Identifier C2S_PREVIOUS_SHADER_SYNC = new Identifier(EndermansIrisUtils.MOD_ID, "c2s_previous_shader_sync");
    public static final Identifier C2S_SHOULD_UPDATE_SHADER_SYNC = new Identifier(EndermansIrisUtils.MOD_ID, "c2s_should_update_shader_sync");


    public static void registerClient() {
        final Map<UUID, Integer> syncShadersTicks = new HashMap<>();
        final int SYNC_SHADERS_TICK_LIMIT_CLIENT = 1;

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Iterator<Map.Entry<UUID, Integer>> syncShaderStuffTicksIterator = syncShadersTicks.entrySet().iterator();

            while (syncShaderStuffTicksIterator.hasNext()) {
                Map.Entry<UUID, Integer> entry = syncShaderStuffTicksIterator.next();
                int ticks = entry.getValue();
                ClientPlayerEntity player = client.player;

                //removes the player from the list after the SYNC_SHADERS_TICK_LIMIT_CLIENT ticks
                if (ticks > SYNC_SHADERS_TICK_LIMIT_CLIENT) {
                    syncShaderStuffTicksIterator.remove();

                    // waits SYNC_SHADERS_TICK_LIMIT_CLIENT ticks, then directly sets previous shader to currentAppliedShader and syncs current applied shader to testShader
                } else if (ticks == SYNC_SHADERS_TICK_LIMIT_CLIENT) {
                    syncShaderStuffTicksIterator.remove();
                //} else if (ticks == SYNC_SHADERS_TICK_LIMIT_CLIENT - 1) {
                //    if (player instanceof IrisUtilsEntityData irisUtilsEntityData) {
                //
                //    }
                //    entry.setValue(ticks + 1);
                } else {
                    entry.setValue(ticks + 1);
                }
            }
        });


        ClientPlayNetworking.registerGlobalReceiver(S2C_CURRENT_APPLIED_SHADER_SYNC, (client, handler, buf, responseSender) ->  {
            int entityId = buf.readVarInt();
            boolean onlyUpdate = buf.readBoolean();
            String currentAppliedShader = buf.readString();

            client.execute(() -> {
                Entity entity = client.world.getEntityById(entityId);
                if (entity == null) {
                    return;
                }

                if (onlyUpdate) {
                    if (entity instanceof IrisUtilsEntityData irisUtilsEntityData) {
                        irisUtilsEntityData.setCurrentAppliedShader(Iris.getCurrentPackName());
                    }
                } else {


                    Iris.getIrisConfig().setShaderPackName(currentAppliedShader);

                    if (currentAppliedShader != null) {
                        IrisApi.getInstance().getConfig().setShadersEnabledAndApply(true);
                        if (entity instanceof IrisUtilsEntityData irisUtilsEntityData) {
                            irisUtilsEntityData.setShouldUpdateShader(true);
                        }
                        //IrisUtilsSync.C2SSyncShouldUpdateShaderFlag(entity, true);
                    }

                    if (entity instanceof IrisUtilsEntityData irisUtilsEntityData) {
                        irisUtilsEntityData.setCurrentAppliedShader(currentAppliedShader);
                    }

                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(S2C_PREVIOUS_SHADER_SYNC, (client, handler, buf, responseSender) ->  {
            int entityId = buf.readVarInt();
            boolean onlyUpdate = buf.readBoolean();
            String previousShader = buf.readString();

            client.execute(() -> {
                Entity entity = client.world.getEntityById(entityId);
                if (entity == null) {
                    return;
                }

                if (onlyUpdate) {
                    if (entity instanceof IrisUtilsEntityData irisUtilsEntityData) {
                        irisUtilsEntityData.setPreviousShader(irisUtilsEntityData.getCurrentAppliedShader());
                    }
                } else {
                    if (entity instanceof IrisUtilsEntityData irisUtilsEntityData) {
                        irisUtilsEntityData.setPreviousShader(previousShader);
                    }
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(S2C_SHOULD_UPDATE_SHADER_SYNC, (client, handler, buf, responseSender) -> {
            int entityId = buf.readVarInt();
            boolean shouldUpdateShader = buf.readBoolean();

            client.execute(() -> {
                Entity entity = client.world.getEntityById(entityId);
                if (entity == null) {
                    return;
                }

                if (entity instanceof IrisUtilsEntityData irisUtilsEntityData) {
                    EndermansIrisUtils.LOGGER.error("heyyyy");
                    irisUtilsEntityData.setShouldUpdateShader(shouldUpdateShader);
                }
            });
        });
    }

    public static void registerServer() {
        AtomicInteger tickCount = new AtomicInteger();
        final int MAX_TICKS = 200;

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            server.getPlayerManager().getPlayerList().forEach(serverPlayerEntity -> {
                if (serverPlayerEntity instanceof IrisUtilsEntityData irisUtilsEntityData) {
                    if (irisUtilsEntityData.getShouldUpdateShader()) {
                        if (tickCount.get() < MAX_TICKS) {
                            tickCount.getAndIncrement();
                        } else if (tickCount.get() == MAX_TICKS) {
                            IrisUtilsSync.S2CSyncShouldUpdateShaderFlag(serverPlayerEntity, false);
                        }
                    }
                }
            });
        });


        ServerPlayNetworking.registerGlobalReceiver(C2S_CURRENT_APPLIED_SHADER_SYNC, (server, player, handler, buf, responseSender) ->  {
            UUID entityId = buf.readUuid();
            String currentAppliedShader = buf.readString();

            server.execute(() -> {
                Entity entity = server.getPlayerManager().getPlayer(entityId);
                if (entity == null) {
                    return;
                }

                if (entity instanceof IrisUtilsEntityData irisUtilsEntityData) {
                    irisUtilsEntityData.setCurrentAppliedShader(currentAppliedShader);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(C2S_PREVIOUS_SHADER_SYNC, (server, player, handler, buf, responseSender) -> {
            UUID entityId = buf.readUuid();
            String previousShader = buf.readString();

            server.execute(() -> {
                Entity entity = server.getPlayerManager().getPlayer(entityId);
                if (entity == null) {
                    return;
                }

                if (entity instanceof IrisUtilsEntityData irisUtilsEntityData) {
                    irisUtilsEntityData.setPreviousShader(previousShader);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(C2S_SHOULD_UPDATE_SHADER_SYNC, (server, player, handler, buf, responseSender) -> {
            UUID entityId = buf.readUuid();
            boolean shouldUpdateShader = buf.readBoolean();

            server.execute(() -> {
                Entity entity = server.getPlayerManager().getPlayer(entityId);
                if (entity == null) {
                    return;
                }

                if (entity instanceof IrisUtilsEntityData irisUtilsEntityData) {
                    EndermansIrisUtils.LOGGER.error("shouldUpdateShader: {}", shouldUpdateShader);
                    irisUtilsEntityData.setShouldUpdateShader(shouldUpdateShader);
                }
            });
        });
    }
}
