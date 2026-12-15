package net.enderman999517.endermansirisutils.networking;

import net.enderman999517.endermansirisutils.EndermansIrisUtils;
import net.enderman999517.endermansirisutils.IrisUtilsEntityData;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

import java.util.UUID;

public class ModNetworking {
    public static final Identifier S2C_CURRENT_APPLIED_SHADER_SYNC = new Identifier(EndermansIrisUtils.MOD_ID, "s2c_current_applied_shader_sync");
    public static final Identifier S2C_PREVIOUS_SHADER_SYNC = new Identifier(EndermansIrisUtils.MOD_ID, "s2c_previous_shader_sync");
    public static final Identifier C2S_CURRENT_APPLIED_SHADER_SYNC = new Identifier(EndermansIrisUtils.MOD_ID, "c2s_current_applied_shader_sync");
    public static final Identifier C2S_PREVIOUS_SHADER_SYNC = new Identifier(EndermansIrisUtils.MOD_ID, "c2s_previous_shader_sync");

    public static void register() {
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
                    irisUtilsEntityData.setCurrentAppliedShader(previousShader);
                }
            });
        });
    }
}
