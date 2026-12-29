package dev.atlant.polyfill.settings;

import dev.atlant.polyfill.PolyfillMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Settings {

    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve(PolyfillMod.MOD_ID + ".properties");
    private static final String ENABLED = "enabled";

    private static volatile boolean enabled = load();

    private Settings() {
    }

    public static boolean enabled() {
        return enabled;
    }

    public static void enable(boolean value) {
        enabled = value;
        save(value);
    }

    private static boolean load() {
        if (Files.notExists(FILE)) {
            save(true);
            return true;
        }
        Properties values = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            values.load(reader);
        } catch (IOException | IllegalArgumentException error) {
            PolyfillMod.logger().warn("Не удалось прочитать {}, мод включён", FILE, error);
        }
        return !values.getProperty(ENABLED, "true").trim().equalsIgnoreCase("false");
    }

    private static void save(boolean value) {
        Properties values = new Properties();
        values.setProperty(ENABLED, Boolean.toString(value));
        try (Writer writer = Files.newBufferedWriter(FILE)) {
            values.store(writer, null);
        } catch (IOException error) {
            PolyfillMod.logger().warn("Не удалось сохранить {}", FILE, error);
        }
    }
}
