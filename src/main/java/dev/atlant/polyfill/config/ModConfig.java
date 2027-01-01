package dev.atlant.polyfill.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.atlant.polyfill.PolyfillMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ModConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static ModConfig instance = new ModConfig();

    public boolean enabled = true;

    public boolean flashbackHud = true;

    public boolean flashbackHudAnyCamera = false;

    public static ModConfig get() {
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve(PolyfillMod.MOD_ID + ".json");
    }

    public static void load() {
        Path path = path();
        if (!Files.exists(path)) {
            instance.enabled = !disabledBefore();
            save();
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
            if (loaded != null) {
                instance = loaded;
            }
        } catch (IOException | RuntimeException error) {
            PolyfillMod.logger().error("Не удалось прочитать конфиг {}", path, error);
        }
    }

    private static boolean disabledBefore() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(PolyfillMod.MOD_ID + ".properties");
        if (!Files.exists(path)) {
            return false;
        }
        Properties values = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            values.load(reader);
        } catch (IOException | IllegalArgumentException error) {
            PolyfillMod.logger().warn("Не удалось прочитать {}, мод включён", path, error);
        }
        return values.getProperty("enabled", "true").trim().equalsIgnoreCase("false");
    }

    public static void save() {
        Path path = path();
        try {
            Files.createDirectories(path.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException error) {
            PolyfillMod.logger().error("Не удалось сохранить конфиг {}", path, error);
        }
    }
}
