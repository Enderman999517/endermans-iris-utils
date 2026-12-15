package net.enderman999517.endermansirisutils.networking;

import net.enderman999517.endermansirisutils.EndermansIrisUtilsClient;
import net.enderman999517.endermansirisutils.IrisUtilsEntityData;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

import java.util.*;

public class ModSync {
    public static void init() {
        //final Map<UUID, Integer> syncShadersTicks = new HashMap<>();
        //final int SYNC_SHADERS_TICK_LIMIT = 1;

        //ServerTickEvents.END_SERVER_TICK.register(minecraftServer -> {
//
        //    Iterator<Map.Entry<UUID, Integer>> syncShaderStuffTicksIterator = syncShadersTicks.entrySet().iterator();
        //    while (syncShaderStuffTicksIterator.hasNext()) {
        //        Map.Entry<UUID, Integer> entry = syncShaderStuffTicksIterator.next();
        //        UUID uuid = entry.getKey();
        //        int ticks = entry.getValue();
        //        ServerPlayerEntity player = minecraftServer.getPlayerManager().getPlayer(uuid);
//
        //        // waits SYNC_SHADERS_TICK_LIMIT ticks, then directly sets previous shader to currentAppliedShader and syncs current applied shader to oceandimShader
        //        if (ticks > SYNC_SHADERS_TICK_LIMIT) {
        //            syncShaderStuffTicksIterator.remove();
//
        //        } else if (ticks == SYNC_SHADERS_TICK_LIMIT) {
        //            if (player instanceof IrisUtilsEntityData irisUtilsEntityData) {
        //                String currentAppliedShader = irisUtilsEntityData.getCurrentAppliedShader();
//
        //                irisUtilsEntityData.setPreviousShader(irisUtilsEntityData.getCurrentAppliedShader());
        //                S2CSyncCurrentAppliedShaderFlag(player, currentAppliedShader, false);
//
        //                // set currentAppliedShader to oceandim shader
        //                S2CSyncCurrentAppliedShaderFlag(player, EndermansIrisUtilsClient.oceandimShader, false);
        //            }
        //            syncShaderStuffTicksIterator.remove();
        //        } else {
        //            entry.setValue(ticks + 1);
        //        }
        //    }
        //});


        //ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
        //    if (player != null) {
        //        if (player instanceof IrisUtilsEntityData irisUtilsEntityData) {
//
        //            syncHiddenFlag(player, irisUtilsEntityData.isHidden(), player);
        //            syncOverlayFlag(player, irisUtilsEntityData.isRenderingOverlay(), player);
        //            syncBeingImpersonatedFlag(player, irisUtilsEntityData.isBeingImpersonated(), player);
        //            syncImpersonatingFlag(player, irisUtilsEntityData.isImpersonating(), player);
        //            syncCameraTargetEntityUuidFlag(player, irisUtilsEntityData.getCameraTargetEntityUuid(), player);
//
        //            // on to oceandim
        //            if (destination.getDimensionKey().equals(ModDimensions.OCEANDIM_TYPE)) {
        //                // updates server info with client info after a tick
        //                S2CSyncCurrentAppliedShaderFlag(player, EndermansIrisUtilsClient.fallbackShader, true);
        //                // puts player into a waitlist for oceandim shader to be applied
        //                syncShadersTicks.put(player.getUuid(), 0);
//
        //            } else if (origin.getDimensionKey().equals(ModDimensions.OCEANDIM_TYPE)) {
        //                // on from oceandim
        //                // set currentAppliedShader to previous shader
        //                S2CSyncCurrentAppliedShaderFlag(player, irisUtilsEntityData.getPreviousShader(), false);
        //            }
        //        }
        //    }
        //});

    }

    public static void S2CSyncCurrentAppliedShaderFlag(Entity entity, String currentAppliedShader, boolean onlyUpdate) {
        S2CHandleSimpleString(entity, currentAppliedShader, onlyUpdate, ModNetworking.S2C_CURRENT_APPLIED_SHADER_SYNC);
    }

    public static void S2CSyncPreviousShaderFlag(Entity entity, String previousShader, boolean onlyUpdate) {
        S2CHandleSimpleString(entity, previousShader, onlyUpdate, ModNetworking.S2C_PREVIOUS_SHADER_SYNC);
    }

    public static void C2SSyncCurrentAppliedShaderFlag(Entity entity, ClientPlayerEntity target, String currentAppliedShader) {
        C2SSyncSimpleString(entity, target, currentAppliedShader, ModNetworking.C2S_CURRENT_APPLIED_SHADER_SYNC);
    }

    public static void C2SSyncPreviousShaderFlag(Entity entity, ClientPlayerEntity target, String previousShader) {
        C2SSyncSimpleString(entity, target, previousShader, ModNetworking.C2S_PREVIOUS_SHADER_SYNC);
    }


    private static void S2CHandleSimpleString(Entity entity, String dataS, boolean dataB, Identifier key) {
        if (dataS != null) {
            if (!(entity.getWorld() instanceof ServerWorld serverWorld)) return;
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(entity.getId());
            buf.writeBoolean(dataB);
            buf.writeString(dataS);

            CustomPayloadS2CPacket packet = new CustomPayloadS2CPacket(key, buf);
            List<ServerPlayerEntity> playerEntities = serverWorld.getPlayers();
            playerEntities.forEach(player -> player.networkHandler.sendPacket(packet));
        }
    }

    private static void C2SSyncSimpleString(Entity entity, ClientPlayerEntity target, String data, Identifier key) {
        if (data != null) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeUuid(entity.getUuid());
            buf.writeString(data);
            CustomPayloadC2SPacket packet = new CustomPayloadC2SPacket(key, buf);
            target.networkHandler.sendPacket(packet);
        }
    }

}
