package net.enderman999517.endermansirisutils.networking;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class IrisUtilsSync {

    public static void S2CSyncCurrentAppliedShaderFlag(Entity entity, String currentAppliedShader, boolean onlyUpdate) {
        S2CHandleSimpleString(entity, currentAppliedShader, onlyUpdate, ModNetworking.S2C_CURRENT_APPLIED_SHADER_SYNC);
    }

    public static void S2CSyncPreviousShaderFlag(Entity entity, String previousShader, boolean onlyUpdate) {
        S2CHandleSimpleString(entity, previousShader, onlyUpdate, ModNetworking.S2C_PREVIOUS_SHADER_SYNC);
    }

    public static void S2CSyncShouldUpdateShaderFlag(Entity entity, boolean shouldUpdateShader) {
        S2CHandleSimpleBoolean(entity, shouldUpdateShader, ModNetworking.S2C_SHOULD_UPDATE_SHADER_SYNC);
    }


    public static void C2SSyncCurrentAppliedShaderFlag(Entity entity, ClientPlayerEntity target, String currentAppliedShader) {
        C2SSyncSimpleString(entity, target, currentAppliedShader, ModNetworking.C2S_CURRENT_APPLIED_SHADER_SYNC);
    }

    public static void C2SSyncPreviousShaderFlag(Entity entity, ClientPlayerEntity target, String previousShader) {
        C2SSyncSimpleString(entity, target, previousShader, ModNetworking.C2S_PREVIOUS_SHADER_SYNC);
    }

    public static void C2SSyncCurrentAppliedShaderFlag(Entity entity, String currentAppliedShader, boolean onlyUpdate) {
        S2CHandleSimpleString(entity, currentAppliedShader, onlyUpdate, ModNetworking.C2S_CURRENT_APPLIED_SHADER_SYNC);
    }

    public static void C2SSyncShouldUpdateShaderFlag(Entity entity, boolean shouldUpdateShader) {
        C2SSyncSimpleBoolean(entity, (ClientPlayerEntity) entity, shouldUpdateShader, ModNetworking.C2S_SHOULD_UPDATE_SHADER_SYNC);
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

    private static void C2SSyncSimpleBoolean(Entity entity, ClientPlayerEntity target, boolean data, Identifier key) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeUuid(entity.getUuid());
        buf.writeBoolean(data);
        CustomPayloadC2SPacket packet = new CustomPayloadC2SPacket(key, buf);
        target.networkHandler.sendPacket(packet);
    }

    private static void S2CHandleSimpleBoolean(@NotNull Entity entity, boolean data, Identifier key) {
        if (!(entity.getWorld() instanceof ServerWorld serverWorld)) return;
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(entity.getId());
        buf.writeBoolean(data);
        CustomPayloadS2CPacket packet = new CustomPayloadS2CPacket(key, buf);

        List<ServerPlayerEntity> playerEntities = serverWorld.getPlayers();
        playerEntities.forEach(player -> player.networkHandler.sendPacket(packet));
    }
}
