package io.github.thevoidblock.headbrowser.api;

import com.google.gson.*;
import com.mojang.authlib.GameProfile;
import io.github.thevoidblock.headbrowser.gui.screen.AlertScreen;
import io.github.thevoidblock.headbrowser.gui.screen.LoadingScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import okhttp3.*;

import java.io.IOException;
import java.net.UnknownHostException;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;

import net.minecraft.network.chat.Component;

import static io.github.thevoidblock.headbrowser.HeadBrowser.*;

public class MinecraftAPI {
    public static final String CHANGE_SKIN_API = "https://api.minecraftservices.com/minecraft/profile/skins";
    public static final String QUERY_SKIN_API = "https://sessionserver.mojang.com/session/minecraft/profile/";
    public static final String QUERY_NAME_API = "https://api.mojang.com/minecraft/profile/lookup/name/";

    private static final int SUCCESS_CODE = 200;
    private static final int INVALID_SESSION_CODE = 401;

    public static void changeSkin(MinecraftHeadsAPI.Head head, Screen parent, Minecraft minecraft) {
        minecraft.gui.setScreen(new LoadingScreen(Component.translatable("screen.headbrowser.changing-skin"), parent));

        downloadSkinFile(head.getUrl()).thenComposeAsync(skinBytes -> changeSkin(skinBytes, minecraft.getUser().getAccessToken())).thenAccept(response -> {
            int code = response.code();

            if(response.code() != SUCCESS_CODE) {
                failSkinChange(minecraft, parent, getFailMessage(code));
            } else {
                succeedSkinChange(minecraft, parent, head);
            }
        }).exceptionally(throwable -> {
            failSkinChange(minecraft, parent, getFailMessage(throwable));
            return null;
        });
    }

    private static void succeedSkinChange(Minecraft minecraft, Screen parent, MinecraftHeadsAPI.Head head) {
        minecraft.execute(() -> minecraft.gui.setScreen(new AlertScreen(Component.translatable("alert.headbrowser.skin-equip", head.name()), parent)));
    }

    private static void failSkinChange(Minecraft minecraft, Screen parent, Component message) {
        minecraft.execute(() -> minecraft.gui.setScreen(new AlertScreen(message, parent)));
    }

    private static Component getFailMessage(Throwable throwable) {
        if(throwable instanceof CompletionException completionException && completionException.getCause() instanceof UnknownHostException) {
            return Component.translatable("alert.headbrowser.skin-fail-network", throwable);
        } else {
            return Component.translatable("alert.headbrowser.skin-fail-exception", throwable);
        }
    }

    private static Component getFailMessage(int code) {
        if(code == INVALID_SESSION_CODE) {
            return Component.translatable("alert.headbrowser.skin-fail-session");
        } else {
            return Component.translatable("alert.headbrowser.skin-fail-code", code);
        }
    }

    private static CompletionStage<Response> changeSkin(byte[] skinBytes, String accessToken) throws CompletionException {
        RequestBody skinFileBody = RequestBody.create(skinBytes, MediaType.parse("image/png"));

        MultipartBody formBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("variant", "slim")
                .addFormDataPart("file", "skin.png", skinFileBody)
                .build();

        Request request = new Request.Builder()
                .url(CHANGE_SKIN_API)
                .post(formBody)
                .addHeader("Authorization", "Bearer " + accessToken)
                .build();

        OkHttpClient client = new OkHttpClient();

        try(Response response = client.newCall(request).execute()) {
            return CompletableFuture.completedStage(response);
        } catch (IOException e) {
            throw new CompletionException(e);
        }
    }

    public static CompletableFuture<byte[]> downloadSkinFile(String url) {
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .get()
                .url(url)
                .build();

        return CompletableFuture.supplyAsync(() -> {
            try(Response response = client.newCall(request).execute()) {
                return response.body().bytes();
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        });
    }

    public static CompletableFuture<Skin> downloadSkin(String name) {
        if(!name.matches("^\\w{1,16}$")) return CompletableFuture.failedFuture(new IllegalArgumentException("Invalid username"));
        return getUuid(name).thenComposeAsync(gameProfile -> CompletableFuture.supplyAsync(() -> {
            OkHttpClient client = new OkHttpClient();

            Request request = new Request.Builder()
                    .url(QUERY_SKIN_API + gameProfile.id().toString().replace("-", ""))
                    .get()
                    .build();

            try(Response response = client.newCall(request).execute()) {
                if(!response.isSuccessful()) throw new Exception();
                JsonObject textures = null;
                for(JsonElement element : JsonParser.parseString(response.body().string()).getAsJsonObject().get("properties").getAsJsonArray()) {
                    if(element.getAsJsonObject().get("name").getAsString().equals("textures")) textures = element.getAsJsonObject();
                }
                return new Skin(Objects.requireNonNull(textures).get("value").getAsString(), gameProfile);
            } catch (Exception e) {
                LOGGER.warn("Skin not found for {} ({})", name, gameProfile);
                throw new CompletionException(e);
            }
        }));
    }

    public record Skin(String value, GameProfile gameProfile) {}

    public static CompletableFuture<GameProfile> getUuid(String name) {
        return CompletableFuture.supplyAsync(() -> {
            OkHttpClient client = new OkHttpClient();

            Request request = new Request.Builder()
                    .url(QUERY_NAME_API + name)
                    .get()
                    .build();

            try(Response response = client.newCall(request).execute()) {
                if(!response.isSuccessful()) throw new Exception();
                JsonObject responseJson = JsonParser.parseString(response.body().string()).getAsJsonObject();
                return new GameProfile(parseUnformattedUUID(responseJson.get("id").getAsString()), responseJson.get("name").getAsString());
            } catch (Exception e) {
                LOGGER.warn("Profile not found for {}", name);
                throw new CompletionException(e);
            }
        });
    }

    private static UUID parseUnformattedUUID(String uuid) {
        StringBuilder builder = new StringBuilder(uuid);
        builder.insert(8, "-");
        builder.insert(13, "-");
        builder.insert(18, "-");
        builder.insert(23, "-");
        return UUID.fromString(builder.toString());
    }
}
