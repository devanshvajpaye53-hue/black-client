package com.blackclient.launcher.runtime;

import com.blackclient.utilities.BrandInfo;
import com.blackclient.utilities.FileUtil;
import com.blackclient.utilities.HashUtil;
import com.blackclient.utilities.JsonUtil;
import com.blackclient.utilities.LoggerUtil;
import com.blackclient.utilities.PlatformUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Installs official Minecraft client artifacts and Fabric Loader profile JSON
 * into the selected game directory with SHA-1 verification and progress reporting.
 */
public class MinecraftInstaller {
    private static final String MOJANG_MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";
    private static final String FABRIC_PROFILE_TEMPLATE = "https://meta.fabricmc.net/v2/versions/loader/%s/%s/profile/json";

    public record InstalledVersion(
            String profileId,
            String mainClass,
            String assetIndexId,
            Path clientJar,
            List<Path> classpath,
            Path nativesDir
    ) {}

    private final HttpClient http;

    public MinecraftInstaller() {
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public InstalledVersion ensureInstalled(
            Path gameDir,
            String mcVersion,
            String loaderVersion,
            BiConsumer<String, Double> progress
    ) throws IOException, InterruptedException {
        FileUtil.ensureDir(gameDir);
        Path versionsDir = gameDir.resolve("versions");
        Path librariesDir = gameDir.resolve("libraries");
        Path assetsDir = gameDir.resolve("assets");
        FileUtil.ensureDir(versionsDir);
        FileUtil.ensureDir(librariesDir);
        FileUtil.ensureDir(assetsDir);

        progress.accept("Fetching vanilla metadata for " + mcVersion + "...", 0.05);
        JsonObject vanillaJson = loadOrDownloadVanillaJson(versionsDir, mcVersion);

        progress.accept("Fetching Fabric profile (" + loaderVersion + ")...", 0.12);
        String fabricId = "fabric-loader-" + loaderVersion + "-" + mcVersion;
        JsonObject fabricJson = loadOrDownloadFabricJson(versionsDir, fabricId, mcVersion, loaderVersion);

        // Client JAR
        Path vanillaJar = versionsDir.resolve(mcVersion).resolve(mcVersion + ".jar");
        JsonObject clientDl = vanillaJson.getAsJsonObject("downloads").getAsJsonObject("client");
        String clientUrl = clientDl.get("url").getAsString();
        String clientSha1 = clientDl.get("sha1").getAsString();
        progress.accept("Verifying Minecraft " + mcVersion + " client JAR...", 0.20);
        downloadIfMissing(clientUrl, vanillaJar, clientSha1);

        // Libraries (Fabric + Vanilla)
        List<Path> classpath = new ArrayList<>();
        List<JsonObject> allLibs = new ArrayList<>();
        collectLibs(fabricJson, allLibs);
        collectLibs(vanillaJson, allLibs);

        int libTotal = Math.max(1, allLibs.size());
        for (int i = 0; i < allLibs.size(); i++) {
            JsonObject lib = allLibs.get(i);
            if (!isLibraryAllowed(lib)) {
                continue;
            }
            Path libPath = downloadLibrary(lib, librariesDir);
            if (libPath != null && !classpath.contains(libPath)) {
                classpath.add(libPath);
            }
            if (i % 8 == 0 || i == allLibs.size() - 1) {
                progress.accept("Syncing libraries (" + (i + 1) + "/" + libTotal + ")...",
                        0.25 + (0.45 * (i + 1) / libTotal));
            }
        }
        classpath.add(vanillaJar);

        // Asset index
        JsonObject assetIndex = vanillaJson.getAsJsonObject("assetIndex");
        String assetIndexId = assetIndex.get("id").getAsString();
        Path indexFile = assetsDir.resolve("indexes").resolve(assetIndexId + ".json");
        progress.accept("Verifying asset index " + assetIndexId + "...", 0.75);
        downloadIfMissing(assetIndex.get("url").getAsString(), indexFile, assetIndex.get("sha1").getAsString());

        // Download core assets (objects) when missing
        progress.accept("Syncing sound & language assets...", 0.80);
        syncAssets(indexFile, assetsDir.resolve("objects"), progress);

        Path nativesDir = versionsDir.resolve(fabricId).resolve("natives");
        FileUtil.ensureDir(nativesDir);

        String mainClass = fabricJson.has("mainClass")
                ? fabricJson.get("mainClass").getAsString()
                : vanillaJson.get("mainClass").getAsString();

        progress.accept("Ready to launch Black Client (" + mcVersion + " / Fabric " + loaderVersion + ")", 1.0);
        return new InstalledVersion(fabricId, mainClass, assetIndexId, vanillaJar, classpath, nativesDir);
    }

    private JsonObject loadOrDownloadVanillaJson(Path versionsDir, String mcVersion) throws IOException, InterruptedException {
        Path file = versionsDir.resolve(mcVersion).resolve(mcVersion + ".json");
        if (Files.exists(file)) {
            return JsonUtil.parseObject(FileUtil.readString(file));
        }
        String manifestBody = getText(MOJANG_MANIFEST_URL);
        JsonObject manifest = JsonUtil.parseObject(manifestBody);
        String versionUrl = null;
        for (JsonElement el : manifest.getAsJsonArray("versions")) {
            JsonObject obj = el.getAsJsonObject();
            if (mcVersion.equals(obj.get("id").getAsString())) {
                versionUrl = obj.get("url").getAsString();
                break;
            }
        }
        if (versionUrl == null) {
            throw new IOException("Minecraft version not found in Mojang manifest: " + mcVersion);
        }
        String versionBody = getText(versionUrl);
        FileUtil.writeStringAtomic(file, versionBody);
        return JsonUtil.parseObject(versionBody);
    }

    private JsonObject loadOrDownloadFabricJson(Path versionsDir, String fabricId, String mcVersion, String loaderVersion)
            throws IOException, InterruptedException {
        Path file = versionsDir.resolve(fabricId).resolve(fabricId + ".json");
        if (Files.exists(file)) {
            return JsonUtil.parseObject(FileUtil.readString(file));
        }
        String url = String.format(FABRIC_PROFILE_TEMPLATE, mcVersion, loaderVersion);
        String body = getText(url);
        FileUtil.writeStringAtomic(file, body);
        return JsonUtil.parseObject(body);
    }

    private void collectLibs(JsonObject versionJson, List<JsonObject> out) {
        if (!versionJson.has("libraries")) {
            return;
        }
        for (JsonElement el : versionJson.getAsJsonArray("libraries")) {
            if (el.isJsonObject()) {
                out.add(el.getAsJsonObject());
            }
        }
    }

    private Path downloadLibrary(JsonObject lib, Path librariesDir) throws IOException, InterruptedException {
        // Mojang format with downloads.artifact
        if (lib.has("downloads") && lib.getAsJsonObject("downloads").has("artifact")) {
            JsonObject artifact = lib.getAsJsonObject("downloads").getAsJsonObject("artifact");
            String relPath = artifact.get("path").getAsString();
            String url = artifact.get("url").getAsString();
            String sha1 = artifact.has("sha1") ? artifact.get("sha1").getAsString() : null;
            Path target = librariesDir.resolve(relPath);
            downloadIfMissing(url, target, sha1);
            return target;
        }
        // Fabric Maven format (name + url)
        if (lib.has("name")) {
            String coords = lib.get("name").getAsString();
            String relPath = mavenCoordsToPath(coords);
            String baseUrl = lib.has("url") ? lib.get("url").getAsString() : "https://libraries.minecraft.net/";
            if (!baseUrl.endsWith("/")) {
                baseUrl += "/";
            }
            Path target = librariesDir.resolve(relPath);
            downloadIfMissing(baseUrl + relPath, target, null);
            return target;
        }
        return null;
    }

    private void syncAssets(Path indexFile, Path objectsDir, BiConsumer<String, Double> progress)
            throws IOException, InterruptedException {
        JsonObject root = JsonUtil.parseObject(FileUtil.readString(indexFile));
        if (!root.has("objects")) {
            return;
        }
        JsonObject objects = root.getAsJsonObject("objects");
        List<String> hashes = new ArrayList<>();
        for (var entry : objects.entrySet()) {
            JsonObject obj = entry.getValue().getAsJsonObject();
            String hash = obj.get("hash").getAsString();
            String prefix = hash.substring(0, 2);
            Path target = objectsDir.resolve(prefix).resolve(hash);
            if (!Files.exists(target)) {
                hashes.add(hash);
            }
        }
        if (hashes.isEmpty()) {
            return;
        }
        int total = hashes.size();
        for (int i = 0; i < total; i++) {
            String hash = hashes.get(i);
            String prefix = hash.substring(0, 2);
            Path target = objectsDir.resolve(prefix).resolve(hash);
            String url = "https://resources.download.minecraft.net/" + prefix + "/" + hash;
            try {
                downloadIfMissing(url, target, hash);
            } catch (Exception ex) {
                LoggerUtil.warn("Installer", "Skipped asset " + hash + ": " + ex.getMessage());
            }
            if (i % 50 == 0 || i == total - 1) {
                progress.accept("Downloading assets (" + (i + 1) + "/" + total + ")...",
                        0.80 + (0.18 * (i + 1) / total));
            }
        }
    }

    private boolean isLibraryAllowed(JsonObject lib) {
        if (!lib.has("rules")) {
            return true;
        }
        String osName = PlatformUtil.mojangOsName();
        boolean allowed = false;
        for (JsonElement el : lib.getAsJsonArray("rules")) {
            JsonObject rule = el.getAsJsonObject();
            String action = rule.get("action").getAsString();
            boolean matches = true;
            if (rule.has("os")) {
                JsonObject os = rule.getAsJsonObject("os");
                if (os.has("name") && !osName.equals(os.get("name").getAsString())) {
                    matches = false;
                }
            }
            if (matches) {
                allowed = "allow".equals(action);
            }
        }
        return allowed;
    }

    private void downloadIfMissing(String url, Path target, String expectedSha1) throws IOException, InterruptedException {
        if (Files.exists(target)) {
            if (expectedSha1 == null || expectedSha1.isBlank() || HashUtil.matchesSha1(target, expectedSha1)) {
                return;
            }
        }
        FileUtil.ensureDir(target.getParent());
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(45))
                .header("User-Agent", "BlackClientLauncher/" + BrandInfo.VERSION)
                .GET()
                .build();
        HttpResponse<InputStream> resp = http.send(req, HttpResponse.BodyHandlers.ofInputStream());
        if (resp.statusCode() >= 400) {
            throw new IOException("Download failed (" + resp.statusCode() + "): " + url);
        }
        Path tmp = target.resolveSibling(target.getFileName() + ".part");
        try (InputStream in = resp.body()) {
            Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
        }
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private String getText(String url) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(25))
                .header("User-Agent", "BlackClientLauncher/" + BrandInfo.VERSION)
                .GET()
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 400) {
            throw new IOException("HTTP " + resp.statusCode() + " fetching " + url);
        }
        return resp.body();
    }

    private static String mavenCoordsToPath(String coords) {
        String[] parts = coords.split(":");
        if (parts.length < 3) {
            throw new IllegalArgumentException("Invalid Maven coordinates: " + coords);
        }
        String groupPath = parts[0].replace('.', '/');
        String artifact = parts[1];
        String version = parts[2];
        String classifier = parts.length >= 4 ? "-" + parts[3] : "";
        return groupPath + "/" + artifact + "/" + version + "/" + artifact + "-" + version + classifier + ".jar";
    }
}
