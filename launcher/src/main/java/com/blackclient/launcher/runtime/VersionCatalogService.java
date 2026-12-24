package com.blackclient.launcher.runtime;

import com.blackclient.launcher.GameVersionInfo;
import com.blackclient.utilities.BrandInfo;
import com.blackclient.utilities.FileUtil;
import com.blackclient.utilities.JsonUtil;
import com.blackclient.utilities.LoggerUtil;
import com.blackclient.utilities.PlatformUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Fetches live Minecraft release/snapshot manifests from Mojang and Fabric Loader versions
 * from {@code meta.fabricmc.net}, with local caching and offline fallback.
 */
public class VersionCatalogService {
    private static final String MOJANG_MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";
    private static final String FABRIC_LOADERS_URL = "https://meta.fabricmc.net/v2/versions/loader";

    private final HttpClient http;
    private final Path cacheDir;

    public VersionCatalogService() {
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.cacheDir = PlatformUtil.blackClientDir().resolve("cache");
    }

    public List<GameVersionInfo> fetchMinecraftVersions(boolean includeSnapshots) {
        String body = fetchWithCache(MOJANG_MANIFEST_URL, cacheDir.resolve("version_manifest_v2.json"));
        List<GameVersionInfo> result = new ArrayList<>();
        if (body != null) {
            try {
                JsonObject root = JsonUtil.parseObject(body);
                JsonArray versions = root.getAsJsonArray("versions");
                for (JsonElement el : versions) {
                    JsonObject v = el.getAsJsonObject();
                    String id = v.get("id").getAsString();
                    String type = v.get("type").getAsString();
                    String url = v.get("url").getAsString();
                    String releaseTime = v.has("releaseTime") ? v.get("releaseTime").getAsString() : "";
                    if (includeSnapshots || "release".equalsIgnoreCase(type)) {
                        result.add(new GameVersionInfo(id, type, url, releaseTime));
                    }
                }
            } catch (Exception ex) {
                LoggerUtil.warn("Versions", "Could not parse Mojang version manifest: " + ex.getMessage());
            }
        }
        if (result.isEmpty()) {
            result.add(new GameVersionInfo(BrandInfo.TARGET_MC_VERSION, "release", "", ""));
            result.add(new GameVersionInfo("1.21.10", "release", "", ""));
            result.add(new GameVersionInfo("1.21.8", "release", "", ""));
            result.add(new GameVersionInfo("1.21.4", "release", "", ""));
            result.add(new GameVersionInfo("1.21.1", "release", "", ""));
        }
        return result;
    }

    public List<String> fetchFabricLoaders() {
        String body = fetchWithCache(FABRIC_LOADERS_URL, cacheDir.resolve("fabric_loaders.json"));
        List<String> result = new ArrayList<>();
        if (body != null) {
            try {
                JsonArray arr = JsonParser.parseString(body).getAsJsonArray();
                for (JsonElement el : arr) {
                    JsonObject obj = el.getAsJsonObject();
                    if (obj.has("stable") && obj.get("stable").getAsBoolean()) {
                        result.add(obj.get("version").getAsString());
                    }
                    if (result.size() >= 15) {
                        break;
                    }
                }
            } catch (Exception ex) {
                LoggerUtil.warn("Versions", "Could not parse Fabric loaders: " + ex.getMessage());
            }
        }
        if (result.isEmpty()) {
            result.add(BrandInfo.TARGET_LOADER_VERSION);
            result.add("0.19.5");
            result.add("0.18.4");
            result.add("0.16.14");
        }
        return result;
    }

    private String fetchWithCache(String url, Path cacheFile) {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(12))
                    .header("User-Agent", "BlackClientLauncher/" + BrandInfo.VERSION)
                    .GET()
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200 && resp.body() != null && !resp.body().isBlank()) {
                FileUtil.writeStringAtomic(cacheFile, resp.body());
                return resp.body();
            }
        } catch (Exception ex) {
            LoggerUtil.warn("Versions", "Network fetch failed for " + url + ", checking cache");
        }
        try {
            if (Files.exists(cacheFile)) {
                return FileUtil.readString(cacheFile);
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
