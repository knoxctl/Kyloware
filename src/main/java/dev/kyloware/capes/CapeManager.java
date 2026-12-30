package dev.kyloware.capes;

import com.mojang.blaze3d.platform.NativeImage;
import dev.kyloware.KyloWare;
import dev.kyloware.client.GameAccess;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public final class CapeManager {
    private static final List<CapeEntry> ENTRIES = new ArrayList<>();
    private static final List<Object> TEXTURES = new ArrayList<>();
    private static CapeEntry selected;

    private CapeManager() {
    }

    public static Path getDirectory() {
        return FabricLoader.getInstance().getConfigDir().resolve(KyloWare.MOD_ID).resolve("capes");
    }

    private static Path getSelectionFile() {
        return FabricLoader.getInstance().getConfigDir().resolve(KyloWare.MOD_ID).resolve("capes.json");
    }

    public static List<CapeEntry> getEntries() {
        return ENTRIES;
    }

    public static CapeEntry getSelected() {
        return selected;
    }

    public static void select(CapeEntry entry) {
        selected = entry;
        try {
            Path file = getSelectionFile();
            Files.createDirectories(file.getParent());
            String name = entry == null ? "" : entry.name();
            Files.writeString(file, name, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    public static void reload() {
        Path dir = getDirectory();
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            KyloWare.LOGGER.warn("Failed to create capes directory", e);
            return;
        }
        ENTRIES.clear();
        TEXTURES.clear();

        try (Stream<Path> stream = Files.list(dir)) {
            List<Path> files = stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString().toLowerCase(Locale.ROOT)))
                    .toList();
            for (Path file : files) {
                String rawName = file.getFileName().toString();
                String name = rawName.substring(0, rawName.length() - 4);
                String safe = sanitize(name);
                Identifier id = Identifier.fromNamespaceAndPath(KyloWare.MOD_ID, "capes/" + safe);
                if (registerTexture(id, file)) {
                    ENTRIES.add(new CapeEntry(name, file, id));
                }
            }
        } catch (Exception e) {
            KyloWare.LOGGER.warn("Failed to scan capes directory", e);
        }

        String saved = "";
        try {
            Path selectionFile = getSelectionFile();
            if (Files.exists(selectionFile)) {
                saved = Files.readString(selectionFile, StandardCharsets.UTF_8).trim();
            }
        } catch (Exception ignored) {
        }

        selected = null;
        for (CapeEntry entry : ENTRIES) {
            if (entry.name().equalsIgnoreCase(saved)) {
                selected = entry;
                break;
            }
        }
        if (selected == null && !ENTRIES.isEmpty()) {
            selected = ENTRIES.getFirst();
        }
    }

    private static String sanitize(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-' || c == '.') {
                builder.append(c);
            } else {
                builder.append('_');
            }
        }
        return builder.isEmpty() ? "cape" : builder.toString();
    }

    private static boolean registerTexture(Identifier id, Path file) {
        try (InputStream input = Files.newInputStream(file)) {
            NativeImage image = NativeImage.read(input);
            Class<?> dynamicTextureClass = Class.forName("net.minecraft.client.renderer.texture.DynamicTexture");
            Object texture;
            try {
                Constructor<?> ctor = dynamicTextureClass.getConstructor(String.class, NativeImage.class);
                texture = ctor.newInstance(id.getPath(), image);
            } catch (NoSuchMethodException legacy) {
                Constructor<?> ctor = dynamicTextureClass.getConstructor(NativeImage.class);
                texture = ctor.newInstance(image);
            }
            Class<?> abstractTextureClass = Class.forName("net.minecraft.client.renderer.texture.AbstractTexture");
            Method register = GameAccess.MC.getTextureManager().getClass()
                    .getMethod("register", Identifier.class, abstractTextureClass);
            register.invoke(GameAccess.MC.getTextureManager(), id, texture);
            TEXTURES.add(texture);
            return true;
        } catch (Throwable failure) {
            KyloWare.LOGGER.warn("Failed to load cape " + file.getFileName(), failure);
            return false;
        }
    }
}