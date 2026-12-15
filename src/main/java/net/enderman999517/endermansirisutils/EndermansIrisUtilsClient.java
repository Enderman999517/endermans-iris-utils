package net.enderman999517.endermansirisutils;

import net.enderman999517.endermansirisutils.command.ModClientCommands;
import net.enderman999517.endermansirisutils.networking.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.io.File;
import java.util.Arrays;
import java.util.List;

public class EndermansIrisUtilsClient implements ClientModInitializer {
    public static int TIMEOUT = 5000; //timeout in millis
    public static String fallbackShader = "If this renders, something has gone wrong"; //default shader for shader operations

    public static final KeyBinding NEXT_SHADER = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.endermansirisutils.next_shader",
            GLFW.GLFW_KEY_DOWN,
            "category.endermansirisutils"
    ));
    public static final KeyBinding PREVIOUS_SHADER = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.endermansirisutils.previous_shader",
            GLFW.GLFW_KEY_UP,
            "category.endermansirisutils"
    ));

    private int currentShader = 0;

    public static int getTIMEOUT() {
        return TIMEOUT;
    }

    public static void setTIMEOUT(int TIMEOUT) {
        EndermansIrisUtilsClient.TIMEOUT = TIMEOUT;
    }

    public void doShaderStuff(int currentShader, MinecraftClient client) {

        File shaderpacksDir = new File(MinecraftClient.getInstance().runDirectory, "shaderpacks");
        File[] packs = shaderpacksDir.listFiles(file ->
                (file.isFile() && file.getName().endsWith(".zip")) || file.isDirectory());
        List<String> shaderpacks = packs != null ? Arrays.stream(packs).map(File::getName).toList() : List.of();

        int actualCurrentShader = Math.floorMod(currentShader + 1, shaderpacks.size());

        String currentShaderEnabled = shaderpacks.get(actualCurrentShader);
        Iris.getIrisConfig().setShaderPackName(shaderpacks.get(actualCurrentShader));
        IrisApi.getInstance().getConfig().setShadersEnabledAndApply(true);
        client.player.sendMessage(Text.translatable("messages.endermansirisutils.shader_change_1").formatted(Formatting.GOLD)
                .append(Text.literal(currentShaderEnabled).formatted(Formatting.RED))
                .append(Text.translatable("messages.endermansirisutils.shader_change_2").formatted(Formatting.GOLD))
                .append(Text.literal(String.valueOf((actualCurrentShader + 1))).formatted(Formatting.RED))
                .append(Text.translatable("messages.endermansirisutils.shader_change_3").formatted(Formatting.GOLD))
                .append(Text.literal(String.valueOf(shaderpacks.size())).formatted(Formatting.RED))
                .formatted(Formatting.BOLD));
    }
    @Override
    public void onInitializeClient() {
        ModNetworking.register();
        ModClientCommands.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (NEXT_SHADER.wasPressed()) {
                currentShader++;
                doShaderStuff(currentShader, client);
            }
            if (PREVIOUS_SHADER.wasPressed()) {
                currentShader--;
                doShaderStuff(currentShader, client);
            }
        });
    }
}
