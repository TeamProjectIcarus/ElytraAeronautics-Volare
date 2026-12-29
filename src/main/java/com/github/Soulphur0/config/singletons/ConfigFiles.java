package com.github.Soulphur0.config.singletons;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.LogManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Supplier;

final class ConfigFiles {
    private static final Gson JSON = new GsonBuilder()
            .excludeFieldsWithoutExposeAnnotation().setPrettyPrinting().create();

    private static Path path(String name) {
        return FabricLoader.getInstance().getConfigDir().resolve("ElytraAeronautics").resolve(name);
    }

    static <T> T read(String name, Class<T> type, Supplier<T> defaults) {
        Path file = path(name);
        if (Files.notExists(file)) {
            T value = defaults.get();
            write(name, value);
            return value;
        }
        try {
            T value = JSON.fromJson(Files.readString(file), type);
            if (value != null) return value;
            throw new JsonParseException("Empty configuration");
        } catch (IOException | JsonParseException e) {
            LogManager.getLogger("ElytraAeronautics").warn("Cannot read {}, using defaults", file, e);
            return defaults.get();
        }
    }

    static boolean write(String name, Object value) {
        Path file = path(name);
        try {
            String data = JSON.toJson(value);
            Files.createDirectories(file.getParent());
            Path temp = Files.createTempFile(file.getParent(), name, ".tmp");
            try {
                Files.writeString(temp, data);
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temp);
            }
            return true;
        } catch (IOException | IllegalArgumentException e) {
            LogManager.getLogger("ElytraAeronautics").error("Cannot save {}", file, e);
            return false;
        }
    }

    static <T> T copy(T value, Class<T> type) {
        return JSON.fromJson(JSON.toJsonTree(value), type);
    }
}
