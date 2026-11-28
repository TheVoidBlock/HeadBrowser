package io.github.thevoidblock.headbrowser.api;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.*;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import io.github.thevoidblock.headbrowser.util.ThrowingConsumer;
import okhttp3.*;
import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;

import static io.github.thevoidblock.headbrowser.HeadBrowser.*;
import static java.lang.String.format;

public class MinecraftHeadsAPI {
    private static final String APP_UUID = "ecdf3625-9a93-4481-b8be-a32f25ca1ea0";
    private static final File HEADS_FILE = new File(MOD_FOLDER, "headbrowser_cache.json");
    private static final Gson GSON = new GsonBuilder().create();
    private static final String MINECRAFT_HEADS_API = "https://minecraft-heads.com/api/heads/";
    private static final String CUSTOM_HEADS_ENDPOINT = "custom-heads";
    private static final String CATEGORIES_ENDPOINT = "categories";
    private static final UUID DEFAULT_UUID = UUID.fromString("967e3d4f-c3d3-48b9-9989-79387adcbfec");
    public static final int DOWNLOAD_FAILED = -1;

    public static int DOWNLOADING_STEPS = 0;
    public static int DOWNLOADING_STEPS_COMPLETED = 0;

    public static Heads HEADS = new Heads();

    private static boolean downloadDatabase() throws IOException, IllegalStateException {
        LOGGER.info("Starting Head database download...");
        long downloadStart = System.currentTimeMillis();

        List<Head> heads = new ArrayList<>();
        Map<Integer, String> categories = new HashMap<>();
        OkHttpClient client = new OkHttpClient();

        // Request categories
        sendRequest(client, getRequest(builder -> builder, CATEGORIES_ENDPOINT), response -> {
            JsonArray data = response.getAsJsonArray("data");
            for(JsonElement entry : data) {
                JsonObject category = entry.getAsJsonObject();
                int id = category.get("id").getAsInt();
                String name = category.get("n").getAsString();
                categories.put(id, name);
            }

            ++DOWNLOADING_STEPS_COMPLETED;
        });

        // Request head data
        AtomicInteger pages = new AtomicInteger(1);
        for(AtomicInteger page = new AtomicInteger(1); page.get() <= pages.get(); page.incrementAndGet()) {
            Request request = getRequest(builder -> builder.addQueryParameter("page", String.valueOf(page.get())), CUSTOM_HEADS_ENDPOINT);

            sendRequest(client, request, response -> {
                JsonObject pagination = response.getAsJsonObject("pagination");
                pages.set(pagination.get("last_page").getAsInt());
                DOWNLOADING_STEPS = 1 + pages.get();

                JsonArray data = response.getAsJsonArray("data");

                for(JsonElement entry : data) {
                    JsonObject head = entry.getAsJsonObject();
                    heads.add(new Head(
                            head.get("n").getAsString(),
                            encodeTextureToValue(head.get("u").getAsString()),
                            head.get("c").getAsInt()
                    ));
                }

                ++DOWNLOADING_STEPS_COMPLETED;
            });
        }

        HEADS.data = heads;
        HEADS.categories = categories;
        HEADS.downloadTime = System.currentTimeMillis();

        long downloadEnd = System.currentTimeMillis();

        LOGGER.info("Finished Head database download in {}ms", downloadEnd - downloadStart);
        return true;
    }

    private static void sendRequest(OkHttpClient client, Request request, ThrowingConsumer<JsonObject> onResponse) throws IOException {
        try (Response response = client.newCall(request).execute()) {
            onResponse.accept(JsonParser.parseString(response.body().string()).getAsJsonObject());
        } catch (JsonParseException e) {
            throw new IOException("Head Browser API did not return a JSON object", e);
        } catch (ClassCastException e) {
            throw new IOException("Failed to parse Head Browser API response JSON", e);
        } catch (Exception e) {
            throw new IOException("Failed to send a request to Head Browser API", e);
        }
    }

    private static Request getRequest(@NotNull Function<HttpUrl.Builder, HttpUrl.Builder> builder, String endpoint) throws IOException {
        try {
            HttpUrl url = builder.apply(Objects.requireNonNull(HttpUrl.parse(MINECRAFT_HEADS_API + endpoint)).newBuilder())
                    .addQueryParameter("app_uuid", APP_UUID)
                    .build();
            return new Request.Builder()
                    .url(url)
                    .build();
        } catch (NullPointerException e) {
            throw new IOException("Malformed API endpoint");
        }
    }

    private static String encodeTextureToValue(String texture) {
        String json = format("{\"textures\":{\"SKIN\":{\"url\":\"https://textures.minecraft.net/texture/%s\"}}}", texture);
        return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    private static void saveHeads() {
        LOGGER.info("Saving heads cache at {}", HEADS_FILE.getPath());
        //noinspection ResultOfMethodCallIgnored
        MOD_FOLDER.mkdirs();
        try (FileWriter writer = new FileWriter(HEADS_FILE)) {
            writer.write(GSON.toJson(HEADS));
            LOGGER.info("Saved heads cache successfully!");
        } catch (IOException e) {
            LOGGER.error("Error saving heads cache", e);
        }
    }

    public static boolean readHeads() {
        LOGGER.info("Reading heads cache at {}", HEADS_FILE.getPath());
        try {
            Heads readHeads = GSON.fromJson(Files.readString(HEADS_FILE.toPath()), Heads.class);
            if(readHeads == null) return false;
            HEADS = readHeads;
            LOGGER.info("Read heads cache successfully!");
            return true;
        } catch (NoSuchFileException e) {
            LOGGER.info("No heads cache was found.");
        } catch (IOException e) {
            LOGGER.error("Error reading heads cache", e);
        }
        return false;
    }

    public static void downloadAndSaveHeads() {
        new Thread(() -> {
            try {
                if (downloadDatabase()) saveHeads();
            } catch (IOException e) {
                LOGGER.warn("Failed to download Minecraft Heads database", e);
                DOWNLOADING_STEPS_COMPLETED = -1;
            }
        }).start();
    }

    public record Head(String name, String value, int category) {
        public ItemStack toItem() {
            ItemStack head = Items.PLAYER_HEAD.getDefaultInstance();

            Property property = new Property("textures", this.value);
            Multimap<String, Property> multimap = HashMultimap.create();
            multimap.put("textures", property);
            PropertyMap propertyMap = new PropertyMap(multimap);
            GameProfile profile = new GameProfile(DEFAULT_UUID, "TheVoidBlock", propertyMap);

            head.set(DataComponents.PROFILE, ResolvableProfile.createResolved(profile));
            head.set(DataComponents.CUSTOM_NAME, Component.literal(this.name()).setStyle(Style.EMPTY.withItalic(false)));
            head.set(DataComponents.LORE, new ItemLore(Collections.singletonList(Component.literal("Head Browser by TheVoidBlock").withStyle(ChatFormatting.DARK_GRAY))));
            return head;
        }

        public String getUrl() {
            String skinValue = this.value();
            byte[] skinValueDecodedBytes = Base64.getDecoder().decode(skinValue);
            String skinValueDecoded = new String(skinValueDecodedBytes, StandardCharsets.UTF_8);
            return GSON.fromJson(skinValueDecoded, JsonObject.class)
                    .get("textures").getAsJsonObject()
                    .get("SKIN").getAsJsonObject()
                    .get("url").getAsJsonPrimitive().getAsString();
        }
    }

    public static class Heads {
        public List<Head> data = new ArrayList<>();
        public long downloadTime;
        public Map<Integer, String> categories = new HashMap<>();

        public ItemStack getRandomHead() {
            Random random = new Random();

            if(!data.isEmpty()) return data.get(random.nextInt(0, data.size())).toItem();
            else return Items.PLAYER_HEAD.getDefaultInstance();
        }

        public Component getCategoryText(int id) {
            String name = categories.get(id);
            if(id == -1) name = "player-head";
            if(name == null) name = String.valueOf(id);

            String translationKey = format("screen.%s.browse.category.%s", MOD_ID, name
                    .toLowerCase()
                    .replace(" ", "")
                    .replace("&", "-")
            );

            return Component.translatableWithFallback(translationKey, name);
        }
    }
}
