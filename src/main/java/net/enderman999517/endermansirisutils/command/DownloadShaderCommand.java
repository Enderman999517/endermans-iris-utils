package net.enderman999517.endermansirisutils.command;

import com.google.gson.JsonParser;
import net.enderman999517.endermansirisutils.EndermansIrisUtils;
import net.enderman999517.endermansirisutils.EndermansIrisUtilsClient;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.irisshaders.iris.Iris;
import net.minecraft.text.Text;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicResponseHandler;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.TimeoutException;

public class DownloadShaderCommand {
    private static int timeout = EndermansIrisUtilsClient.TIMEOUT;
    public static RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(timeout)
            .setConnectionRequestTimeout(timeout)
            .setSocketTimeout(timeout)
            .build();

    private static CloseableHttpClient client = HttpClientBuilder.create().setDefaultRequestConfig(requestConfig).build();

    public static int downloadShader(FabricClientCommandSource source, String url) throws IOException, InterruptedException, TimeoutException {
        EndermansIrisUtils.LOGGER.error("AAAAAAAAAAA {}, {}, {}", requestConfig.getConnectionRequestTimeout(), requestConfig.getConnectTimeout(), requestConfig.getSocketTimeout());


        //ClientTickEvents.END_CLIENT_TICK.register(minecraftClient -> {
        //    timeout = EndermansIrisUtilsClient.getTIMEOUT();
        //});
        //timeout = EndermansIrisUtilsClient.getTIMEOUT();
        Path shaderpacksFolder = Iris.getShaderpacksDirectory();

        //cleans up url and gets info
        url = url.replace("modrinth.com/shader/", "");
        if (url.contains("https://")) {
            url = url.replace("https://", "");
        }
        if (url.contains("http://")) {
            url = url.replace("http://", "");
        }

        String name = StringUtils.substringBefore(url, "/version");
        String version = StringUtils.substringAfter(url, "/version/");


        //creates and goes to the api url
        String apiUrl = "https://api.modrinth.com/v2/project/" + name + "/version/" + version;
        HttpGet apiRequest = new HttpGet(apiUrl);
        apiRequest.setConfig(requestConfig);
        HttpResponse apiResponse = client.execute(apiRequest);
        String apiResponseBody = new BasicResponseHandler().handleResponse(apiResponse);
        if (apiResponse.getStatusLine().getStatusCode() != 200 || apiRequest.isAborted()) {
            source.sendError(Text.translatable("commands.endermansirisutils.dlshader.error"));
            return 0;
        }

        //gets and goes to the cdn url
        String cdnUrl = JsonParser.parseString(apiResponseBody)
                .getAsJsonObject().getAsJsonArray("files").get(
                        //gets the last object in the list in case of updates or weirdness
                        JsonParser.parseString(apiResponseBody).getAsJsonObject().getAsJsonArray("files").size() - 1)
                .getAsJsonObject().get("url").getAsString();

        String jsonName = JsonParser.parseString(apiResponseBody)
                .getAsJsonObject().get("name").getAsString();

        HttpGet cdnRequest = new HttpGet(cdnUrl);
        cdnRequest.setConfig(requestConfig);
        String path = (shaderpacksFolder.resolve(jsonName + ".zip")).toString();
        File file = new File(path);
        if (!file.exists()) {
            //downloads and writes the file if no errors are present
            HttpResponse cdnResponse = client.execute(cdnRequest);
            HttpEntity entity = cdnResponse.getEntity();
            if (cdnResponse.getStatusLine().getStatusCode() != 200 || apiRequest.isAborted() || entity == null) {
                source.sendError(Text.translatable("commands.endermansirisutils.dlshader.error"));
                return 0;
            }
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            entity.writeTo(fileOutputStream);
            fileOutputStream.close();
            source.sendFeedback(Text.translatable("commands.endermansirisutils.dlshader.success"));
        } else {
            source.sendError(Text.translatable("commands.endermansirisutils.dlshader.not_uniqe", jsonName));
        }
        return 1;
    }

}
