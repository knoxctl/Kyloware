package dev.kyloware.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.kyloware.KyloWare;
import dev.kyloware.client.ClientServices;
import dev.kyloware.client.GameAccess;
import dev.kyloware.feature.Feature;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private final Path directory;
    private final Path modulesFile;

    public ConfigManager() {
        this.directory = FabricLoader.getInstance().getConfigDir().resolve(KyloWare.MOD_ID);
        this.modulesFile = this.directory.resolve("modules.json");
    }

    public void load() {
        try {
            Files.createDirectories(this.directory);
        } catch (IOException e) {
            KyloWare.LOGGER.warn("Failed to create config directory", e);
            return;
        }
        if (!Files.exists(this.modulesFile) || ClientServices.featureRegistry == null) {
            return;
        }
        try {
            String content = Files.readString(this.modulesFile, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(content);
            if (!parsed.isJsonObject()) {
                return;
            }
            JsonObject root = parsed.getAsJsonObject();
            for (Feature feature : ClientServices.featureRegistry.getAll()) {
                if (root.has(feature.getConfigName())) {
                    try {
                        feature.fromJson(root.get(feature.getConfigName()));
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception e) {
            KyloWare.LOGGER.warn("Failed to load config", e);
        }
    }

    public void save() {
        if (ClientServices.featureRegistry == null) {
            return;
        }
        try {
            Files.createDirectories(this.directory);
            JsonObject root = new JsonObject();
            root.addProperty("client", KyloWare.MOD_ID);
            for (Feature feature : ClientServices.featureRegistry.getAll()) {
                try {
                    root.add(feature.getConfigName(), feature.toJson());
                } catch (Exception ignored) {
                }
            }
            Files.writeString(this.modulesFile, GameAccess.GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (Exception e) {
            KyloWare.LOGGER.warn("Failed to save config", e);
        }
    }
}