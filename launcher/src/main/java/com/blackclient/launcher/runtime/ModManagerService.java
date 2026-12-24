package com.blackclient.launcher.runtime;

import com.blackclient.launcher.ModEntry;
import com.blackclient.utilities.FileUtil;
import com.blackclient.utilities.JsonUtil;
import com.blackclient.utilities.LoggerUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.jar.JarFile;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;

/**
 * Manages Fabric mods inside the active Minecraft {@code mods/} folder.
 * Reads real {@code fabric.mod.json} metadata straight out of each JAR.
 */
public class ModManagerService {
    private static final String DISABLED_SUFFIX = ".disabled";

    public Path modsDir(Path gameDir) {
        return gameDir.resolve("mods");
    }

    public List<ModEntry> scanMods(Path gameDir) {
        Path dir = modsDir(gameDir);
        List<ModEntry> entries = new ArrayList<>();
        if (!Files.exists(dir)) {
            return entries;
        }
        try (Stream<Path> stream = Files.list(dir)) {
            stream.filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString().toLowerCase();
                        return name.endsWith(".jar") || name.endsWith(".jar" + DISABLED_SUFFIX);
                    })
                    .forEach(p -> entries.add(readModEntry(p)));
        } catch (IOException ex) {
            LoggerUtil.error("Mods", "Failed scanning mods folder: " + dir, ex);
        }
        entries.sort(Comparator.comparing(ModEntry::name, String.CASE_INSENSITIVE_ORDER));
        return entries;
    }

    public Path toggleMod(ModEntry entry) throws IOException {
        String filename = entry.path().getFileName().toString();
        Path target;
        if (entry.enabled()) {
            target = entry.path().resolveSibling(filename + DISABLED_SUFFIX);
        } else {
            String stripped = filename.endsWith(DISABLED_SUFFIX)
                    ? filename.substring(0, filename.length() - DISABLED_SUFFIX.length())
                    : filename;
            target = entry.path().resolveSibling(stripped);
        }
        return Files.move(entry.path(), target, StandardCopyOption.REPLACE_EXISTING);
    }

    public Path installModJar(Path gameDir, Path sourceJar) throws IOException {
        Path dir = modsDir(gameDir);
        FileUtil.ensureDir(dir);
        Path target = dir.resolve(sourceJar.getFileName());
        return Files.copy(sourceJar, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public void deleteMod(ModEntry entry) throws IOException {
        Files.deleteIfExists(entry.path());
    }

    private ModEntry readModEntry(Path path) {
        String fileName = path.getFileName().toString();
        boolean enabled = !fileName.toLowerCase().endsWith(DISABLED_SUFFIX);
        String fallbackName = fileName.replace(DISABLED_SUFFIX, "").replace(".jar", "");

        String id = fallbackName;
        String name = fallbackName;
        String version = "unknown";
        String description = "No fabric.mod.json metadata found.";
        String authors = "";

        try (JarFile jar = new JarFile(path.toFile())) {
            ZipEntry meta = jar.getEntry("fabric.mod.json");
            if (meta != null) {
                try (InputStream in = jar.getInputStream(meta)) {
                    String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    JsonObject obj = JsonUtil.parseObject(json);
                    if (obj.has("id")) id = obj.get("id").getAsString();
                    if (obj.has("name")) name = obj.get("name").getAsString();
                    if (obj.has("version")) version = obj.get("version").getAsString();
                    if (obj.has("description")) description = obj.get("description").getAsString();
                    if (obj.has("authors") && obj.get("authors").isJsonArray()) {
                        JsonArray arr = obj.getAsJsonArray("authors");
                        List<String> names = new ArrayList<>();
                        for (JsonElement el : arr) {
                            if (el.isJsonPrimitive()) {
                                names.add(el.getAsString());
                            } else if (el.isJsonObject() && el.getAsJsonObject().has("name")) {
                                names.add(el.getAsJsonObject().get("name").getAsString());
                            }
                        }
                        authors = String.join(", ", names);
                    }
                }
            }
        } catch (Exception ex) {
            description = "Unreadable JAR: " + ex.getMessage();
        }
        return new ModEntry(id, name, version, description, authors, path, enabled);
    }
}
